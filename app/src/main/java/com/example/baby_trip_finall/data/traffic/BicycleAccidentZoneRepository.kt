package com.example.baby_trip_finall.data.traffic

import com.example.baby_trip_finall.BuildConfig
import com.google.gson.JsonObject
import retrofit2.http.GET
import retrofit2.http.Query

/** 지도에 반투명 원으로 표시할 자전거 사고 다발 구역 하나 */
data class BicycleAccidentZone(
    val id: String,
    /** "경기도 수원시 장안구 영화동(화홍초교 부근)"처럼 사람이 읽을 수 있는 지점 설명 */
    val spotName: String,
    val occurrenceCount: Int,
    val casualtyCount: Int,
    val latitude: Double,
    val longitude: Double
)

private interface BicycleAccidentZoneApiService {
    @GET("getRestFrequentzoneBicycle")
    suspend fun getFrequentZones(
        @Query("serviceKey") serviceKey: String,
        @Query("searchYearCd") searchYearCd: String,
        @Query("siDo") siDo: String,
        @Query("guGun") guGun: String,
        @Query("type") type: String,
        @Query("numOfRows") numOfRows: Int,
        @Query("pageNo") pageNo: Int
    ): JsonObject
}

private object BicycleAccidentZoneApiClient {
    private const val BASE_URL = "https://apis.data.go.kr/B552061/frequentzoneBicycle/"

    val service: BicycleAccidentZoneApiService by lazy {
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
            .create(BicycleAccidentZoneApiService::class.java)
    }
}

/** 시/도 단위로 그 해의 자전거 사고 다발 구역을 전부 받아온다 */
object BicycleAccidentZoneRepository {
    const val DEFAULT_YEAR = "2024"

    private val FALLBACK_YEARS = listOf("2024", "2023", "2022")

    suspend fun getZonesForSido(sidoCode: String, year: String = DEFAULT_YEAR): Result<List<BicycleAccidentZone>> {
        val years = if (year == DEFAULT_YEAR) FALLBACK_YEARS else listOf(year)
        var lastFailure: Exception? = null
        for (y in years) {
            try {
                val zones = fetchZonesForYear(sidoCode, y)
                if (zones.isNotEmpty()) return Result.success(zones)
            } catch (e: Exception) {
                lastFailure = e
            }
        }
        // 전부 비어있었지만 에러는 없었다면 빈 목록으로 성공 처리
        return lastFailure?.let { Result.failure(it) } ?: Result.success(emptyList())
    }

    private suspend fun fetchZonesForYear(sidoCode: String, year: String): List<BicycleAccidentZone> {
        val first = BicycleAccidentZoneApiClient.service.getFrequentZones(
            serviceKey = BuildConfig.TOUR_API_KEY,
            searchYearCd = year,
            siDo = sidoCode,
            guGun = "",
            type = "json",
            numOfRows = 200,
            pageNo = 1
        )
        val zones = extractZoneItems(first).mapNotNull { it.toBicycleAccidentZone() }.toMutableList()

        // 시/도 전체 구역이 200곳을 넘는 경우에는 두 번째 페이지까지만 더 받아온다
        val totalCount = first.get("totalCount")?.takeIf { !it.isJsonNull }?.asInt ?: 0
        if (totalCount > 200) {
            val second = BicycleAccidentZoneApiClient.service.getFrequentZones(
                serviceKey = BuildConfig.TOUR_API_KEY,
                searchYearCd = year,
                siDo = sidoCode,
                guGun = "",
                type = "json",
                numOfRows = 200,
                pageNo = 2
            )
            zones += extractZoneItems(second).mapNotNull { it.toBicycleAccidentZone() }
        }
        return zones
    }

    private fun extractZoneItems(response: JsonObject): List<JsonObject> {
        val items = response.get("items")?.takeIf { !it.isJsonNull } ?: return emptyList()
        if (!items.isJsonObject) return emptyList()
        val itemElement = items.asJsonObject.get("item") ?: return emptyList()
        return when {
            itemElement.isJsonArray -> itemElement.asJsonArray.map { it.asJsonObject }
            itemElement.isJsonObject -> listOf(itemElement.asJsonObject)
            else -> emptyList()
        }
    }

    private fun JsonObject.toBicycleAccidentZone(): BicycleAccidentZone? {
        val lat = get("la_crd")?.takeIf { !it.isJsonNull }?.asString?.toDoubleOrNull() ?: return null
        val lon = get("lo_crd")?.takeIf { !it.isJsonNull }?.asString?.toDoubleOrNull() ?: return null
        val id = get("afos_fid")?.takeIf { !it.isJsonNull }?.asString
            ?: get("spot_cd")?.takeIf { !it.isJsonNull }?.asString
            ?: "$lat,$lon"
        return BicycleAccidentZone(
            id = id,
            spotName = get("spot_nm")?.takeIf { !it.isJsonNull }?.asString.orEmpty(),
            occurrenceCount = get("occrrnc_cnt")?.takeIf { !it.isJsonNull }?.asInt ?: 0,
            casualtyCount = get("caslt_cnt")?.takeIf { !it.isJsonNull }?.asInt ?: 0,
            latitude = lat,
            longitude = lon
        )
    }
}

/** Android Geocoder의 adminArea를 이 API가 요구하는 2자리 시/도 코드로 바꾼다 */
object SidoCodes {
    private val NAME_TO_CODE = mapOf(
        "서울특별시" to "11", "서울시" to "11", "서울" to "11",
        "부산광역시" to "26", "부산시" to "26", "부산" to "26",
        "대구광역시" to "27", "대구시" to "27", "대구" to "27",
        "인천광역시" to "28", "인천시" to "28", "인천" to "28",
        "광주광역시" to "29", "광주시" to "29", "광주" to "29",
        "대전광역시" to "30", "대전시" to "30", "대전" to "30",
        "울산광역시" to "31", "울산시" to "31", "울산" to "31",
        "세종특별자치시" to "36", "세종시" to "36", "세종" to "36",
        "경기도" to "41", "경기" to "41",
        "강원특별자치도" to "51", "강원도" to "51", "강원" to "51",
        "충청북도" to "43", "충북" to "43",
        "충청남도" to "44", "충남" to "44",
        "전북특별자치도" to "52", "전라북도" to "52", "전북" to "52",
        "전라남도" to "46", "전남" to "46",
        "경상북도" to "47", "경북" to "47",
        "경상남도" to "48", "경남" to "48",
        "제주특별자치도" to "50", "제주도" to "50", "제주" to "50"
    )

    fun codeForAdminArea(adminArea: String?): String? {
        if (adminArea.isNullOrBlank()) return null
        NAME_TO_CODE[adminArea]?.let { return it }
        // "경기도 이천시"처럼 시/군/구까지 같이 온 경우 앞부분만으로도 다시 시도해본다
        val firstWord = adminArea.trim().substringBefore(' ')
        return NAME_TO_CODE[firstWord]
    }
}
