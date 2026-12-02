package com.example.baby_trip_finall.data.tour

import com.example.baby_trip_finall.BuildConfig

private val PROVINCE_NAME_TO_TOUR_API_NAME = mapOf(
    "서울특별시" to "서울",
    "인천광역시" to "인천",
    "대전광역시" to "대전",
    "대구광역시" to "대구",
    "광주광역시" to "광주",
    "부산광역시" to "부산",
    "울산광역시" to "울산"
)

object TourAreaCodeRepository {
    private var provinceCodeCache: Map<String, String>? = null
    private val sigunguCodeCache = mutableMapOf<String, Map<String, String>>()

    private suspend fun provinceCodes(): Map<String, String> {
        provinceCodeCache?.let { return it }
        val response = TourApiClient.service.getAreaCodes(
            serviceKey = BuildConfig.TOUR_API_KEY,
            areaCode = null,
            numOfRows = 100,
            pageNo = 1,
            mobileOs = "AND",
            mobileApp = "BabyTrip",
            type = "json"
        )
        val map = extractItems<AreaCodeItem>(response).associate { it.name to it.code }
        provinceCodeCache = map
        return map
    }

    private suspend fun sigunguCodes(areaCode: String): Map<String, String> {
        sigunguCodeCache[areaCode]?.let { return it }
        val response = TourApiClient.service.getAreaCodes(
            serviceKey = BuildConfig.TOUR_API_KEY,
            areaCode = areaCode,
            numOfRows = 100,
            pageNo = 1,
            mobileOs = "AND",
            mobileApp = "BabyTrip",
            type = "json"
        )
        val map = extractItems<AreaCodeItem>(response).associate { it.name to it.code }
        sigunguCodeCache[areaCode] = map
        return map
    }

    /** "서울특별시 종로구" 같은 지역 문자열을 (areaCode, sigunguCode)로 바꾼다 */
    suspend fun resolve(regionText: String): Pair<String, String?>? {
        val parts = regionText.trim().split(" ", limit = 2)
        val provinceName = parts.getOrNull(0)?.takeIf { it.isNotBlank() } ?: return null
        val cityName = parts.getOrNull(1)

        val tourProvinceName = PROVINCE_NAME_TO_TOUR_API_NAME[provinceName] ?: provinceName
        val areaCode = provinceCodes()[tourProvinceName] ?: return null

        if (cityName.isNullOrBlank() || cityName == "전체") {
            return areaCode to null
        }

        val sigunguCode = sigunguCodes(areaCode)[cityName]
        return areaCode to sigunguCode
    }
}
