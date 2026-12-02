package com.example.baby_trip_finall.data.air

import com.example.baby_trip_finall.BuildConfig
import com.example.baby_trip_finall.data.tour.TourApiResponse
import com.example.baby_trip_finall.data.tour.stringField
import com.google.gson.JsonObject
import kotlin.math.roundToInt

private val PROVINCE_TO_SIDO_NAME = mapOf(
    "서울특별시" to "서울",
    "경기도" to "경기",
    "부산광역시" to "부산",
    "대구광역시" to "대구",
    "인천광역시" to "인천",
    "광주광역시" to "광주",
    "대전광역시" to "대전",
    "울산광역시" to "울산",
    "세종특별자치시" to "세종",
    "강원특별자치도" to "강원",
    "충청북도" to "충북",
    "충청남도" to "충남",
    "전북특별자치도" to "전북",
    "전라남도" to "전남",
    "경상북도" to "경북",
    "경상남도" to "경남",
    "제주특별자치도" to "제주",
    "강원도" to "강원",
    "전라북도" to "전북"
)

object AirQualityRepository {

    /** "서울특별시 종로구"처럼 "시/도 시/군/구"로 합쳐진 지역 문자열에서 시/도 부분만 뽑는다 */
    fun provinceOf(regionLabel: String): String = regionLabel.trim().substringBefore(' ')

    suspend fun getAirQualityLevel(regionLabel: String): Result<AirQualityLevel?> {
        val sidoName = PROVINCE_TO_SIDO_NAME[provinceOf(regionLabel)] ?: return Result.success(null)
        return try {
            val response = AirQualityApiClient.service.getCtprvnRltmMesureDnsty(
                serviceKey = BuildConfig.TOUR_API_KEY,
                sidoName = sidoName,
                numOfRows = 100,
                pageNo = 1,
                ver = "1.3",
                returnType = "json"
            )
            val stationGrades = extractAirQualityItems(response).mapNotNull { item ->
                // 1시간 기준 등급(더 실시간)이 있으면 그걸, 없으면 일반 등급을 쓴다
                val pm10 = item.stringField("pm10Grade1h").toIntOrNull() ?: item.stringField("pm10Grade").toIntOrNull()
                val pm25 = item.stringField("pm25Grade1h").toIntOrNull() ?: item.stringField("pm25Grade").toIntOrNull()
                listOfNotNull(pm10, pm25).filter { it in 1..4 }.maxOrNull()
            }
            if (stationGrades.isEmpty()) return Result.success(null)
            val averageGrade = (stationGrades.sum().toDouble() / stationGrades.size).roundToInt().coerceIn(1, 4)
            Result.success(AirQualityLevel.fromGrade(averageGrade))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun extractAirQualityItems(response: TourApiResponse): List<JsonObject> {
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
