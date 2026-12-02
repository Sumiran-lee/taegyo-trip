package com.example.baby_trip_finall.data.mart

import com.example.baby_trip_finall.BuildConfig
import com.example.baby_trip_finall.data.tour.TourCategory
import com.example.baby_trip_finall.data.tour.TourRepository
import com.example.baby_trip_finall.data.tour.businessHoursStatus
import com.example.baby_trip_finall.data.tour.distanceKm
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import retrofit2.http.GET
import retrofit2.http.Query

/** 마트(슈퍼마켓)/편의점/과일·채소/시장/약국 — 지도 마커 아이콘을 다르게 그리는 데 쓴다 */
enum class MartCategory { SUPERMARKET, CONVENIENCE, PRODUCE, MARKET, PHARMACY }

/** 지도에 찍을 마트/편의점 하나 */
data class MartSpot(
    val id: String,
    val name: String,
    val category: MartCategory,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    /** 약국만 실제 영업시간을 알아서 채워진다 */
    val businessStatus: String? = null
)

/** 소상공인시장진흥공단_상가(상권)정보(sdsc2) 반경 조회 응답 한 건 — 필요한 필드만 골랐다 */
private data class MartApiItem(
    val bizesId: String?,
    val bizesNm: String?,
    val brchNm: String?,
    val rdnmAdr: String?,
    val lnoAdr: String?,
    val lon: Double?,
    val lat: Double?
)

private data class MartApiBody(val items: List<MartApiItem>?)
private data class MartApiResponse(val body: MartApiBody?)

private interface MartApiService {
    @GET("storeListInRadius")
    suspend fun getStoresInRadius(
        @Query("serviceKey") serviceKey: String,
        @Query("cx") cx: Double,
        @Query("cy") cy: Double,
        @Query("radius") radius: Int,
        @Query("indsSclsCd") indsSclsCd: String,
        @Query("type") type: String,
        @Query("numOfRows") numOfRows: Int
    ): MartApiResponse

    /** 국립중앙의료원 "전국 약국 정보 조회 서비스" — 소상공인 상가정보와 달리 요일별 영업시간까지 같이 온다 */
    @GET("https://apis.data.go.kr/B552657/ErmctInsttInfoInqireService/getParmacyListInfoInqire")
    suspend fun getPharmacyListWithHours(
        @Query("serviceKey") serviceKey: String,
        @Query("Q0") sido: String,
        @Query("Q1") sigungu: String,
        @Query("pageNo") pageNo: Int,
        @Query("numOfRows") numOfRows: Int,
        @Query("_type") type: String
    ): com.google.gson.JsonObject
}

private object MartApiClient {
    private const val BASE_URL = "https://apis.data.go.kr/B553077/api/open/sdsc2/"

    val service: MartApiService by lazy {
        val logging = okhttp3.logging.HttpLoggingInterceptor().apply {
            level = okhttp3.logging.HttpLoggingInterceptor.Level.BASIC
        }
        val httpClient = okhttp3.OkHttpClient.Builder()
            .connectTimeout(20, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(20, java.util.concurrent.TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
        retrofit2.Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(httpClient)
            .addConverterFactory(retrofit2.converter.gson.GsonConverterFactory.create())
            .build()
            .create(MartApiService::class.java)
    }
}

/** 소상공인시장진흥공단_상가(상권)정보로 반경 내 마트(슈퍼마켓)/편의점을 가져온다 */
object MartRepository {
    private const val SUPERMARKET_CODE = "G20404"
    private const val CONVENIENCE_CODE = "G20405"
    private const val PRODUCE_CODE = "G20506" // 채소/과일 소매업
    private const val MAX_RADIUS_METERS = 1500
    private const val MIN_RADIUS_METERS = 300

    private const val LARGE_MART_LCLS2 = "SH03"
    private const val MARKET_LCLS2 = "SH06"

    /** 같은 매장으로 볼 좌표 오차 허용 범위(km) */
    private const val SAME_STORE_RADIUS_KM = 0.05

    /** "🛒 마트" 토글용 */
    suspend fun getNearbyMarts(latitude: Double, longitude: Double, radiusMeters: Int): Result<List<MartSpot>> {
        return try {
            val radius = radiusMeters.coerceIn(MIN_RADIUS_METERS, MAX_RADIUS_METERS)
            val (localSpots, tourLargeMarts, marketSpots) = coroutineScope {
                val localDeferred = listOf(
                    async { fetchCategory(latitude, longitude, radius, SUPERMARKET_CODE, MartCategory.SUPERMARKET) },
                    async { fetchCategory(latitude, longitude, radius, CONVENIENCE_CODE, MartCategory.CONVENIENCE) },
                    async { fetchCategory(latitude, longitude, radius, PRODUCE_CODE, MartCategory.PRODUCE) }
                )
                val tourLargeMartsDeferred = async { fetchTourShoppingSpots(latitude, longitude, radius, LARGE_MART_LCLS2, MartCategory.SUPERMARKET) }
                val marketDeferred = async { fetchTourShoppingSpots(latitude, longitude, radius, MARKET_LCLS2, MartCategory.MARKET) }
                Triple(localDeferred.awaitAll().flatten(), tourLargeMartsDeferred.await(), marketDeferred.await())
            }
            val supermarketsWithHours = attachShoppingBusinessHours(tourLargeMarts)
            val marketsWithHours = attachShoppingBusinessHours(marketSpots)
            val mergedSupermarkets = mergeSupermarkets(localSpots.filter { it.category == MartCategory.SUPERMARKET }, supermarketsWithHours)
            val others = localSpots.filter { it.category != MartCategory.SUPERMARKET }
            Result.success((mergedSupermarkets + others + marketsWithHours).distinctBy { it.id })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** TourAPI 쇼핑(38)에서 [lclsSystm2] 코드만 정확히 짚어서 가져온다 */
    private suspend fun fetchTourShoppingSpots(
        latitude: Double,
        longitude: Double,
        radiusMeters: Int,
        lclsSystm2: String,
        category: MartCategory
    ): List<MartSpot> {
        return try {
            TourRepository.getPlacesNear(
                lat = latitude,
                lon = longitude,
                category = TourCategory.SHOPPING,
                radiusMeters = radiusMeters,
                lclsSystm2 = lclsSystm2
            ).getOrDefault(emptyList()).mapNotNull { place ->
                val lat = place.latitude ?: return@mapNotNull null
                val lon = place.longitude ?: return@mapNotNull null
                MartSpot(id = place.id, name = place.title, category = category, address = place.address, latitude = lat, longitude = lon)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private suspend fun attachShoppingBusinessHours(spots: List<MartSpot>): List<MartSpot> {
        if (spots.isEmpty()) return spots
        return coroutineScope {
            spots.map { spot -> async { spot.copy(businessStatus = fetchShoppingBusinessHours(spot.id)) } }.awaitAll()
        }
    }

    private suspend fun fetchShoppingBusinessHours(contentId: String): String? {
        val detail = TourRepository.getPlaceDetail(contentId, TourCategory.SHOPPING.contentTypeId.toString()).getOrNull() ?: return null
        return businessHoursStatus(detail.useTime)
    }

    /** 대형마트(TourAPI SH03)와 소상공인 마트(G20404) 중 같은 매장으로 보이는 쌍을 하나로 합친다 */
    private fun mergeSupermarkets(local: List<MartSpot>, tourMarts: List<MartSpot>): List<MartSpot> {
        if (tourMarts.isEmpty()) return local
        val matchedLocalIds = mutableSetOf<String>()
        val resolved = mutableListOf<MartSpot>()
        for (tourMart in tourMarts) {
            val match = local.firstOrNull { it.id !in matchedLocalIds && isSameStore(it, tourMart) }
            if (match != null) matchedLocalIds += match.id
            resolved += when {
                match == null -> tourMart
                tourMart.businessStatus != null -> tourMart
                else -> match
            }
        }
        resolved += local.filterNot { it.id in matchedLocalIds }
        return resolved
    }

    private fun normalizedStoreName(name: String): String =
        name.replace(Regex("[\\s()·・\\-]"), "").lowercase()

    private fun isSameStore(a: MartSpot, b: MartSpot): Boolean {
        if (distanceKm(a.latitude, a.longitude, b.latitude, b.longitude) > SAME_STORE_RADIUS_KM) return false
        val na = normalizedStoreName(a.name)
        val nb = normalizedStoreName(b.name)
        if (na.isBlank() || nb.isBlank()) return false
        return na == nb || na.contains(nb) || nb.contains(na)
    }

    suspend fun getNearbyPharmacies(regionText: String): Result<List<MartSpot>> {
        return try {
            val sido = regionText.substringBefore(' ').trim()
            val sigungu = regionText.substringAfter(' ', "").trim()
            if (sido.isBlank()) return Result.success(emptyList())
            val response = MartApiClient.service.getPharmacyListWithHours(
                serviceKey = BuildConfig.TOUR_API_KEY,
                sido = sido,
                sigungu = sigungu,
                pageNo = 1,
                numOfRows = 100,
                type = "json"
            )
            val items = response
                .getAsJsonObject("response")
                ?.getAsJsonObject("body")
                ?.getAsJsonObject("items")
                ?.get("item")
                ?.let { if (it.isJsonArray) it.asJsonArray.toList() else listOf(it) }
                .orEmpty()
            Result.success(items.mapNotNull { it.asJsonObject.toPharmacySpot() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun pharmacyBusinessStatus(weeklyHours: Map<Int, Pair<String, String>>, now: java.time.LocalDateTime = java.time.LocalDateTime.now()): String? {
        val today = weeklyHours[now.dayOfWeek.value] ?: return "금일 휴무"
        fun fmt(raw: String): String {
            val padded = raw.trim().padStart(4, '0')
            if (padded.length != 4 || padded.any { !it.isDigit() }) return raw
            return "${padded.substring(0, 2)}:${padded.substring(2, 4)}"
        }
        val open = runCatching { java.time.LocalTime.parse(fmt(today.first)) }.getOrNull() ?: return null
        val closeRaw = fmt(today.second)
        val closeHour = closeRaw.substringBefore(':').toIntOrNull()
        val range = "${fmt(today.first)}~$closeRaw"
        if (closeHour == null || closeHour >= 24) return "영업시간 $range"
        val close = runCatching { java.time.LocalTime.parse(closeRaw) }.getOrNull() ?: return null
        if (close <= open) return null
        val nowTime = now.toLocalTime()
        return when {
            nowTime.isBefore(open) -> "영업 전 · $range"
            nowTime.isBefore(close) -> "영업중 · $range"
            else -> "금일 영업종료"
        }
    }

    private fun com.google.gson.JsonObject.toPharmacySpot(): MartSpot? {
        fun field(key: String): String? = get(key)?.takeIf { !it.isJsonNull }?.asString?.takeIf { it.isNotBlank() }
        val lat = field("wgs84Lat")?.toDoubleOrNull() ?: return null
        val lon = field("wgs84Lon")?.toDoubleOrNull() ?: return null
        val hpid = field("hpid") ?: "$lat,$lon"
        val weeklyHours = (1..8).mapNotNull { day ->
            val open = field("dutyTime${day}s")
            val close = field("dutyTime${day}c")
            if (open != null && close != null) day to (open to close) else null
        }.toMap()
        return MartSpot(
            id = hpid,
            name = field("dutyName") ?: "약국",
            category = MartCategory.PHARMACY,
            address = field("dutyAddr").orEmpty(),
            latitude = lat,
            longitude = lon,
            businessStatus = pharmacyBusinessStatus(weeklyHours)
        )
    }

    private suspend fun fetchCategory(
        latitude: Double,
        longitude: Double,
        radius: Int,
        industryCode: String,
        category: MartCategory
    ): List<MartSpot> {
        return try {
            MartApiClient.service.getStoresInRadius(
                serviceKey = BuildConfig.TOUR_API_KEY,
                cx = longitude,
                cy = latitude,
                radius = radius,
                indsSclsCd = industryCode,
                type = "json",
                numOfRows = 200
            ).body?.items.orEmpty().mapNotNull { it.toMartSpot(category) }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun MartApiItem.toMartSpot(category: MartCategory): MartSpot? {
        val itemLat = lat ?: return null
        val itemLon = lon ?: return null
        return MartSpot(
            id = bizesId ?: "$itemLat,$itemLon",
            name = listOfNotNull(bizesNm?.takeIf { it.isNotBlank() }, brchNm?.takeIf { it.isNotBlank() })
                .joinToString(" ")
                .ifBlank {
                    when (category) {
                        MartCategory.SUPERMARKET -> "마트"
                        MartCategory.CONVENIENCE -> "편의점"
                        MartCategory.PRODUCE -> "과일·채소"
                        MartCategory.MARKET -> "시장"
                        MartCategory.PHARMACY -> "약국"
                    }
                },
            category = category,
            address = rdnmAdr?.takeIf { it.isNotBlank() } ?: lnoAdr.orEmpty(),
            latitude = itemLat,
            longitude = itemLon
        )
    }
}
