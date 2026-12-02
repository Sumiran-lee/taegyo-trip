package com.example.baby_trip_finall.data.weather

import com.example.baby_trip_finall.BuildConfig
import com.example.baby_trip_finall.data.tour.TourApiResponse
import com.example.baby_trip_finall.data.tour.stringField
import com.google.gson.JsonObject
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/** 동네예보 발표 시각 */
private val VILAGE_FCST_HOURS = intArrayOf(2, 5, 8, 11, 14, 17, 20, 23)

object WeatherRepository {

    suspend fun getWeatherSnapshot(lat: Double, lon: Double): Result<WeatherSnapshot> {
        return try {
            val grid = KmaGridConverter.toGrid(lat, lon)
            val now = Calendar.getInstance()

            // 초단기실황(기온)과 동네예보(하늘상태)는 서로 무관한 별도 API라 순서대로 기다릴 이유가 없다
            val (temp, skyAndUmbrella) = coroutineScope {
                val tempDeferred = async { fetchCurrentTemp(grid, now) }
                val skyDeferred = async { fetchSkyAndUmbrella(grid, now) }
                tempDeferred.await() to skyDeferred.await()
            }
            val (sky, umbrella) = skyAndUmbrella

            Result.success(
                WeatherSnapshot(
                    tempC = temp,
                    sky = sky,
                    needsUmbrella = umbrella?.first ?: false,
                    rainTimeHint = umbrella?.second
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun fetchCurrentTemp(grid: KmaGridConverter.Grid, now: Calendar): Int? {
        val (baseDate, baseTime) = ultraNcstBaseDateTime(now)
        val response = WeatherApiClient.service.getUltraSrtNcst(
            serviceKey = BuildConfig.TOUR_API_KEY,
            numOfRows = 100,
            pageNo = 1,
            baseDate = baseDate,
            baseTime = baseTime,
            nx = grid.nx,
            ny = grid.ny,
            dataType = "JSON"
        )
        return extractWeatherItems(response)
            .firstOrNull { it.stringField("category") == "T1H" }
            ?.stringField("obsrValue")
            ?.toDoubleOrNull()
            ?.toInt()
    }

    /** 반환값: (지금 하늘상태,) */
    private suspend fun fetchSkyAndUmbrella(
        grid: KmaGridConverter.Grid,
        now: Calendar
    ): Pair<SkyCondition?, Pair<Boolean, String?>?> {
        val (baseDate, baseTime) = vilageFcstBaseDateTime(now)
        val response = WeatherApiClient.service.getVilageFcst(
            serviceKey = BuildConfig.TOUR_API_KEY,
            numOfRows = 400,
            pageNo = 1,
            baseDate = baseDate,
            baseTime = baseTime,
            nx = grid.nx,
            ny = grid.ny,
            dataType = "JSON"
        )
        val items = extractWeatherItems(response)
        val nowKey = SimpleDateFormat("yyyyMMddHHmm", Locale.KOREA).format(now.time)

        // "지금"에 해당하는 SKY: 지금 이전 시각 중 가장 가까운 예보 슬롯을 쓴다
        val skyRows = items.filter { it.stringField("category") == "SKY" }
            .sortedBy { it.stringField("fcstDate") + it.stringField("fcstTime") }
        val currentSkyCode = skyRows.lastOrNull { it.stringField("fcstDate") + it.stringField("fcstTime") <= nowKey }?.stringField("fcstValue")
            ?: skyRows.firstOrNull()?.stringField("fcstValue")

        val ptyRows = items.filter { it.stringField("category") == "PTY" }
        val popRows = items.filter { it.stringField("category") == "POP" }
        val currentPtyCode = ptyRows.sortedBy { it.stringField("fcstDate") + it.stringField("fcstTime") }
            .lastOrNull { it.stringField("fcstDate") + it.stringField("fcstTime") <= nowKey }
            ?.stringField("fcstValue")

        val sky = skyPtyToCondition(currentSkyCode, currentPtyCode)

        // 오늘 안에서 지금 이후 시간대 중 비/눈(PTY≠0) 또는 강수확률 60% 이상인 첫 슬롯을 찾는다
        val todayKey = SimpleDateFormat("yyyyMMdd", Locale.KOREA).format(now.time)
        val nowTimeKey = SimpleDateFormat("HHmm", Locale.KOREA).format(now.time)
        val futureRainSlot = (ptyRows + popRows)
            .filter { it.stringField("fcstDate") == todayKey && it.stringField("fcstTime") > nowTimeKey }
            .filter { row ->
                when (row.stringField("category")) {
                    "PTY" -> row.stringField("fcstValue").toIntOrNull()?.let { it != 0 } == true
                    "POP" -> row.stringField("fcstValue").toIntOrNull()?.let { it >= 60 } == true
                    else -> false
                }
            }
            .minByOrNull { it.stringField("fcstTime") }

        val rainingNow = currentPtyCode?.toIntOrNull()?.let { it != 0 } == true
        val umbrella = when {
            rainingNow -> true to null
            futureRainSlot != null -> true to timeHintFor(futureRainSlot.stringField("fcstTime"))
            else -> false to null
        }

        return sky to umbrella
    }

    private fun timeHintFor(fcstTimeHHmm: String): String? {
        val hour = fcstTimeHHmm.take(2).toIntOrNull() ?: return null
        return when (hour) {
            in 5..9 -> "아침에"
            in 10..16 -> "오후에"
            in 17..19 -> "저녁에"
            else -> "밤에"
        }
    }

    private fun skyPtyToCondition(skyCode: String?, ptyCode: String?): SkyCondition? {
        // 강수형태(PTY)가 있으면 하늘상태보다 우선한다
        when (ptyCode?.toIntOrNull()) {
            1, 5 -> return SkyCondition.RAIN
            2, 6 -> return SkyCondition.RAIN_SNOW
            3, 7 -> return SkyCondition.SNOW
            4 -> return SkyCondition.SHOWER
        }
        return when (skyCode?.toIntOrNull()) {
            1 -> SkyCondition.CLEAR
            3 -> SkyCondition.PARTLY_CLOUDY
            4 -> SkyCondition.CLOUDY
            else -> null
        }
    }

    /** 초단기실황 base_time: 매시 40분에 생성되니, 45분 전이면 이전 시각을 쓴다 */
    private fun ultraNcstBaseDateTime(now: Calendar): Pair<String, String> {
        val cal = now.clone() as Calendar
        if (cal.get(Calendar.MINUTE) < 45) cal.add(Calendar.HOUR_OF_DAY, -1)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        val baseDate = SimpleDateFormat("yyyyMMdd", Locale.KOREA).format(cal.time)
        val baseTime = SimpleDateFormat("HHmm", Locale.KOREA).format(cal.time)
        return baseDate to baseTime
    }

    /** 동네예보 base_time: 하루 8번 발표, 실제 생성은 그 후 약 10분 뒤라 15분 버퍼를 둔다 */
    private fun vilageFcstBaseDateTime(now: Calendar): Pair<String, String> {
        val cal = now.clone() as Calendar
        val nowMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val pastHour = VILAGE_FCST_HOURS.lastOrNull { it * 60 + 15 <= nowMinutes }
        if (pastHour == null) {
            // 자정 넘어 첫 발표(02:15) 전이면 전날 23시 발표를 쓴다
            cal.add(Calendar.DAY_OF_MONTH, -1)
            cal.set(Calendar.HOUR_OF_DAY, 23)
        } else {
            cal.set(Calendar.HOUR_OF_DAY, pastHour)
        }
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        val baseDate = SimpleDateFormat("yyyyMMdd", Locale.KOREA).format(cal.time)
        val baseTime = SimpleDateFormat("HHmm", Locale.KOREA).format(cal.time)
        return baseDate to baseTime
    }

    /** 기상청 API는 TourAPI처럼 items가 { "item": [...] }로 감싸여 온다 */
    private fun extractWeatherItems(response: TourApiResponse): List<JsonObject> {
        val items = response.response.body.items ?: return emptyList()
        return when {
            items.isJsonArray -> items.asJsonArray.map { it.asJsonObject }
            items.isJsonObject -> {
                val itemElement = items.asJsonObject.get("item") ?: return emptyList()
                when {
                    itemElement.isJsonArray -> itemElement.asJsonArray.map { it.asJsonObject }
                    itemElement.isJsonObject -> listOf(itemElement.asJsonObject)
                    else -> emptyList()
                }
            }
            else -> emptyList()
        }
    }
}
