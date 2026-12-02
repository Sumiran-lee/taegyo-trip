package com.example.baby_trip_finall.data.tour

import com.example.baby_trip_finall.BuildConfig

/** 화면에 보여줄 수 있게 다듬은 걷기여행 코스 */
data class WalkingCourse(
    val id: String,
    val title: String,
    /** km 단위. 못 읽으면 null */
    val distanceKm: Double?,
    /** 분 단위. 못 읽으면 null */
    val durationMinutes: Int?,
    /** 1(쉬움/완만) ~ 3(힘듦/경사 있음) */
    val level: Int?,
    val summary: String,
    val regionLabel: String,
    val gpxUrl: String?
)

/** 걷기여행 코스의 난이도 숫자를 화면용 문구로 바꾼다 */
fun walkingCourseLevelLabel(level: Int?): String = when (level) {
    1 -> "쉬움 · 완만해요"
    2 -> "보통"
    3 -> "힘듦 · 경사 있어요"
    else -> "난이도 정보 없음"
}

/** "N시간 M분" 형태로 바꾼다 */
fun formatDurationMinutes(minutes: Int?): String? {
    if (minutes == null || minutes <= 0) return null
    val hours = minutes / 60
    val mins = minutes % 60
    return when {
        hours > 0 && mins > 0 -> "${hours}시간 ${mins}분"
        hours > 0 -> "${hours}시간"
        else -> "${mins}분"
    }
}

/** 우리 앱이 쓰는 정식 도/시 이름을 두루누비의 축약된 시/도 이름으로 바꾼다 */
private val PROVINCE_TO_DURUNUBI_SHORT = mapOf(
    "서울특별시" to "서울",
    "부산광역시" to "부산",
    "대구광역시" to "대구",
    "인천광역시" to "인천",
    "광주광역시" to "광주",
    "대전광역시" to "대전",
    "울산광역시" to "울산",
    "세종특별자치시" to "세종",
    "경기도" to "경기",
    "강원특별자치도" to "강원",
    "충청북도" to "충북",
    "충청남도" to "충남",
    "전북특별자치도" to "전북",
    "전라남도" to "전남",
    "경상북도" to "경북",
    "경상남도" to "경남",
    "제주특별자치도" to "제주"
)

object DurunubiRepository {
    private var cachedCourses: List<WalkingCourse>? = null

    private suspend fun allCourses(): List<WalkingCourse> {
        cachedCourses?.let { return it }
        val response = TourApiClient.service.getDurunubiCourses(
            serviceKey = BuildConfig.TOUR_API_KEY,
            numOfRows = 300,
            pageNo = 1,
            mobileOs = "AND",
            mobileApp = "BabyTrip",
            type = "json"
        )
        val courses = extractItems<DurunubiCourseItem>(response)
            .filter { it.crsKorNm.isNotBlank() }
            .map { it.toWalkingCourse() }
        cachedCourses = courses
        return courses
    }

    suspend fun getWalkingCourses(regionText: String): Result<List<WalkingCourse>> {
        return try {
            val parts = regionText.trim().split(" ", limit = 2)
            val province = parts.getOrNull(0).orEmpty()
            val city = parts.getOrNull(1)
            val shortProvince = PROVINCE_TO_DURUNUBI_SHORT[province] ?: province.take(2)

            val all = allCourses()
            val sameCity = if (!city.isNullOrBlank() && city != "전체") {
                all.filter { it.regionLabel.contains(shortProvince) && it.regionLabel.contains(city) }
            } else {
                emptyList()
            }
            val result = sameCity.ifEmpty { all.filter { it.regionLabel.contains(shortProvince) } }
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun DurunubiCourseItem.toWalkingCourse() = WalkingCourse(
        id = crsIdx,
        title = crsKorNm,
        distanceKm = crsDstnc.toDoubleOrNull(),
        durationMinutes = crsTotlRqrmHour.toIntOrNull(),
        level = crsLevel.toIntOrNull(),
        summary = crsSummary.replace("<br>", "\n").replace("- ", "").trim(),
        regionLabel = sigun,
        gpxUrl = gpxpath.takeIf { it.isNotBlank() }
    )
}
