package com.example.baby_trip_finall.data.hospital

import com.example.baby_trip_finall.BuildConfig
import com.example.baby_trip_finall.data.tour.TourApiResponse
import com.google.gson.JsonObject
import retrofit2.http.GET
import retrofit2.http.Query

/** 지도에 찍을 병원 하나 */
data class HospitalMarker(
    val id: String,
    val name: String,
    val address: String,
    val tel: String?,
    val latitude: Double,
    val longitude: Double,
    val distanceKm: Double?,
    val hours: String?
)

/** 병원 상세(getEgytBassInfoInqire) — 진료과목·응급실 운영여부·요일별 진료시간을 담는다 */
data class HospitalDetail(
    val hpid: String,
    val departments: Set<String>,
    val hasEmergencyRoom: Boolean,
    val weeklyHours: Map<Int, Pair<String, String>>,
    val info: String?
)

/** "지금 당장" 분만(정상/고위험)을 받을 수 있는지 */
data class DeliveryCapacity(
    val normalDelivery: Boolean?,
    val highRiskDelivery: Boolean?
)

/** 국립중앙의료원 응급의료정보 Retrofit 인터페이스 */
interface HospitalApiService {
    /** 위치기반 응급의료기관 조회 — 좌표 기준으로 가까운 병원을 거리순으로 바로 내려준다 */
    @GET("https://apis.data.go.kr/B552657/ErmctInfoInqireService/getEgytLcinfoInqire")
    suspend fun getNearbyHospitals(
        @Query("serviceKey") serviceKey: String,
        @Query("WGS84_LON") lon: Double,
        @Query("WGS84_LAT") lat: Double,
        @Query("pageNo") pageNo: Int,
        @Query("numOfRows") numOfRows: Int,
        @Query("_type") type: String
    ): TourApiResponse

    /** 기관별 상세정보 조회 */
    @GET("https://apis.data.go.kr/B552657/ErmctInfoInqireService/getEgytBassInfoInqire")
    suspend fun getHospitalDetail(
        @Query("serviceKey") serviceKey: String,
        @Query("HPID") hpid: String,
        @Query("pageNo") pageNo: Int,
        @Query("numOfRows") numOfRows: Int,
        @Query("_type") type: String
    ): JsonObject

    /** 중증질환자 수용가능정보 */
    @GET("https://apis.data.go.kr/B552657/ErmctInfoInqireService/getSrsillDissAceptncPosblInfoInqire")
    suspend fun getSevereAcceptance(
        @Query("serviceKey") serviceKey: String,
        @Query("HPID") hpid: String,
        @Query("pageNo") pageNo: Int,
        @Query("numOfRows") numOfRows: Int,
        @Query("_type") type: String
    ): JsonObject
}

object HospitalApiClient {
    private const val BASE_URL = "https://apis.data.go.kr/B552657/ErmctInfoInqireService/"

    val service: HospitalApiService by lazy {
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
            .create(HospitalApiService::class.java)
    }
}

val HOSPITAL_DEPARTMENT_OPTIONS = listOf("내과", "치과", "이비인후과", "정형외과", "피부과", "기타")

/** 국립중앙의료원 응급의료정보로 "내 위치 근처 병원"을 가져온다 */
object HospitalRepository {
    suspend fun getNearbyHospitals(lat: Double, lon: Double, radiusResultCount: Int = 20): Result<List<HospitalMarker>> {
        return try {
            val response = HospitalApiClient.service.getNearbyHospitals(
                serviceKey = BuildConfig.TOUR_API_KEY,
                lon = lon,
                lat = lat,
                pageNo = 1,
                numOfRows = radiusResultCount,
                type = "json"
            )
            val items = extractHospitalItems(response)
            Result.success(items.mapNotNull { it.toHospitalMarker() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private val cacheContext get() = com.example.baby_trip_finall.GlobalApplication.instance

    // 진료과목/응급실 여부는 자주 안 바뀌는 정보라 길게(7일) 재사용한다
    private const val HOSPITAL_DETAIL_TTL_MILLIS = 7L * 24 * 60 * 60 * 1000
    private const val DELIVERY_CAPACITY_TTL_MILLIS = 30L * 60 * 1000

    /** 병원 하나의 상세를 가져온다 */
    suspend fun getHospitalDetail(hpid: String): HospitalDetail? {
        val cachedPair = runCatching { getCachedHospitalDetail(cacheContext, hpid) }.getOrNull()
        val cached = cachedPair?.first
        val now = System.currentTimeMillis()
        if (cachedPair != null && now - cachedPair.second < HOSPITAL_DETAIL_TTL_MILLIS) {
            return cached
        }
        val fetched = try {
            val response = HospitalApiClient.service.getHospitalDetail(
                serviceKey = BuildConfig.TOUR_API_KEY,
                hpid = hpid,
                pageNo = 1,
                numOfRows = 1,
                type = "json"
            )
            val item = response
                .getAsJsonObject("response")
                ?.getAsJsonObject("body")
                ?.getAsJsonObject("items")
                ?.get("item")
                ?.let { if (it.isJsonArray) it.asJsonArray.firstOrNull()?.asJsonObject else it.asJsonObject }
                ?: return cached

            val departments = item.get("dgidIdName")?.takeIf { !it.isJsonNull }?.asString
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotBlank() }
                ?.toSet()
                .orEmpty()
            val hasEr = item.get("dutyEryn")?.takeIf { !it.isJsonNull }?.asString?.toIntOrNull() == 1
            val weeklyHours = (1..7).mapNotNull { day ->
                val open = item.get("dutyTime${day}s")?.takeIf { !it.isJsonNull }?.asString
                val close = item.get("dutyTime${day}c")?.takeIf { !it.isJsonNull }?.asString
                if (!open.isNullOrBlank() && !close.isNullOrBlank()) day to (open to close) else null
            }.toMap()

            HospitalDetail(
                hpid = hpid,
                departments = departments,
                hasEmergencyRoom = hasEr,
                weeklyHours = weeklyHours,
                info = item.get("dutyInf")?.takeIf { !it.isJsonNull }?.asString?.takeIf { it.isNotBlank() }
            )
        } catch (e: Exception) {
            null
        }
        return if (fetched != null) {
            runCatching { putCachedHospitalDetail(cacheContext, fetched, now) }
            fetched
        } else {
            cached
        }
    }

    /** 분만(정상/고위험) 실시간 수용가능 여부를 가져온다 */
    suspend fun getDeliveryCapacity(hpid: String): DeliveryCapacity? {
        val cachedPair = runCatching { getCachedDeliveryCapacity(cacheContext, hpid) }.getOrNull()
        val cached = cachedPair?.first
        val now = System.currentTimeMillis()
        if (cachedPair != null && now - cachedPair.second < DELIVERY_CAPACITY_TTL_MILLIS) {
            return cached
        }
        val fetched = try {
            val response = HospitalApiClient.service.getSevereAcceptance(
                serviceKey = BuildConfig.TOUR_API_KEY,
                hpid = hpid,
                pageNo = 1,
                numOfRows = 1,
                type = "json"
            )
            val item = response
                .getAsJsonObject("response")
                ?.getAsJsonObject("body")
                ?.getAsJsonObject("items")
                ?.get("item")
                ?.let { if (it.isJsonArray) it.asJsonArray.firstOrNull()?.asJsonObject else it.asJsonObject }
                ?: return cached
            fun parseYn(key: String): Boolean? = when (item.get(key)?.takeIf { !it.isJsonNull }?.asString?.trim()) {
                "Y" -> true
                "불가능" -> false
                else -> null // "정보미제공" 등 — 모른다는 뜻이라 null 그대로 둔다(지어내지 않는다)
            }
            DeliveryCapacity(
                normalDelivery = parseYn("MKioskTy25"),
                highRiskDelivery = parseYn("MKioskTy26")
            )
        } catch (e: Exception) {
            null
        }
        return if (fetched != null) {
            runCatching { putCachedDeliveryCapacity(cacheContext, hpid, fetched, now) }
            fetched
        } else {
            cached
        }
    }

    fun matchesDepartmentFilter(detail: HospitalDetail, filter: String): Boolean {
        val named = HOSPITAL_DEPARTMENT_OPTIONS - "기타"
        return if (filter == "기타") {
            detail.departments.any { dept -> named.none { dept.contains(it) } }
        } else {
            detail.departments.any { it.contains(filter) }
        }
    }

    private fun formatHHmm(raw: String): String {
        val padded = raw.trim().padStart(4, '0')
        if (padded.length != 4 || padded.any { !it.isDigit() }) return raw
        return "${padded.substring(0, 2)}:${padded.substring(2, 4)}"
    }

    /** [HospitalDetail.weeklyHours] 중 오늘 요일 것을 골라 지금 진료중인지 판단한다 */
    fun businessStatus(detail: HospitalDetail, now: java.time.LocalDateTime = java.time.LocalDateTime.now()): String? {
        val today = detail.weeklyHours[now.dayOfWeek.value] ?: return "금일 휴진"
        val open = runCatching { java.time.LocalTime.parse(formatHHmm(today.first)) }.getOrNull() ?: return null
        val close = runCatching { java.time.LocalTime.parse(formatHHmm(today.second)) }.getOrNull() ?: return null
        if (close <= open) return null
        val nowTime = now.toLocalTime()
        val range = "${formatHHmm(today.first)}~${formatHHmm(today.second)}"
        return when {
            nowTime.isBefore(open) -> "진료 전 · $range"
            nowTime.isBefore(close) -> "진료중 · $range"
            else -> "금일 진료 종료"
        }
    }

    private fun JsonObject.toHospitalMarker(): HospitalMarker? {
        val lat = get("latitude")?.takeIf { !it.isJsonNull }?.asString?.toDoubleOrNull() ?: return null
        val lon = get("longitude")?.takeIf { !it.isJsonNull }?.asString?.toDoubleOrNull() ?: return null
        return HospitalMarker(
            id = get("hpid")?.takeIf { !it.isJsonNull }?.asString ?: return null,
            name = get("dutyName")?.takeIf { !it.isJsonNull }?.asString.orEmpty(),
            address = get("dutyAddr")?.takeIf { !it.isJsonNull }?.asString.orEmpty(),
            tel = get("dutyTel1")?.takeIf { !it.isJsonNull }?.asString?.takeIf { it.isNotBlank() },
            latitude = lat,
            longitude = lon,
            distanceKm = get("distance")?.takeIf { !it.isJsonNull }?.asString?.toDoubleOrNull(),
            hours = null
        )
    }

    /** 이 API는 TourAPI처럼 items가 { "item": [...] }로 온다 */
    private fun extractHospitalItems(response: TourApiResponse): List<JsonObject> {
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
