package com.example.baby_trip_finall.ui.screen.home

import androidx.annotation.DrawableRes
import com.example.baby_trip_finall.R
import java.util.Calendar

/** 하루를 4구간으로 나눈 시간대. 히어로 배경/문구가 이 값에 따라 바뀐다 */
enum class DayPeriod { MORNING, AFTERNOON, SUNSET, NIGHT }

private fun currentHourOfDay(): Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

/** 기기의 현재 시각을 기준으로 시간대를 고른다 */
fun currentDayPeriod(hour: Int = currentHourOfDay()): DayPeriod = when (hour) {
    in 5..9 -> DayPeriod.MORNING
    in 10..16 -> DayPeriod.AFTERNOON
    in 17..19 -> DayPeriod.SUNSET
    else -> DayPeriod.NIGHT
}

/** 시간대별 히어로 배경 이미지 */
@DrawableRes
fun heroBackgroundRes(period: DayPeriod): Int = when (period) {
    DayPeriod.MORNING -> R.drawable.img_dawn
    DayPeriod.AFTERNOON -> R.drawable.img_day
    DayPeriod.SUNSET -> R.drawable.img_sunset
    DayPeriod.NIGHT -> R.drawable.img_evening
}

/** 콜드 스타트마다 랜덤으로 고르는 콩이 이미지 후보 */
val KONGI_HERO_IMAGES = listOf(R.drawable.img_kong_hi, R.drawable.img_kong_hi_2)

data class RecommendedPlace(
    val weekRange: IntRange = 1..40,
    val title: String,
    val description: String,
    /** 소요시간/가격대/체크인시간 등 카드마다 성격이 다른 한 줄 — 자유 문구로 둔다 */
    val infoLabel: String,
    val regionLabel: String,
    val imageUrl: String,
    val latitude: Double,
    val longitude: Double,
    val contentId: String,
    val contentTypeId: String
)

val RECOMMENDED_DESTINATIONS = listOf(
    RecommendedPlace(
        title = "북악산 산책",
        description = "완만한 경사도, 가벼운 트레킹 어때요?",
        infoLabel = "편도 약 50분",
        regionLabel = "서울 종로구",
        imageUrl = "https://tong.visitkorea.or.kr/cms/resource/31/3590031_image2_1.jpg".toHttpsUrl(),
        latitude = 37.5931538442,
        longitude = 126.9737151476,
        contentId = "809190",
        contentTypeId = "12"
    ),
    RecommendedPlace(
        title = "사직공원 나들이",
        description = "평지가 많아 부담 없이 걸을 수 있어요",
        infoLabel = "관람 약 40분",
        regionLabel = "서울 종로구",
        imageUrl = "https://tong.visitkorea.or.kr/cms/resource/83/3400583_image2_1.JPG".toHttpsUrl(),
        latitude = 37.5758446558,
        longitude = 126.9687216489,
        contentId = "127942",
        contentTypeId = "12"
    )
)

private fun String.toHttpsUrl(): String = if (startsWith("http://")) "https://" + removePrefix("http://") else this
