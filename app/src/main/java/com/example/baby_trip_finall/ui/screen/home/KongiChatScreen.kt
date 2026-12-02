package com.example.baby_trip_finall.ui.screen.home

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import com.example.baby_trip_finall.ui.theme.KongiFontFamily
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.baby_trip_finall.R
import com.example.baby_trip_finall.data.air.AirQualityLevel
import com.example.baby_trip_finall.data.air.AirQualityRepository
import com.example.baby_trip_finall.data.hospital.HospitalMarker
import com.example.baby_trip_finall.data.hospital.HospitalRepository
import com.example.baby_trip_finall.data.mart.MartCategory
import com.example.baby_trip_finall.data.mart.MartRepository
import com.example.baby_trip_finall.data.mart.MartSpot
import com.example.baby_trip_finall.data.tour.DraftCourseHolder
import com.example.baby_trip_finall.data.tour.DurunubiRepository
import com.example.baby_trip_finall.data.tour.Restroom
import com.example.baby_trip_finall.data.tour.RestroomMapMarker
import com.example.baby_trip_finall.data.tour.RestroomRepository
import com.example.baby_trip_finall.data.tour.SavedCourse
import com.example.baby_trip_finall.data.tour.SavedCourseMart
import com.example.baby_trip_finall.data.tour.SavedCoursePlace
import com.example.baby_trip_finall.data.tour.SavedCourseRestStop
import com.example.baby_trip_finall.data.tour.SavedCourseRestroom
import com.example.baby_trip_finall.data.tour.SavedCourseStore
import com.example.baby_trip_finall.data.tour.SavedCourseWalkingCourse
import com.example.baby_trip_finall.data.tour.toSavedCoursePlace
import com.example.baby_trip_finall.data.tour.toTourPlace
import com.example.baby_trip_finall.data.tour.TourAreaCodeRepository
import com.example.baby_trip_finall.data.tour.TourCategory
import com.example.baby_trip_finall.data.tour.TourPlace
import com.example.baby_trip_finall.data.tour.TourRepository
import com.example.baby_trip_finall.data.tour.distanceKm
import com.example.baby_trip_finall.data.traffic.BicycleAccidentZone
import com.example.baby_trip_finall.data.traffic.BicycleAccidentZoneRepository
import com.example.baby_trip_finall.data.traffic.SidoCodes
import com.example.baby_trip_finall.data.weather.SkyCondition
import com.example.baby_trip_finall.data.weather.WeatherRepository
import com.example.baby_trip_finall.ui.theme.AccentGreen
import com.example.baby_trip_finall.ui.theme.AccentGreenDark
import com.example.baby_trip_finall.ui.theme.AccentGreenSoft
import com.example.baby_trip_finall.ui.theme.AppBackground
import com.example.baby_trip_finall.ui.theme.AppTextStyles
import com.example.baby_trip_finall.ui.theme.CardBackgroundGray
import com.example.baby_trip_finall.ui.theme.ErrorRed
import com.example.baby_trip_finall.ui.theme.NeutralBorder
import com.example.baby_trip_finall.ui.theme.TextDark
import com.example.baby_trip_finall.ui.theme.TextGray
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

// ── 임신 시기(초기/중기/후기)에 따라 콩알이가 묻는 질문·선택지 자체가 통째로 달라진다

private enum class KongiStage { EARLY, MID, LATE, FULL_TERM }

private fun kongiStageFor(week: Int?): KongiStage = when {
    week == null -> KongiStage.MID
    week <= 13 -> KongiStage.EARLY
    week <= 27 -> KongiStage.MID
    week <= 35 -> KongiStage.LATE
    else -> KongiStage.FULL_TERM
}

private fun KongiStage.label(): String = when (this) {
    KongiStage.EARLY -> "초기"
    KongiStage.MID -> "중기"
    KongiStage.LATE -> "후기"
    KongiStage.FULL_TERM -> "막달"
}

/** 보호자 역할 */
private enum class KongiRole { MOM, DAD }

private fun roleFor(guardianRole: String?): KongiRole = if (guardianRole == "아빠") KongiRole.DAD else KongiRole.MOM

/** 0단계 "안전 체크" 선택지 */
private enum class DangerSign(val label: String) {
    BLEEDING("피가 비쳐요"),
    SEVERE_ABDOMINAL_PAIN("배가 계속 심하게 아파요"),
    HEADACHE_OR_VISION("두통이 안 낫거나 눈이 침침해요"),
    SUDDEN_SWELLING("얼굴·손이 갑자기 많이 부었어요"),
    FEVER("열이 38도 이상이에요"),
    REDUCED_MOVEMENT("태동이 평소보다 줄었어요"),
    WATER_BREAKING("물 같은 게 흘러요"),
    SEVERE_VOMITING("토를 너무 많이 해서 물도 못 마셔요"),
    DOCTOR_ADVISED_AGAINST("담당 선생님이 여행을 말렸어요"),
    NONE("없어요, 괜찮아요")
}

/** 태동 감소는 20주 이후에나 의미가 있고, 양수 관련 신호는 후기·막달에만 노출한다 */
private fun dangerSignOptionsFor(week: Int?, stage: KongiStage): List<DangerSign> = buildList {
    add(DangerSign.BLEEDING)
    add(DangerSign.SEVERE_ABDOMINAL_PAIN)
    add(DangerSign.HEADACHE_OR_VISION)
    add(DangerSign.SUDDEN_SWELLING)
    add(DangerSign.FEVER)
    if (week == null || week >= 20) add(DangerSign.REDUCED_MOVEMENT)
    if (stage == KongiStage.LATE || stage == KongiStage.FULL_TERM) add(DangerSign.WATER_BREAKING)
    add(DangerSign.SEVERE_VOMITING)
    add(DangerSign.DOCTOR_ADVISED_AGAINST)
    add(DangerSign.NONE)
}

private fun safetyCheckQuestionFor(role: KongiRole): String = when (role) {
    KongiRole.MOM -> "출발 전에 하나만 확인할게요.\n아래 증상 중 하나라도 있나요?"
    KongiRole.DAD -> "출발 전에 꼭 확인할게요.\n아내분에게 아래 증상 중 하나라도 있나요?"
}

/** 1단계 "몸은 어떠세요?" 선택지(복수 선택) */
private enum class Symptom(val label: String) {
    NAUSEA("입덧·메스꺼움"),
    TIRED("피곤하고 졸려요"),
    FREQUENT_URINE("소변이 자주 마려워요"),
    DIZZY("어지러워요"),
    BACK_PAIN("허리가 아파요"),
    NAUSEA_REMAIN("입덧이 남아있어요"),
    LEG_CRAMP("다리가 저리거나 쥐가 나요"),
    SWELLING("다리·발이 부어요"),
    SHORT_BREATH("숨이 차고 속이 답답해요"),
    SLEEPLESS("잠을 잘 못 자서 피곤해요"),
    FINE("괜찮아요")
}

private fun symptomOptionsFor(stage: KongiStage, week: Int?): List<Symptom> = when (stage) {
    KongiStage.EARLY -> listOf(Symptom.NAUSEA, Symptom.TIRED, Symptom.FREQUENT_URINE, Symptom.DIZZY, Symptom.FINE)
    KongiStage.MID -> buildList {
        add(Symptom.BACK_PAIN)
        if (week == null || week <= 22) add(Symptom.NAUSEA_REMAIN)
        add(Symptom.LEG_CRAMP)
        add(Symptom.DIZZY)
        add(Symptom.FINE)
    }
    KongiStage.LATE, KongiStage.FULL_TERM ->
        listOf(Symptom.SWELLING, Symptom.BACK_PAIN, Symptom.FREQUENT_URINE, Symptom.SHORT_BREATH, Symptom.SLEEPLESS, Symptom.FINE)
}

private fun symptomsQuestionFor(role: KongiRole): String = when (role) {
    KongiRole.MOM -> "요즘 몸은 어떠세요?\n해당하는 걸 다 골라주세요."
    KongiRole.DAD -> "아내분의 요즘 컨디션은 어때요?\n해당하는 걸 다 골라주세요."
}

/** 증상을 고르면 이어지는 콩알이의 한 마디 */
private fun symptomFollowUp(symptom: Symptom): String = when (symptom) {
    Symptom.NAUSEA -> "입덧이 심하시군요🥺 많이 힘드시겠어요.\n혹시 뭘 드시면 좀 나아지세요?"
    Symptom.TIRED -> "많이 피곤하시죠🥺\n초기엔 몸이 적응하느라 그래요."
    Symptom.FREQUENT_URINE -> "화장실이 자주 가고 싶으시죠!\n 아기가 방광을 누르고 있어서 그래요.\n화장실 위치 촘촘하게 챙겨드릴게요!"
    Symptom.DIZZY -> "어지러우실 땐\n 무리하지 않는 게 최고예요.\n 오래 서 있으면 더 힘드세요, 아니면 가끔만 그러세요?"
    Symptom.BACK_PAIN -> "허리가 아프시는군요🥺\n배가 나오면서\n무게중심이 바뀌어서 그래요.\n지금 걷는 건 괜찮으세요, 아니면 최대한 덜 걷고 싶으세요?"
    Symptom.NAUSEA_REMAIN -> "입덧이 아직 남아있으시군요🥺\n혹시 뭘 드시면 좀 나아지나요?"
    Symptom.LEG_CRAMP -> "다리가 저리거나 쥐가 나면 많이 불편하시죠🥺\n자주 쉬어갈 수 있게 챙겨드릴게요."
    Symptom.SWELLING -> "다리가 많이 부으셨겠어요, 흔한 증상이에요.\n앉아서 쉴 수 있는 곳 위주로 갈까요, 아니면 그래도 좀 걷고 싶으세요?"
    Symptom.SHORT_BREATH -> "숨이 차고 답답하시면 힘드시죠🥺\n무리하지 않는 선에서 챙겨드릴게요."
    Symptom.SLEEPLESS -> "잠을 잘 못 주무셔서 피곤하시겠어요🥺\n편히 쉴 수 있는 곳 위주로 챙겨드릴게요."
    Symptom.FINE -> "다행이에요\n오늘 컨디션 좋으시다니 좋네요😊"
}

private fun careOptionsFor(symptom: Symptom): List<Pair<String, CareChoice>> = when (symptom) {
    // 입덧이 "심함"이든 "남아있음"이든 도움 되는 건 결국 같은 종류라 같은 선택지를 쓴다
    Symptom.NAUSEA, Symptom.NAUSEA_REMAIN -> listOf(
        "🍊 새콤한 과일" to CareChoice.FRUIT,
        "🥤 탄산·시원한 음료" to CareChoice.SODA,
        "담백한 간식" to CareChoice.PLAIN_SNACK,
        "그냥 참아요" to CareChoice.ENDURE
    )
    Symptom.BACK_PAIN -> listOf("평지면 괜찮아요" to CareChoice.FLAT_OK, "최대한 덜 걷고 싶어요" to CareChoice.LESS_WALK)
    Symptom.SWELLING -> listOf("앉아 쉴 곳 위주로" to CareChoice.SIT_REST, "조금은 걷고 싶어요" to CareChoice.STILL_WALK)
    Symptom.DIZZY -> listOf("오래 서 있으면 힘들어요" to CareChoice.LONG_STAND_HARD, "가끔만 그래요" to CareChoice.SOMETIMES)
    else -> emptyList()
}

private enum class CareChoice { FRUIT, SODA, PLAIN_SNACK, ENDURE, FLAT_OK, LESS_WALK, SIT_REST, STILL_WALK, LONG_STAND_HARD, SOMETIMES }

/** 증상(복수)+케어 선택을 실제 필터·가중치 값으로 바꾼 것 */
private data class ConditionProfile(
    val maxWalkLevel: Int = 2,
    val needSeat: Boolean = false,
    val restroomRadiusKm: Double = 3.0,
    val restroomWeight: Int = 1,
    val needSnackStore: Boolean = false,
    val avoidSteep: Boolean = false,
    val restIntervalMin: Int = 120,
    val maxKmCap: Int? = null,
    val preferDelivery: Boolean = false,
    val hospitalMaxKm: Double? = null
)

private fun ConditionProfile.stricterWalk(level: Int) = copy(maxWalkLevel = minOf(maxWalkLevel, level))
private fun ConditionProfile.stricterKmCap(candidate: Int) = copy(maxKmCap = maxKmCap?.let { minOf(it, candidate) } ?: candidate)
private fun ConditionProfile.stricterRestInterval(candidate: Int) = copy(restIntervalMin = minOf(restIntervalMin, candidate))

private fun buildConditionProfile(symptoms: Set<Symptom>, careChoices: Map<Symptom, CareChoice>, stage: KongiStage): ConditionProfile {
    var profile = ConditionProfile()
    if (Symptom.NAUSEA in symptoms || Symptom.NAUSEA_REMAIN in symptoms) profile = profile.copy(needSnackStore = true).stricterKmCap(40)
    if (Symptom.TIRED in symptoms) profile = profile.stricterWalk(1).copy(needSeat = true)
    if (Symptom.FREQUENT_URINE in symptoms) {
        profile = profile.copy(restroomRadiusKm = 1.0, restroomWeight = 3).stricterRestInterval(60)
    }
    if (Symptom.DIZZY in symptoms) profile = profile.stricterWalk(1).copy(needSeat = true, avoidSteep = true)
    if (Symptom.BACK_PAIN in symptoms) {
        val level = if (careChoices[Symptom.BACK_PAIN] == CareChoice.LESS_WALK) 0 else 1
        profile = profile.stricterWalk(level).copy(needSeat = true)
    }
    if (Symptom.LEG_CRAMP in symptoms) profile = profile.stricterWalk(1).stricterRestInterval(60)
    if (Symptom.SWELLING in symptoms) {
        val level = if (careChoices[Symptom.SWELLING] == CareChoice.SIT_REST) 0 else 1
        profile = profile.stricterWalk(level).copy(needSeat = true).stricterRestInterval(60)
    }
    if (Symptom.SHORT_BREATH in symptoms) profile = profile.stricterWalk(1).copy(avoidSteep = true)
    if (Symptom.SLEEPLESS in symptoms) profile = profile.copy(needSeat = true)
    profile = when (stage) {
        KongiStage.LATE -> profile.copy(preferDelivery = true, hospitalMaxKm = 20.0, avoidSteep = true)
        KongiStage.FULL_TERM -> profile.copy(preferDelivery = true, hospitalMaxKm = 10.0, avoidSteep = true)
            .stricterKmCap(20).stricterWalk(1)
        else -> profile
    }
    return profile
}

/** LOCATION 확인 직후(화면 없이 백그라운드) 정하는 "오늘 어떤 식으로 코스를 짤지" 큰 방향 */
private enum class CategoryPreset { DEFAULT, INDOOR, SEATED_REST, FULL_REST }

private const val WEATHER_PRESET_TIMEOUT_MS = 8000L

/** 비/눈/소나기 예보거나 미세먼지가 "나쁨" 이상이면 실내로 본다 */
private suspend fun resolvePreset(lat: Double, lon: Double, region: String, profile: ConditionProfile): Pair<CategoryPreset, String?> {
    if (profile.maxWalkLevel == 0) return CategoryPreset.FULL_REST to null
    if (profile.needSeat) return CategoryPreset.SEATED_REST to null
    val (weather, airLevel) = coroutineScope {
        val weatherDeferred = async { withTimeoutOrNull(WEATHER_PRESET_TIMEOUT_MS) { WeatherRepository.getWeatherSnapshot(lat, lon).getOrNull() } }
        val airDeferred = async { withTimeoutOrNull(WEATHER_PRESET_TIMEOUT_MS) { AirQualityRepository.getAirQualityLevel(region).getOrNull() } }
        weatherDeferred.await() to airDeferred.await()
    }
    val badSky = weather?.sky != null && weather.sky in setOf(SkyCondition.RAIN, SkyCondition.RAIN_SNOW, SkyCondition.SNOW, SkyCondition.SHOWER)
    val badWeather = weather?.needsUmbrella == true || badSky
    val badAir = airLevel == AirQualityLevel.BAD || airLevel == AirQualityLevel.VERY_BAD
    if (!badWeather && !badAir) return CategoryPreset.DEFAULT to null
    val weatherLabel = when {
        badSky -> when (weather?.sky) {
            SkyCondition.SNOW -> "눈"
            SkyCondition.RAIN_SNOW -> "비/눈"
            SkyCondition.SHOWER -> "소나기"
            else -> "비"
        }
        badWeather -> "궂은 날씨"
        else -> "미세먼지가 나쁨"
    }
    return CategoryPreset.INDOOR to weatherLabel
}

/** 2단계 "이번엔 좀 쉬고 싶으세요, 아니면 가볍게 뭔가 하고 싶으세요?" — 시기 상관없이 공통 */
private enum class ActivityIntent(val label: String) {
    REST("쉬고 싶어요"),
    LIGHT_WALK("가볍게 걷고 싶어요"),
    SIGHTSEE("구경하고 싶어요")
}

private enum class RegionScopeMode { NEARBY_LOCATION, NEARBY_CITY, WIDE_REGION }

private data class SelectedRegionScope(
    val mode: RegionScopeMode,
    val areaCode: String? = null,
    val sigunguCode: String? = null,
    /** 화면에 보여줄 이름 */
    val displayName: String? = null,
    val regionText: String? = null
)

/** [Step.LOCATION_SCOPE]에서 "내 위치 부근"을 골랐을 때 쓰는 고정 반경 */
private const val NEARBY_LOCATION_RADIUS_KM = 20.0

private fun locationScopeQuestionFor(stage: KongiStage): String = when (stage) {
    KongiStage.EARLY -> "오늘은 어디쯤에서 찾아볼까요?\n지금은 안정이 중요한 시기라\n무리하지 않는 선에서 골라주세요"
    KongiStage.MID -> "오늘은 어디쯤에서 찾아볼까요?\n지금은 컨디션 좋은 시기라\n조금 멀리도 괜찮은 분들 많아요"
    KongiStage.LATE -> "오늘은 어디쯤에서 찾아볼까요?\n갑자기 진통이 올 수 있는 시기라\n 가까운 곳부터 보여드릴게요"
    KongiStage.FULL_TERM -> "오늘은 어디쯤에서 찾아볼까요?\n막달이라 가까운 곳 위주로\n짧게 다녀오는 게 좋아요"
}

/** 시기별로 [Step.LOCATION_SCOPE]에서 실제로 고를 수 있는 선택지 */
private fun locationScopeOptionsFor(stage: KongiStage): List<RegionScopeMode> = when (stage) {
    KongiStage.EARLY, KongiStage.MID -> listOf(RegionScopeMode.NEARBY_LOCATION, RegionScopeMode.NEARBY_CITY, RegionScopeMode.WIDE_REGION)
    KongiStage.LATE -> listOf(RegionScopeMode.NEARBY_LOCATION, RegionScopeMode.NEARBY_CITY)
    KongiStage.FULL_TERM -> listOf(RegionScopeMode.NEARBY_LOCATION)
}

private fun RegionScopeMode.label(): String = when (this) {
    RegionScopeMode.NEARBY_LOCATION -> "내 위치 부근"
    RegionScopeMode.NEARBY_CITY -> "근교 도시 둘러보기"
    RegionScopeMode.WIDE_REGION -> "더 넓은 지역 찾아보기"
}

/** 5단계 "그럼 어디 쪽으로 가볼까요?" */
private enum class DestinationType(val label: String) {
    SEA("바다·해안"),
    MOUNTAIN("산·숲"),
    RIVER_LAKE("강·호수"),
    CITY("도심·랜드마크"),
    RURAL("마을·농촌"),
    HISTORY("역사·문화"),
    CULTURE("문화시설")
}

/** [Step.DESTINATION_TYPE] 기본(6버튼) 화면에 실제로 보여줄 선택지 */
private val SELECTABLE_DESTINATION_TYPES = listOf(
    DestinationType.SEA, DestinationType.MOUNTAIN, DestinationType.RIVER_LAKE,
    DestinationType.CITY, DestinationType.RURAL, DestinationType.HISTORY
)

private val SEA_LCLS3 = setOf("NA020500", "NA020600", "NA020700", "NA020800", "NA020900")
private const val WETLAND_LCLS3 = "NA030400"
private const val RURAL_VILLAGE_LCLS3 = "HS010600"

/** [SelectedRegionScope]를 실제 API 호출 파라미터로 바꾼다 */
private data class AreaQuery(val lat: Double?, val lon: Double?, val radiusMeters: Int?, val areaCode: String?, val sigunguCode: String?)

private fun SelectedRegionScope.toAreaQuery(originLat: Double?, originLon: Double?, nearbyRadiusMeters: Int): AreaQuery =
    when (mode) {
        RegionScopeMode.NEARBY_LOCATION -> AreaQuery(originLat, originLon, nearbyRadiusMeters, null, null)
        RegionScopeMode.NEARBY_CITY, RegionScopeMode.WIDE_REGION -> AreaQuery(null, null, null, areaCode, sigunguCode)
    }

/** [DestinationType]별로 관광지(12)를 신분류체계 코드로 정확히 걸러온다 */
private suspend fun fetchByDestinationType(
    type: DestinationType,
    scope: SelectedRegionScope,
    originLat: Double?,
    originLon: Double?,
    nearbyRadiusMeters: Int,
    // WideRegionPicker가 "이 유형이 있는 시/도"를 미리 걸러낼 때만 true로 켠다(전국 조회)
    allowNationwide: Boolean = false
): List<TourPlace> = coroutineScope {
    val q = scope.toAreaQuery(originLat, originLon, nearbyRadiusMeters)
    when (type) {
        DestinationType.SEA -> SEA_LCLS3.map { code ->
            async { TourRepository.getAttractionsByLclsSystem(q.lat, q.lon, q.radiusMeters, areaCode = q.areaCode, sigunguCode = q.sigunguCode, lclsSystm2 = "NA02", lclsSystm3 = code, allowNationwide = allowNationwide) }
        }.awaitAll().flatten()
        DestinationType.MOUNTAIN -> listOf("NA01", "NA04").map { code ->
            async { TourRepository.getAttractionsByLclsSystem(q.lat, q.lon, q.radiusMeters, areaCode = q.areaCode, sigunguCode = q.sigunguCode, lclsSystm2 = code, allowNationwide = allowNationwide) }
        }.awaitAll().flatten()
        DestinationType.RIVER_LAKE -> listOf(
            async { TourRepository.getAttractionsByLclsSystem(q.lat, q.lon, q.radiusMeters, areaCode = q.areaCode, sigunguCode = q.sigunguCode, lclsSystm2 = "NA02", excludeLclsSystm3 = SEA_LCLS3, allowNationwide = allowNationwide) },
            async { TourRepository.getAttractionsByLclsSystem(q.lat, q.lon, q.radiusMeters, areaCode = q.areaCode, sigunguCode = q.sigunguCode, lclsSystm2 = "NA03", lclsSystm3 = WETLAND_LCLS3, allowNationwide = allowNationwide) }
        ).awaitAll().flatten()
        DestinationType.CITY -> listOf("VE01", "VE04").map { code ->
            async { TourRepository.getAttractionsByLclsSystem(q.lat, q.lon, q.radiusMeters, areaCode = q.areaCode, sigunguCode = q.sigunguCode, lclsSystm2 = code, allowNationwide = allowNationwide) }
        }.awaitAll().flatten()
        DestinationType.RURAL -> listOf(
            async { TourRepository.getAttractionsByLclsSystem(q.lat, q.lon, q.radiusMeters, areaCode = q.areaCode, sigunguCode = q.sigunguCode, lclsSystm2 = "EX03", allowNationwide = allowNationwide) },
            async { TourRepository.getAttractionsByLclsSystem(q.lat, q.lon, q.radiusMeters, areaCode = q.areaCode, sigunguCode = q.sigunguCode, lclsSystm2 = "HS01", lclsSystm3 = RURAL_VILLAGE_LCLS3, allowNationwide = allowNationwide) }
        ).awaitAll().flatten()
        DestinationType.HISTORY ->
            TourRepository.getAttractionsByLclsSystem(q.lat, q.lon, q.radiusMeters, areaCode = q.areaCode, sigunguCode = q.sigunguCode, lclsSystm1 = "HS", excludeLclsSystm3 = setOf(RURAL_VILLAGE_LCLS3), allowNationwide = allowNationwide)
        DestinationType.CULTURE -> emptyList()
    }
}.distinctBy { it.id }

/** destType==CULTURE 전용 — 문화시설만 조회한다 */
private suspend fun fetchCultureCandidates(scope: SelectedRegionScope, originLat: Double?, originLon: Double?, nearbyRadiusMeters: Int): List<TourPlace> {
    if (scope.mode == RegionScopeMode.NEARBY_LOCATION && originLat != null && originLon != null) {
        return TourRepository.getPlacesNear(originLat, originLon, TourCategory.CULTURE, nearbyRadiusMeters).getOrDefault(emptyList())
    }
    val areaCode = scope.areaCode ?: return emptyList()
    return TourRepository.getPlacesByAreaCode(areaCode, scope.sigunguCode, TourCategory.CULTURE).getOrDefault(emptyList())
}

private data class TypedCandidate(val place: TourPlace, val type: DestinationType)

private suspend fun fetchAllDestinationCandidates(scope: SelectedRegionScope, originLat: Double?, originLon: Double?, nearbyRadiusMeters: Int): List<TypedCandidate> =
    coroutineScope {
        SELECTABLE_DESTINATION_TYPES.map { type ->
            async { fetchByDestinationType(type, scope, originLat, originLon, nearbyRadiusMeters).map { TypedCandidate(it, type) } }
        }.awaitAll().flatten()
    }

/** [RegionScopeMode.NEARBY_CITY] 후보를 모을 때 내 위치 기준으로 얼마나 넓게 훑어볼지 */
private const val NEARBY_CITY_SCAN_RADIUS_KM = 70.0

private fun regionLabelFromAddress(address: String): String? {
    val tokens = address.trim().split(" ").filter { it.isNotBlank() }
    if (tokens.size < 2) return null
    return "${tokens[0]} ${tokens[1]}"
}

/** [regionLabelFromAddress]와 같은 방식이되 시/군/구 토큰 하나만 뽑는다 */
private fun cityNameFromAddress(address: String): String? =
    address.trim().split(" ").filter { it.isNotBlank() }.getOrNull(1)

private val ADDRESS_PROVINCE_ALIASES = mapOf(
    "전남광주통합특별시" to listOf("전라남도", "광주광역시")
)

private fun provinceNamesInAddress(address: String): List<String> {
    val token = address.trim().split(" ").firstOrNull { it.isNotBlank() } ?: return emptyList()
    return ADDRESS_PROVINCE_ALIASES[token] ?: listOf(token)
}

/** [destinationType]에 해당하는 후보만 조회한다 */
private suspend fun fetchForPicker(
    destinationType: DestinationType?,
    scope: SelectedRegionScope,
    originLat: Double?,
    originLon: Double?,
    nearbyRadiusMeters: Int
): List<TourPlace> = when (destinationType) {
    null -> fetchAllDestinationCandidates(scope, originLat, originLon, nearbyRadiusMeters).map { it.place }
    DestinationType.CULTURE -> fetchCultureCandidates(scope, originLat, originLon, nearbyRadiusMeters)
    else -> fetchByDestinationType(destinationType, scope, originLat, originLon, nearbyRadiusMeters)
}

private suspend fun fetchAvailableProvinces(destinationType: DestinationType?): Set<String>? {
    if (destinationType == null || destinationType == DestinationType.CULTURE) return null
    val nationwideScope = SelectedRegionScope(RegionScopeMode.WIDE_REGION)
    val places = fetchByDestinationType(destinationType, nationwideScope, null, null, 0, allowNationwide = true)
    return places.flatMap { provinceNamesInAddress(it.address) }.toSet()
}

private data class NearbyCityOption(val areaCode: String, val sigunguCode: String?, val displayName: String, val count: Int)

/** [Step.REGION_PICKER] */
@Composable
private fun RegionPickerStep(
    mode: RegionScopeMode,
    destinationType: DestinationType?,
    myLat: Double?,
    myLon: Double?,
    myRegionText: String,
    onSwitchToWide: () -> Unit,
    onConfirm: (SelectedRegionScope) -> Unit
) {
    when (mode) {
        RegionScopeMode.NEARBY_CITY -> NearbyCityPicker(
            destinationType = destinationType, myLat = myLat, myLon = myLon, myRegionText = myRegionText,
            onSwitchToWide = onSwitchToWide, onConfirm = onConfirm
        )
        RegionScopeMode.WIDE_REGION -> WideRegionPicker(destinationType = destinationType, onConfirm = onConfirm)
        RegionScopeMode.NEARBY_LOCATION -> Unit // LOCATION_SCOPE에서 바로 처리되므로 여기로 올 일 없음
    }
}

@Composable
private fun NearbyCityPicker(
    destinationType: DestinationType?,
    myLat: Double?,
    myLon: Double?,
    myRegionText: String,
    onSwitchToWide: () -> Unit,
    onConfirm: (SelectedRegionScope) -> Unit
) {
    var loading by remember { mutableStateOf(true) }
    var options by remember { mutableStateOf<List<NearbyCityOption>>(emptyList()) }
    LaunchedEffect(myLat, myLon, destinationType) {
        loading = true
        if (myLat == null || myLon == null) {
            options = emptyList()
            loading = false
            return@LaunchedEffect
        }
        val candidates = fetchForPicker(
            destinationType, SelectedRegionScope(RegionScopeMode.NEARBY_LOCATION), myLat, myLon, (NEARBY_CITY_SCAN_RADIUS_KM * 1000).toInt()
        )
        val myLabel = regionLabelFromAddress(myRegionText) ?: myRegionText.trim()
        val keys = candidates.mapNotNull { place ->
            val areaCode = place.areaCode ?: return@mapNotNull null
            val label = regionLabelFromAddress(place.address) ?: return@mapNotNull null
            if (label == myLabel) null else Triple(areaCode, place.sigunguCode, label)
        }
        options = keys.groupingBy { it }.eachCount()
            .map { (key, count) -> NearbyCityOption(key.first, key.second, key.third, count) }
            .sortedByDescending { it.count }
            .take(8)
        loading = false
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Image(painter = painterResource(id = KongiImages.nearbyCityPicker), contentDescription = null, modifier = Modifier.size(72.dp))
        Spacer(modifier = Modifier.height(16.dp))
        SpeechBubble(
            if (destinationType != null) "\"${destinationType.label}\" 보러 어느 근교 도시로 가볼까요?" else "어느 근교 도시로 가볼까요?"
        )
        Spacer(modifier = Modifier.height(24.dp))
        when {
            loading -> {
                CircularProgressIndicator(color = AccentGreen)
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = "근처에 가볼 만한 도시를 찾고 있어요…", fontSize = 13.sp, color = TextGray)
            }
            options.size < 3 -> {
                Text(text = "근교에는 콩알이가 찾은 곳이 많지 않아요.", fontSize = 13.sp, color = TextGray)
                Spacer(modifier = Modifier.height(16.dp))
                OptionRow(label = "더 넓은 지역에서 찾아보기", onClick = onSwitchToWide, emphasized = true)
            }
            else -> {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    options.forEach { option ->
                        OptionRow(
                            label = option.displayName,
                            onClick = {
                                onConfirm(
                                    SelectedRegionScope(
                                        mode = RegionScopeMode.NEARBY_CITY,
                                        areaCode = option.areaCode,
                                        sigunguCode = option.sigunguCode,
                                        displayName = option.displayName,
                                        regionText = option.displayName
                                    )
                                )
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "더 넓은 지역에서 찾아볼까요?",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AccentGreen,
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onSwitchToWide
                    )
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun WideRegionPicker(destinationType: DestinationType?, onConfirm: (SelectedRegionScope) -> Unit) {
    var selectedProvince by remember { mutableStateOf<String?>(null) }
    // 시/도 그리드 자체에서 "그 유형이 아예 없는 시/도"(대전·서울에 바다 등)를 먼저 걸러낸다
    var availableProvinces by remember { mutableStateOf<Set<String>?>(null) }
    var checkingProvinces by remember { mutableStateOf(destinationType != null) }
    LaunchedEffect(destinationType) {
        if (destinationType == null) {
            availableProvinces = null
            checkingProvinces = false
            return@LaunchedEffect
        }
        checkingProvinces = true
        availableProvinces = fetchAvailableProvinces(destinationType)
        checkingProvinces = false
    }
    var availableCities by remember { mutableStateOf<Set<String>?>(null) }
    var checkingProvince by remember { mutableStateOf(false) }
    var resolving by remember { mutableStateOf(false) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    LaunchedEffect(selectedProvince, destinationType) {
        val province = selectedProvince
        if (province == null || destinationType == null) {
            availableCities = null
            checkingProvince = false
            return@LaunchedEffect
        }
        checkingProvince = true
        val areaCode = TourAreaCodeRepository.resolve(province)?.first
        if (areaCode == null) {
            checkingProvince = false
            availableCities = emptySet()
            return@LaunchedEffect
        }
        val provinceScope = SelectedRegionScope(RegionScopeMode.WIDE_REGION, areaCode = areaCode, sigunguCode = null)
        val places = fetchForPicker(destinationType, provinceScope, null, null, 0)
        availableCities = places.mapNotNull { cityNameFromAddress(it.address) }.toSet()
        checkingProvince = false
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Image(painter = painterResource(id = KongiImages.wideRegionPicker), contentDescription = null, modifier = Modifier.size(140.dp))
        Spacer(modifier = Modifier.height(16.dp))
        val province = selectedProvince
        val available = availableCities
        val filtering = destinationType != null
        when {
            province == null && checkingProvinces -> {
                CircularProgressIndicator(color = AccentGreen)
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = "\"${destinationType?.label}\"이(가) 있는 지역을 찾고 있어요…", fontSize = 13.sp, color = TextGray)
            }
            province == null -> {
                SpeechBubble(
                    if (destinationType != null) "\"${destinationType.label}\" 보러 어느 지역으로 가볼까요?" else "어느 지역으로 가볼까요?"
                )
                Spacer(modifier = Modifier.height(24.dp))
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    REGION_GROUPS.forEach { group ->
                        // availableProvinces가 null이면 "필터링 안 함" — 이때는 전체를 보여준다
                        if (availableProvinces == null || availableProvinces?.contains(group.province) == true) {
                            OptionRow(label = group.province, onClick = { selectedProvince = group.province })
                        }
                    }
                }
            }
            filtering && checkingProvince -> {
                CircularProgressIndicator(color = AccentGreen)
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = "${province}에 \"${destinationType?.label}\"이(가) 있는지 확인하고 있어요…", fontSize = 13.sp, color = TextGray)
            }
            resolving -> {
                CircularProgressIndicator(color = AccentGreen)
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = "지역 정보를 확인하고 있어요…", fontSize = 13.sp, color = TextGray)
            }
            filtering && available != null && available.isEmpty() -> {
                SpeechBubble("${province}엔 \"${destinationType?.label}\"이(가) 없어요 🥲")
                Spacer(modifier = Modifier.height(20.dp))
                OptionRow(label = "다른 시/도 고르기", onClick = { selectedProvince = null }, emphasized = true)
            }
            else -> {
                SpeechBubble("${province} 어디로 가볼까요?")
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "다른 시/도 고르기",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AccentGreen,
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = { selectedProvince = null }
                    )
                )
                Spacer(modifier = Modifier.height(16.dp))
                val group = REGION_GROUPS.first { it.province == province }
                val filteredCities = if (filtering) group.cities.filter { available?.contains(it) == true }.sorted() else group.cities.sorted()
                val cityOptions = listOf("전체") + filteredCities
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    cityOptions.forEach { city ->
                        OptionRow(
                            label = city,
                            onClick = {
                                resolving = true
                                scope.launch {
                                    val resolved = TourAreaCodeRepository.resolve("$province $city")
                                    resolving = false
                                    if (resolved != null) {
                                        val displayName = if (city == "전체") province else "$province $city"
                                        onConfirm(
                                            SelectedRegionScope(
                                                mode = RegionScopeMode.WIDE_REGION,
                                                areaCode = resolved.first,
                                                sigunguCode = resolved.second,
                                                displayName = displayName,
                                                regionText = displayName
                                            )
                                        )
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun KongiChatScreen(
    region: String,
    currentWeek: Int?,
    pregnancyDay: Int?,
    babyName: String?,
    guardianRole: String? = null,
    onBack: () -> Unit,
    onPlaceClick: (TourPlace) -> Unit,
    onBrowseMore: (String) -> Unit = {},
    // 결과 화면 상단 "지도로 보기"
    onViewDraftOnMap: (savedCourseId: String?) -> Unit = {}
) {
    val context = LocalContext.current
    val stage = remember(currentWeek) { kongiStageFor(currentWeek) }
    val role = remember(guardianRole) { roleFor(guardianRole) }
    val week = currentWeek?.coerceIn(1, 40)
    val day = pregnancyDay?.coerceIn(0, 6) ?: 0
    val displayName = babyName?.takeIf { it.isNotBlank() } ?: "아기"
    val stageData = remember(week) { week?.let { PregnancyStageRepository.stageForWeek(context, it) } }
    val phaseLabel = (stageData?.travelGuideTab?.phaseLabel ?: stage.label()).removeSuffix("시기").trimEnd()

    // 인사말도 역할별로 주어/화법이 달라진다
    val greeting = remember(week, day, phaseLabel, role, stage, displayName) {
        buildString {
            when (role) {
                KongiRole.MOM -> {
                    append("안녕하세요 $displayName 엄마!\n")
                    if (week != null) append(" 지금 ${week}주 ${day}일차,\n")
                    append(" \"$phaseLabel\" 시기시네요.\n")
                }
                KongiRole.DAD -> {
                    append("안녕하세요 $displayName 아빠!\n")
                    if (week != null) append(" ${displayName}는 지금 ${week}주예요.")
                    append(" 오늘은 아빠랑 같이 코스를 짜볼게요!\n")
                }
            }
            if (stage == KongiStage.FULL_TERM) append(" 막달이라 가까운 곳 위주로,\n분만 가능한 병원 근처로 찾아볼게요.")
        }
    }

    // rememberSaveable을 써야 한다
    val stepStackSaver = androidx.compose.runtime.saveable.Saver<List<Step>, ArrayList<String>>(
        save = { ArrayList(it.map { step -> step.name }) },
        restore = { saved -> saved.map { Step.valueOf(it) } }
    )
    var backStack by rememberSaveable(stateSaver = stepStackSaver) { mutableStateOf(listOf(Step.GREETING)) }
    fun push(step: Step) { backStack = backStack + step }
    fun popOnly() { if (backStack.size > 1) backStack = backStack.dropLast(1) else onBack() }

    val symptomSetSaver = androidx.compose.runtime.saveable.Saver<Set<Symptom>, ArrayList<String>>(
        save = { ArrayList(it.map { symptom -> symptom.name }) },
        restore = { saved -> saved.map { Symptom.valueOf(it) }.toSet() }
    )
    var symptoms by rememberSaveable(stateSaver = symptomSetSaver) { mutableStateOf(emptySet<Symptom>()) }

    // "증상:케어선택" 문자열 쌍으로 직렬화한다
    val careChoiceMapSaver = androidx.compose.runtime.saveable.Saver<Map<Symptom, CareChoice>, ArrayList<String>>(
        save = { ArrayList(it.map { (symptom, choice) -> "${symptom.name}:${choice.name}" }) },
        restore = { saved ->
            saved.associate {
                val (symptomName, choiceName) = it.split(":")
                Symptom.valueOf(symptomName) to CareChoice.valueOf(choiceName)
            }
        }
    )
    var careChoices by rememberSaveable(stateSaver = careChoiceMapSaver) { mutableStateOf(emptyMap<Symptom, CareChoice>()) }
    // CARE_SUB는 선택된 증상 중 후속 질문이 있는 것 최대 2개를 순서대로 물어본다
    var careQueueIndex by rememberSaveable { mutableStateOf(0) }
    val careQueue = remember(symptoms) { symptoms.filter { careOptionsFor(it).isNotEmpty() }.toList().take(2) }
    val conditionProfile = remember(symptoms, careChoices, stage) { buildConditionProfile(symptoms, careChoices, stage) }
    var activityIntent by rememberSaveable { mutableStateOf<ActivityIntent?>(null) }
    val regionScopeSaver = androidx.compose.runtime.saveable.Saver<SelectedRegionScope?, String>(
        save = { scope ->
            if (scope == null) "" else listOf(scope.mode.name, scope.areaCode.orEmpty(), scope.sigunguCode.orEmpty(), scope.displayName.orEmpty(), scope.regionText.orEmpty())
                .joinToString("|")
        },
        restore = { saved ->
            if (saved.isBlank()) null else {
                val parts = saved.split("|")
                SelectedRegionScope(
                    mode = RegionScopeMode.valueOf(parts[0]),
                    areaCode = parts.getOrNull(1)?.takeIf { it.isNotBlank() },
                    sigunguCode = parts.getOrNull(2)?.takeIf { it.isNotBlank() },
                    displayName = parts.getOrNull(3)?.takeIf { it.isNotBlank() },
                    regionText = parts.getOrNull(4)?.takeIf { it.isNotBlank() }
                )
            }
        }
    )
    var selectedRegionScope by rememberSaveable(stateSaver = regionScopeSaver) { mutableStateOf<SelectedRegionScope?>(null) }
    // "근교 도시"/"더 넓은 지역" 중 REGION_PICKER로 넘어가면서 어느 모드로 보여줄지
    var regionPickerMode by rememberSaveable { mutableStateOf(RegionScopeMode.NEARBY_CITY) }
    var showFarConfirmDialog by remember { mutableStateOf(false) }
    var destinationType by rememberSaveable { mutableStateOf<DestinationType?>(null) }
    // 결과 화면에서 "이 여행 저장하기"를 아직 안 눌렀는데 뒤로가기를 누르면 확인 팝업을 띄운다
    var courseSaved by rememberSaveable { mutableStateOf(false) }
    var showLeaveConfirm by remember { mutableStateOf(false) }
    // 위치 확인 다음으로 갈 곳
    fun goToDestinationOrLocationScope() {
        if (activityIntent == ActivityIntent.REST) push(Step.LOCATION_SCOPE) else push(Step.DESTINATION_TYPE)
    }
    // "근처에 없어요" 재시도 중 "다른 지역에서 찾기"
    fun backToLocationScope() {
        val idx = backStack.indexOf(Step.LOCATION_SCOPE)
        backStack = if (idx >= 0) backStack.subList(0, idx + 1) else listOf(Step.GREETING, Step.LOCATION_SCOPE)
    }
    // "근처에 없어요" 재시도 중 "그래도 야외로 나가기"
    fun backToDestinationType() {
        val idx = backStack.indexOf(Step.DESTINATION_TYPE)
        backStack = if (idx >= 0) backStack.subList(0, idx + 1) else listOf(Step.GREETING, Step.DESTINATION_TYPE)
    }
    fun requestExit() {
        if (backStack.last() == Step.RESULT && courseSaved) onBack() else showLeaveConfirm = true
    }

    androidx.activity.compose.BackHandler(enabled = true) { requestExit() }

    fun isLocationPermissionGranted() = androidx.core.content.ContextCompat.checkSelfPermission(
        context, Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    var hasLocationPermission by remember { mutableStateOf(isLocationPermissionGranted()) }
    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                val granted = isLocationPermissionGranted()
                if (granted != hasLocationPermission) hasLocationPermission = granted
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    var myLocation by remember { mutableStateOf<Location?>(null) }
    var detectedRegionLabel by rememberSaveable { mutableStateOf<String?>(null) }
    var resolvedRegion by rememberSaveable { mutableStateOf<String?>(null) }
    var resolvedLat by rememberSaveable { mutableStateOf<Double?>(null) }
    var resolvedLon by rememberSaveable { mutableStateOf<Double?>(null) }

    // 위치가 확정되면 곧바로(화면 없이 백그라운드로) 오늘 날씨/미세먼지 + 컨디션을 보고 "프리셋"을 판정해둔다
    var resolvedPreset by rememberSaveable { mutableStateOf<CategoryPreset?>(null) }
    var presetWeatherLabel by rememberSaveable { mutableStateOf<String?>(null) }
    var forceShowAllTypes by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(resolvedLat, resolvedLon) {
        val lat = resolvedLat
        val lon = resolvedLon
        if (lat == null || lon == null) return@LaunchedEffect
        resolvedPreset = null
        forceShowAllTypes = false
        val (preset, weatherLabel) = resolvePreset(lat, lon, resolvedRegion ?: region, conditionProfile)
        resolvedPreset = preset
        presetWeatherLabel = weatherLabel
    }

    // 뒤에서 몇 단계 걸릴 위치 단계에서 기다리지 않도록, 화면 들어오자마자 미리 위치를 구해둔다
    LaunchedEffect(hasLocationPermission) {
        if (!hasLocationPermission) return@LaunchedEffect
        val loc = fetchCurrentLocation(context)
        myLocation = loc
        detectedRegionLabel = loc?.let { geocodeLocationName(context, it) }
    }
    // 한 번 거부되고 나면 시스템은 launch()를 불러도 팝업 자체를 안 띄워준다
    var permissionDeniedOnce by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasLocationPermission = granted
        if (!granted) permissionDeniedOnce = true
    }
    val activity = context as? android.app.Activity
    val requestLocationPermission: () -> Unit = {
        val canShowSystemDialog = activity == null ||
            androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.ACCESS_FINE_LOCATION)
        if (permissionDeniedOnce && !canShowSystemDialog) {
            try {
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                )
            } catch (e: Exception) {
                // 설정 화면조차 없는 극히 드문 경우 — 조용히 무시
            }
        } else {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    val density = LocalDensity.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        ChatStepHeader(
            progress = mainStepProgress(backStack.last()),
            onBack = { requestExit() },
            onProgressTap = { popOnly() }
        )

        AnimatedContent(
            targetState = backStack.last(),
            transitionSpec = {
                (slideInHorizontally { it } + fadeIn()) togetherWith (slideOutHorizontally { -it } + fadeOut())
            },
            label = "kongi_chat_step",
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(Unit) {
                    val thresholdPx = with(density) { 100.dp.toPx() }
                    var dragAccumulated = 0f
                    var triggered = false
                    detectHorizontalDragGestures(
                        onDragStart = { dragAccumulated = 0f; triggered = false },
                        onDragEnd = { dragAccumulated = 0f; triggered = false },
                        onDragCancel = { dragAccumulated = 0f; triggered = false },
                        onHorizontalDrag = { change, dragAmount ->
                            dragAccumulated += dragAmount
                            if (!triggered && dragAccumulated > thresholdPx) {
                                triggered = true
                                change.consume()
                                popOnly()
                            }
                        }
                    )
                }
        ) { step ->
            when (step) {
                Step.GREETING -> AckStep(
                    message = greeting,
                    image = KongiImages.greeting,
                    buttonLabel = "시작할게요",
                    onNext = { push(Step.SAFETY_CHECK) }
                )
                Step.SAFETY_CHECK -> SafetyCheckStep(
                    question = safetyCheckQuestionFor(role),
                    signs = dangerSignOptionsFor(week, stage).filter { it != DangerSign.NONE },
                    image = KongiImages.safetyCheck,
                    onHasSign = { push(Step.SAFETY_STOP) },
                    onNone = { push(Step.SYMPTOMS) }
                )
                Step.SAFETY_STOP -> SafetyStopStep(
                    role = role,
                    myLat = myLocation?.latitude,
                    myLon = myLocation?.longitude,
                    onRestart = { backStack = listOf(Step.GREETING) }
                )
                Step.SYMPTOMS -> MultiSelectQuestionStep(
                    question = symptomsQuestionFor(role),
                    options = symptomOptionsFor(stage, week).map { it.label to it },
                    selected = symptoms,
                    image = KongiImages.symptoms,
                    onToggle = { picked ->
                        val withoutFine = symptoms - Symptom.FINE
                        symptoms = if (picked in withoutFine) withoutFine - picked else withoutFine + picked
                    },
                    onConfirm = {
                        careQueueIndex = 0
                        push(Step.CARE_SUB)
                    },
                    onNone = {
                        symptoms = setOf(Symptom.FINE)
                        careQueueIndex = 0
                        push(Step.CARE_SUB)
                    }
                )
                Step.CARE_SUB -> {
                    val currentCareSymptom = careQueue.getOrNull(careQueueIndex)
                    if (currentCareSymptom == null) {
                        val primarySymptom = symptoms.firstOrNull { it != Symptom.FINE } ?: Symptom.FINE
                        AckStep(
                            message = symptomFollowUp(primarySymptom),
                            image = KongiImages.careSub,
                            onNext = { push(Step.ACTIVITY_INTENT) }
                        )
                    } else {
                        QuestionStep(
                            question = symptomFollowUp(currentCareSymptom),
                            options = careOptionsFor(currentCareSymptom),
                            image = KongiImages.careSub,
                            onSelect = { choice ->
                                careChoices = careChoices + (currentCareSymptom to choice)
                                if (careQueueIndex + 1 < careQueue.size) {
                                    careQueueIndex += 1
                                } else {
                                    push(Step.ACTIVITY_INTENT)
                                }
                            }
                        )
                    }
                }
                Step.ACTIVITY_INTENT -> QuestionStep(
                    question = "이번엔 좀 쉬고 싶으세요,\n아니면 가볍게 뭔가 하고 싶으세요?",
                    options = ActivityIntent.entries.map { intent ->
                        val label = if (intent == ActivityIntent.LIGHT_WALK && conditionProfile.maxWalkLevel == 0) {
                            "${intent.label} (오늘은 짧게만 걸어요)"
                        } else {
                            intent.label
                        }
                        label to intent
                    },
                    image = KongiImages.activityIntent,
                    onSelect = { activityIntent = it; push(Step.LOCATION) }
                )
                Step.LOCATION -> LocationStep(
                    hasPermission = hasLocationPermission,
                    detectedRegionLabel = detectedRegionLabel,
                    permissionDeniedOnce = permissionDeniedOnce,
                    onRequestPermission = requestLocationPermission,
                    onConfirm = {
                        resolvedRegion = detectedRegionLabel
                        resolvedLat = myLocation?.latitude
                        resolvedLon = myLocation?.longitude
                        goToDestinationOrLocationScope()
                    },
                    onManualRegionPicked = { label, loc ->
                        resolvedRegion = label
                        resolvedLat = loc?.latitude
                        resolvedLon = loc?.longitude
                        goToDestinationOrLocationScope()
                    }
                )
                Step.DESTINATION_TYPE -> DestinationTypeStep(
                    preset = resolvedPreset,
                    forceShowAllTypes = forceShowAllTypes,
                    regionLabel = (resolvedRegion ?: region).substringAfterLast(' '),
                    weatherLabel = presetWeatherLabel,
                    onSelectType = { destinationType = it; push(Step.LOCATION_SCOPE) },
                    onGoCulture = { destinationType = DestinationType.CULTURE; push(Step.LOCATION_SCOPE) },
                    onGoOutdoorAnyway = { forceShowAllTypes = true }
                )
                Step.LOCATION_SCOPE -> QuestionStep(
                    question = locationScopeQuestionFor(stage),
                    options = locationScopeOptionsFor(stage).map { it.label() to it },
                    image = KongiImages.locationScope,
                    onSelect = { mode ->
                        when (mode) {
                            RegionScopeMode.NEARBY_LOCATION -> {
                                selectedRegionScope = SelectedRegionScope(RegionScopeMode.NEARBY_LOCATION)
                                push(Step.RESULT)
                            }
                            RegionScopeMode.NEARBY_CITY -> {
                                regionPickerMode = RegionScopeMode.NEARBY_CITY
                                // 후기(LATE)는 "근교 도시"까지는 허용하되
                                if (stage == KongiStage.LATE) showFarConfirmDialog = true else push(Step.REGION_PICKER)
                            }
                            RegionScopeMode.WIDE_REGION -> {
                                regionPickerMode = RegionScopeMode.WIDE_REGION
                                push(Step.REGION_PICKER)
                            }
                        }
                    }
                )
                Step.REGION_PICKER -> RegionPickerStep(
                    mode = regionPickerMode,
                    destinationType = destinationType,
                    myLat = resolvedLat,
                    myLon = resolvedLon,
                    myRegionText = resolvedRegion ?: region,
                    onSwitchToWide = { regionPickerMode = RegionScopeMode.WIDE_REGION },
                    onConfirm = { scope ->
                        selectedRegionScope = scope
                        push(Step.RESULT)
                    }
                )
                Step.RESULT -> ResultStep(
                    region = resolvedRegion ?: region,
                    destLat = resolvedLat,
                    destLon = resolvedLon,
                    stage = stage,
                    stageData = stageData,
                    role = role,
                    symptoms = symptoms,
                    careChoices = careChoices,
                    conditionProfile = conditionProfile,
                    activityIntent = activityIntent ?: ActivityIntent.SIGHTSEE,
                    regionScope = selectedRegionScope ?: SelectedRegionScope(RegionScopeMode.NEARBY_LOCATION),
                    destinationType = destinationType ?: DestinationType.CITY,
                    indoorMode = resolvedPreset == CategoryPreset.INDOOR,
                    courseSaved = courseSaved,
                    onSaved = { courseSaved = true },
                    onPlaceClick = onPlaceClick,
                    onSeeMoreClick = { onBrowseMore(resolvedRegion ?: region) },
                    onViewOnMap = { savedCourseId -> onViewDraftOnMap(savedCourseId) },
                    onPickDifferentArea = { backToLocationScope() },
                    onSwitchDestinationType = { newType -> destinationType = newType },
                    onGoOutdoorInstead = { forceShowAllTypes = true; backToDestinationType() }
                )
            }
        }
    }

    if (showLeaveConfirm) {
        if (backStack.last() == Step.RESULT) {
            LeaveWithoutSavingDialog(
                onDismiss = { showLeaveConfirm = false },
                // "나갈래요"는 질문 한 단계 뒤로가 아니라 채팅 자체를 완전히 나가는 것 — 홈으로 바로 나간다
                onConfirmLeave = { showLeaveConfirm = false; onBack() }
            )

        } else {
            EndChatConfirmDialog(
                onDismiss = { showLeaveConfirm = false },
                onConfirmLeave = { showLeaveConfirm = false; onBack() }
            )
        }
    }

    if (showFarConfirmDialog) {
        FarRegionConfirmDialog(
            onDismiss = { showFarConfirmDialog = false },
            onConfirmGoFar = {
                showFarConfirmDialog = false
                push(Step.REGION_PICKER)
            }
        )
    }
}

@Composable
private fun FarRegionConfirmDialog(onDismiss: () -> Unit, onConfirmGoFar: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.4f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(32.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
                .padding(24.dp)
        ) {
            Text(text = "먼 거리는 조심하는 게 좋아요", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "먼 거리는 담당 병원과도 멀어져요. 2시간마다 쉬어가는 코스로 짤까요?", fontSize = 13.sp, color = TextGray, lineHeight = 18.sp)
            Spacer(modifier = Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .border(width = 1.dp, color = NeutralBorder, shape = RoundedCornerShape(14.dp))
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "아니요, 가까운 곳으로", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(AccentGreen)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onConfirmGoFar)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "네, 쉬어가며 갈게요", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun LeaveWithoutSavingDialog(onDismiss: () -> Unit, onConfirmLeave: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.4f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(32.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
                .padding(24.dp)
        ) {
            Text(text = "저장 안 하면 정보가 사라져요!", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "지금 나가면 이 여행 정보가 없어져요.\n그래도 나가시겠어요?", fontSize = 13.sp, color = TextGray, lineHeight = 18.sp)
            Spacer(modifier = Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .border(width = 1.dp, color = NeutralBorder, shape = RoundedCornerShape(14.dp))
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onConfirmLeave)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "나갈래요", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(AccentGreen)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "계속 볼래요", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun EndChatConfirmDialog(onDismiss: () -> Unit, onConfirmLeave: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.4f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(32.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
                .padding(24.dp)
        ) {
            Text(text = "콩알이와의 대화를 끝낼까요?", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "지금까지 답한 내용은 저장되지 않고 사라져요. 이전 질문으로 돌아가려면 스와이프 또는 상단바를 눌러주세요", fontSize = 13.sp, color = TextGray, lineHeight = 18.sp)
            Spacer(modifier = Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .border(width = 1.dp, color = NeutralBorder, shape = RoundedCornerShape(14.dp))
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onConfirmLeave)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "나갈래요", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(AccentGreen)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "계속할게요", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                }
            }
        }
    }
}

private enum class Step {
    GREETING, SAFETY_CHECK, SAFETY_STOP, SYMPTOMS, CARE_SUB, ACTIVITY_INTENT,
    LOCATION, DESTINATION_TYPE, LOCATION_SCOPE, REGION_PICKER, RESULT
}

/** 화면별 콩알이 이미지 — 다른 사진 쓰고 싶으면 여기 drawable 이름만 바꾸면 된다 */
private object KongiImages {
    val greeting = R.drawable.img_1          // Step.GREETING (인사말)
    val safetyCheck = R.drawable.img_2        // Step.SAFETY_CHECK
    val safetyStop = R.drawable.img_no         // Step.SAFETY_STOP
    val symptoms = R.drawable.img_3           // Step.SYMPTOMS
    val careSub = R.drawable.img_4            // Step.CARE_SUB (질문+공감 둘 다)
    val activityIntent = R.drawable.img_5     // Step.ACTIVITY_INTENT
    val locationPermission = R.drawable.img_1
    val locationConfirm = R.drawable.img_map
    val destinationTypeMain = R.drawable.img_5
    val destinationTypeAlt = R.drawable.img_rest
    val locationScope = R.drawable.img_map      // Step.LOCATION_SCOPE
    val nearbyCityPicker = R.drawable.img_map   // 근교 도시 고르기
    val wideRegionPicker = R.drawable.img_map   // 시/도·시군구 고르기
    val resultLoading = R.drawable.img_loding      // 결과 화면 로딩중
    val noResult = R.drawable.img_no
}

/** 1~5단계(위치 단계 제외) 공용 */
@Composable
private fun <T> QuestionStep(question: String, options: List<Pair<String, T>>, image: Int, onSelect: (T) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Image(painter = painterResource(id = image), contentDescription = null, modifier = Modifier.size(140.dp))
        Spacer(modifier = Modifier.height(16.dp))
        SpeechBubble(question)
        Spacer(modifier = Modifier.height(24.dp))
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            options.forEach { (label, value) ->
                OptionCard(
                    label = label,
                    selected = false,
                    onClick = { onSelect(value) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun AckStep(message: String, image: Int, buttonLabel: String = "다음", onNext: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(painter = painterResource(id = image), contentDescription = null, modifier = Modifier.size(160.dp))
            Spacer(modifier = Modifier.height(16.dp))
            SpeechBubble(message)
        }
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp)) {
            OptionRow(label = buttonLabel, onClick = onNext, emphasized = true)
        }
    }
}

@Composable
private fun SafetyCheckStep(
    question: String,
    signs: List<DangerSign>,
    image: Int,
    onHasSign: () -> Unit,
    onNone: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Image(painter = painterResource(id = image), contentDescription = null, modifier = Modifier.size(100.dp))
            Spacer(modifier = Modifier.height(12.dp))
            SpeechBubble(question)
            Spacer(modifier = Modifier.height(20.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .border(width = 1.dp, color = NeutralBorder, shape = RoundedCornerShape(16.dp))
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                signs.forEach { sign ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(ErrorRed)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = sign.label, style = AppTextStyles.body, color = TextDark)
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
        // 하단 고정 버튼. 대부분 누를 "괜찮아요"를 엄지 닿는 맨 아래·강조색으로 둔다
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OptionRow(label = "하나라도 있어요", onClick = onHasSign)
            OptionRow(label = "없어요, 괜찮아요", onClick = onNone, emphasized = true)
        }
    }
}

/** [Step.SYMPTOMS] 전용 */
@Composable
private fun <T> MultiSelectQuestionStep(
    question: String,
    options: List<Pair<String, T>>,
    selected: Set<T>,
    image: Int,
    onToggle: (T) -> Unit,
    onConfirm: () -> Unit,
    onNone: () -> Unit
) {
    // 목록의 마지막 항목은 늘 "괜찮아요"류 전체 선택지다
    val noneValue = options.lastOrNull()?.second
    val listOptions = if (options.isEmpty()) options else options.dropLast(1)
    val hasPick = selected.any { it != noneValue }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Image(painter = painterResource(id = image), contentDescription = null, modifier = Modifier.size(120.dp))
            Spacer(modifier = Modifier.height(16.dp))
            SpeechBubble(question)
            Spacer(modifier = Modifier.height(16.dp))
            Column(modifier = Modifier.fillMaxWidth()) {
                listOptions.forEachIndexed { index, (label, value) ->
                    ChecklistRow(
                        label = label,
                        selected = value in selected,
                        onClick = { onToggle(value) }
                    )
                    if (index < listOptions.lastIndex) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(NeutralBorder)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OptionRow(label = "괜찮아요", onClick = onNone, modifier = Modifier.weight(1f))
            OptionRow(
                label = "다음",
                onClick = onConfirm,
                emphasized = true,
                enabled = hasPick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/** 박스 없는 체크리스트 한 줄 — 줄 전체가 탭 영역이다 */
@Composable
private fun ChecklistRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 4.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (selected) Icons.Filled.CheckBox else Icons.Filled.CheckBoxOutlineBlank,
            contentDescription = null,
            tint = if (selected) AccentGreen else TextGray,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            style = AppTextStyles.body,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) AccentGreenDark else TextDark
        )
    }
}

/** [Step.SAFETY_STOP] — 안전 체크에서 위험 신호를 하나라도 고르면 여기로 온다 */
@Composable
private fun SafetyStopStep(role: KongiRole, myLat: Double?, myLon: Double?, onRestart: () -> Unit) {
    val context = LocalContext.current
    var nearestHospital by remember { mutableStateOf<Pair<HospitalMarker, Boolean?>?>(null) }
    var nearestPharmacy by remember { mutableStateOf<MartSpot?>(null) }
    var isLoadingNearby by remember { mutableStateOf(myLat != null && myLon != null) }
    var showCallConfirm by remember { mutableStateOf(false) }
    LaunchedEffect(myLat, myLon) {
        if (myLat == null || myLon == null) {
            isLoadingNearby = false
            return@LaunchedEffect
        }
        isLoadingNearby = true
        val region = runCatching { geocodeLocationName(context, Location("kongi").apply { latitude = myLat; longitude = myLon }) }.getOrNull()
        coroutineScope {
            val hospitalDeferred = async { findNearestHospital(myLat, myLon, preferDelivery = true) }
            val pharmacyDeferred = async { region?.let { findNearbyPharmacy(it, myLat, myLon) } }
            nearestHospital = hospitalDeferred.await()
            nearestPharmacy = pharmacyDeferred.await()
        }
        isLoadingNearby = false
    }
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Image(painter = painterResource(id = KongiImages.safetyStop), contentDescription = null, modifier = Modifier.size(140.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(ErrorRed.copy(alpha = 0.06f))
                    .border(width = 1.dp, color = ErrorRed.copy(alpha = 0.25f), shape = RoundedCornerShape(20.dp))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(imageVector = Icons.Filled.ErrorOutline, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "지금은 여행보다 병원이 먼저예요",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = KongiFontFamily,
                    color = TextDark,
                    textAlign = TextAlign.Center,
                    lineHeight = 23.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "담당 병원에 먼저 연락해보세요",
                    fontSize = 14.sp,
                    color = TextGray,
                    textAlign = TextAlign.Center
                )
                if (role == KongiRole.DAD) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(ErrorRed.copy(alpha = 0.15f)))
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "아빠가 바로 병원에 연락해주세요.\n이동이 필요하면 아내분은 뒷좌석에 편하게 앉혀주세요.",
                        fontSize = 13.sp,
                        color = TextGray,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            // 구체적인 도움(가까운 병원·약국)을 먼저 보여주고, 그다음 실제 행동(119)과 처음으로 순으로 배치한다
            if (isLoadingNearby) {
                CircularProgressIndicator(color = AccentGreen)
                Spacer(modifier = Modifier.height(16.dp))
            }
            nearestHospital?.let { (hospital, canDeliver) ->
                HospitalResultCard(hospital = hospital, canDeliver = canDeliver)
                Spacer(modifier = Modifier.height(12.dp))
            }
            nearestPharmacy?.let { pharmacy ->
                ResultInfoCard(
                    iconRes = R.drawable.ic_pharmacy,
                    title = "가장 가까운 약국",
                    subtitle = pharmacy.name,
                    detail = pharmacy.address,
                    iconTint = Color(0xFF7B61B0),
                    iconBg = Color(0xFFEFE9F7)
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
            OptionRow(
                label = "119 전화하기",
                onClick = { showCallConfirm = true },
                emphasized = true
            )
            Spacer(modifier = Modifier.height(10.dp))
            OptionRow(label = "처음으로", onClick = onRestart)
            Spacer(modifier = Modifier.height(24.dp))
        }

        if (showCallConfirm) {
            Call119ConfirmDialog(
                onDismiss = { showCallConfirm = false },
                onConfirmCall = {
                    showCallConfirm = false
                    try {
                        context.startActivity(
                            android.content.Intent(android.content.Intent.ACTION_DIAL, android.net.Uri.parse("tel:119"))
                        )
                    } catch (e: Exception) {
                        // 전화 앱이 없는 등 극히 드문 경우 — 조용히 무시
                    }
                }
            )
        }
    }
}

/** [SafetyStopStep]의 "119 전화하기"를 누르면 바로 다이얼로 가는 대신 한 번 더 확인한다 */
@Composable
private fun Call119ConfirmDialog(onDismiss: () -> Unit, onConfirmCall: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.4f))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .padding(32.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
                .padding(24.dp)
        ) {
            Text(text = "119에 전화할까요?", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "전화 앱으로 연결돼요.\n실수로 누르신 거라면 취소해주세요.", fontSize = 13.sp, color = TextGray, lineHeight = 18.sp)
            Spacer(modifier = Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .border(width = 1.dp, color = NeutralBorder, shape = RoundedCornerShape(14.dp))
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "취소", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ErrorRed)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onConfirmCall)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "전화하기", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                }
            }
        }
    }
}

/** 콩알이 질문 말풍선 — 배경 없이 굵은 글씨를 가운데 정렬로 보여준다 */
@Composable
private fun SpeechBubble(text: String) {
    AnimatedVisibility(
        visible = true,
        enter = fadeIn(animationSpec = tween(250)) + slideInVertically(animationSpec = tween(250)) { it / 10 }
    ) {
        Text(
            text = text,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = KongiFontFamily,
            color = TextDark,
            lineHeight = 25.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

/** 가로로 꽉 찬 버튼 한 줄 — [enabled]가 false면 흐리게 비활성화된다 */
@Composable
private fun OptionRow(
    label: String,
    onClick: () -> Unit,
    emphasized: Boolean = false,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(targetValue = if (isPressed && enabled) 0.97f else 1f, label = "optionRowScale")
    AnimatedVisibility(
        visible = true,
        modifier = modifier,
        enter = fadeIn(animationSpec = tween(250)) + slideInVertically(animationSpec = tween(250)) { it / 10 }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .scale(pressScale)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    when {
                        emphasized && enabled -> AccentGreen
                        emphasized -> AccentGreen.copy(alpha = 0.35f)
                        else -> Color.White
                    }
                )
                .let { if (emphasized) it else it.border(width = 1.dp, color = NeutralBorder, shape = RoundedCornerShape(16.dp)) }
                .clickable(
                    enabled = enabled,
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
                .padding(horizontal = 18.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Text(text = label, style = AppTextStyles.button, color = if (emphasized) Color.White else TextDark)
        }
    }
}

private val MAIN_QUESTION_STEPS = listOf(
    Step.SAFETY_CHECK, Step.SYMPTOMS, Step.ACTIVITY_INTENT, Step.LOCATION, Step.DESTINATION_TYPE, Step.LOCATION_SCOPE
)

private fun mainStepProgress(step: Step): Pair<Int, Int>? {
    val index = MAIN_QUESTION_STEPS.indexOf(step)
    return if (index == -1) null else index + 1 to MAIN_QUESTION_STEPS.size
}

/** 화면 맨 위 */
@Composable
private fun ChatStepHeader(progress: Pair<Int, Int>?, onBack: () -> Unit, onProgressTap: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "뒤로가기", tint = TextDark)
            }
            if (progress != null) {
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "${progress.first}/${progress.second}",
                    style = AppTextStyles.caption,
                    fontWeight = FontWeight.Bold,
                    color = TextGray,
                    modifier = Modifier.padding(end = 16.dp)
                )
            }
        }
        if (progress != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onProgressTap
                    )
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                repeat(progress.second) { index ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (index < progress.first) AccentGreen else AccentGreenSoft)
                    )
                }
            }
        }
    }
}

/** 가로로 꽉 찬 선택 카드 */
@Composable
private fun OptionCard(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(targetValue = if (isPressed) 0.97f else 1f, label = "optionCardScale")
    val borderColor by animateColorAsState(targetValue = if (selected) AccentGreen else NeutralBorder, animationSpec = tween(180), label = "optionCardBorder")
    val bgColor by animateColorAsState(targetValue = if (selected) AccentGreenSoft else Color.White, animationSpec = tween(180), label = "optionCardBg")
    Box(
        modifier = modifier
            .scale(pressScale)
            .heightIn(min = 64.dp)          // 짧은 텍스트여도 최소 높이 보장
            .clip(RoundedCornerShape(18.dp))
            .background(bgColor)
            .border(width = if (selected) 1.5.dp else 1.dp, color = borderColor, shape = RoundedCornerShape(18.dp))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center   // 세로/가로 가운데 정렬 → 버튼처럼 보임
    ) {
        Text(
            text = label,
            style = AppTextStyles.body,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) AccentGreenDark else TextDark,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** 점선 테두리 — Compose foundation에 기본 제공되는 게 없어서 Canvas로 직접 그린다 */
private fun Modifier.dashedBorder(color: Color, cornerRadius: androidx.compose.ui.unit.Dp, strokeWidth: androidx.compose.ui.unit.Dp = 1.5.dp) =
    this.drawWithContent {
        drawContent()
        val stroke = androidx.compose.ui.graphics.drawscope.Stroke(
            width = strokeWidth.toPx(),
            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
        )
        drawRoundRect(
            color = color,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius.toPx(), cornerRadius.toPx()),
            style = stroke
        )
    }

@Composable
private fun LocationStep(
    hasPermission: Boolean,
    detectedRegionLabel: String?,
    permissionDeniedOnce: Boolean,
    onRequestPermission: () -> Unit,
    onConfirm: () -> Unit,
    onManualRegionPicked: (String, Location?) -> Unit
) {
    var showSearch by remember { mutableStateOf(false) }

    // showSearch를 !hasPermission보다 먼저 검사해야 한다
    when {
        showSearch -> ManualRegionSearchStep(
            onBack = { showSearch = false },
            onPicked = { label, loc -> onManualRegionPicked(label, loc) }
        )
        !hasPermission -> Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Image(painter = painterResource(id = KongiImages.locationPermission), contentDescription = null, modifier = Modifier.size(140.dp))
            Spacer(modifier = Modifier.height(16.dp))
            SpeechBubble(
                if (permissionDeniedOnce) "설정에서 위치 권한을 직접 켜주셔야 해요!"
                else "근처 정보를 정확히 알려드리려면 위치 권한이 필요해요!"
            )
            Spacer(modifier = Modifier.height(24.dp))
            // 한 번 거부돼서 시스템 팝업을 더 못 띄우는 상태면, 버튼도 그 사실을 그대로 알려준다
            OptionRow(
                label = if (permissionDeniedOnce) "설정에서 허용하기" else "위치 허용하기",
                onClick = onRequestPermission,
                emphasized = true
            )
            Spacer(modifier = Modifier.height(10.dp))
            OptionRow(label = "괜찮아요, 지역을 직접 고를게요", onClick = { showSearch = true })
        }
        detectedRegionLabel == null -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = AccentGreen)
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = "위치를 확인하고 있어요…", fontSize = 13.sp, color = TextGray)
            }
        }
        else -> QuestionStep(
            question = "현재 위치가 \"$detectedRegionLabel\"가 맞나요?",
            options = listOf("네, 맞아요" to true, "아니요, 다른 위치로" to false),
            image = KongiImages.locationConfirm,
            onSelect = { yes -> if (yes) onConfirm() else showSearch = true }
        )
    }
}

@Composable
private fun ManualRegionSearchStep(onBack: () -> Unit, onPicked: (String, Location?) -> Unit) {
    val context = LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    val suggestions = remember(query) {
        if (query.isBlank()) emptyList() else ALL_REGION_LABELS.filter { it.contains(query) && !it.endsWith("전체") }.take(6)
    }
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        Text(
            text = "돌아가기",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = AccentGreen,
            modifier = Modifier.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onBack
            )
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = "어느 지역으로 볼까요?", fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = KongiFontFamily, color = TextDark)
        Spacer(modifier = Modifier.height(12.dp))
        TextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(text = "예: 경기도 평택시", fontSize = 14.sp, color = TextGray) },
            singleLine = true,
            colors = TextFieldDefaults.colors(
                unfocusedContainerColor = CardBackgroundGray,
                focusedContainerColor = CardBackgroundGray,
                unfocusedIndicatorColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                cursorColor = AccentGreen
            )
        )
        Spacer(modifier = Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            suggestions.forEach { label ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White)
                        .border(width = 1.dp, color = NeutralBorder, shape = RoundedCornerShape(14.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            val picked = label
                            scope.launch {
                                val loc = geocodeRegionCenter(context, picked)
                                onPicked(picked, loc)
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text(text = label, fontSize = 14.sp, color = TextDark)
                }
            }
        }
    }
}

@Composable
private fun DestinationTypeStep(
    preset: CategoryPreset?,
    forceShowAllTypes: Boolean,
    regionLabel: String,
    weatherLabel: String?,
    onSelectType: (DestinationType) -> Unit,
    onGoCulture: () -> Unit,
    onGoOutdoorAnyway: () -> Unit
) {
    if (preset == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = AccentGreen)
                Spacer(modifier = Modifier.height(12.dp))
                Text(text = "오늘 날씨를 확인하고 있어요…", fontSize = 13.sp, color = TextGray)
            }
        }
        return
    }
    if (preset == CategoryPreset.DEFAULT || forceShowAllTypes) {
        QuestionStep(
            question = "그럼 어디 쪽으로 가볼까요?",
            options = SELECTABLE_DESTINATION_TYPES.map { it.label to it },
            image = KongiImages.destinationTypeMain,
            onSelect = onSelectType
        )
        return
    }
    val message = when (preset) {
        CategoryPreset.FULL_REST -> "오늘은 많이 걷기 힘드실 것 같아서, 문화시설 위주로 찾아드릴게요"
        CategoryPreset.SEATED_REST -> "다리가 붓는다고 하셨으니, 앉아서 볼 수 있는 문화시설 위주로 볼까요?"
        CategoryPreset.INDOOR -> "오늘 ${regionLabel}은(는) ${weatherLabel ?: "날씨가 궂어서"}라서, 문화시설 위주로 찾아드릴까요?"
        CategoryPreset.DEFAULT -> "" // 위에서 이미 걸러짐(도달 안 함)
    }
    // FULL_REST(전혀 못 걷음)는 안전상 "그래도 밖으로" 버튼 자체를 안 보여준다
    if (preset == CategoryPreset.FULL_REST) {
        AckStep(message = message, image = KongiImages.destinationTypeAlt, buttonLabel = "문화시설 보러가기", onNext = onGoCulture)
    } else {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Image(painter = painterResource(id = KongiImages.destinationTypeAlt), contentDescription = null, modifier = Modifier.size(140.dp))
            Spacer(modifier = Modifier.height(16.dp))
            SpeechBubble(message)
            Spacer(modifier = Modifier.height(24.dp))
            OptionRow(label = "문화시설 보러가기", onClick = onGoCulture, emphasized = true)
            Spacer(modifier = Modifier.height(10.dp))
            OptionRow(label = "그래도 밖으로 나갈래요", onClick = onGoOutdoorAnyway)
        }
    }
}

// ── 6단계: 결과 화면 — 목적지 하나 + 근처 화장실/병원/사고구역을 같이 보여준다

private fun effectiveMaxKm(scope: SelectedRegionScope, profile: ConditionProfile): Double? {
    if (scope.mode != RegionScopeMode.NEARBY_LOCATION) return null
    val cap = profile.maxKmCap?.toDouble() ?: return NEARBY_LOCATION_RADIUS_KM
    return minOf(NEARBY_LOCATION_RADIUS_KM, cap)
}

private fun isDistanceCapped(scope: SelectedRegionScope, profile: ConditionProfile): Boolean {
    if (scope.mode != RegionScopeMode.NEARBY_LOCATION) return false
    val cap = profile.maxKmCap?.toDouble() ?: return false
    return cap < NEARBY_LOCATION_RADIUS_KM
}

/** 활동 의향 + 목적지 유형에 맞는 후보를 받아온다 */
private suspend fun fetchIntentCandidates(
    scope: SelectedRegionScope,
    intent: ActivityIntent,
    destinationType: DestinationType,
    originLat: Double?,
    originLon: Double?,
    effectiveMaxKm: Double?
): List<TourPlace> {
    // REST는 destinationType을 참조하지 않는다
    if (intent == ActivityIntent.REST) {
        val cafes = if (scope.mode == RegionScopeMode.NEARBY_LOCATION && originLat != null && originLon != null) {
            val radiusMeters = ((effectiveMaxKm ?: NEARBY_LOCATION_RADIUS_KM) * 1000).toInt().coerceIn(3_000, 600_000)
            TourRepository.getPlacesNear(originLat, originLon, TourCategory.CAFE, radiusMeters).getOrDefault(emptyList())
        } else {
            scope.areaCode?.let { TourRepository.getPlacesByAreaCode(it, scope.sigunguCode, TourCategory.CAFE).getOrDefault(emptyList()) }.orEmpty()
        }
        val wellness = scope.regionText?.let { TourRepository.getWellnessPlaces(it).getOrDefault(emptyList()) }.orEmpty()
            .filterNot { it.title.contains("스파") || it.title.contains("사우나") }
        return (cafes + wellness).distinctBy { it.id }
    }
    val nearbyRadiusMeters = ((effectiveMaxKm ?: NEARBY_LOCATION_RADIUS_KM) * 1000).toInt().coerceIn(3_000, 600_000)
    if (destinationType == DestinationType.CULTURE) {
        return fetchCultureCandidates(scope, originLat, originLon, nearbyRadiusMeters)
    }
    return fetchByDestinationType(destinationType, scope, originLat, originLon, nearbyRadiusMeters)
}

/** [rankDestinations]가 후보를 못 찾았을 때 "왜" 못 찾았는지 */
private enum class NoResultReason { NONE, NO_CANDIDATE_IN_DISTANCE, NO_THEME_IN_DISTANCE, NO_RESULT_AT_ALL }

private data class RankedDestinations(
    val places: List<TourPlace>,
    val reason: NoResultReason,
    // NO_THEME_IN_DISTANCE일 때만 채워진다
    val fallbackWithinDistance: List<TourPlace> = emptyList(),
    // "근처 다른 곳 보기"가 자동으로 전환할 목적지 유형
    val fallbackMostCommonType: DestinationType? = null
)

private fun sortByPhotoThenDistance(places: List<TourPlace>, originLat: Double?, originLon: Double?): List<TourPlace> =
    if (originLat != null && originLon != null) {
        places.distinctBy { it.id }.sortedWith(
            compareByDescending<TourPlace> { it.imageUrl != null }
                .thenBy { distanceKm(originLat, originLon, it.latitude!!, it.longitude!!) }
        )
    } else {
        places.distinctBy { it.id }.sortedByDescending { it.imageUrl != null }
    }

private const val SCORE_DISTANCE_WEIGHT = 30.0
private const val SCORE_PHOTO_WEIGHT = 15.0
private const val SCORE_SEATED_NEARBY_WEIGHT = 15.0
private const val SCORE_DELIVERY_WEIGHT = 20.0
private const val SCORE_HOSPITAL_FAR_PENALTY = 30.0
private const val SCORE_DANGER_ZONE_PENALTY = 10.0
private const val SCORE_STEEP_PENALTY = 10.0
private const val SCORE_TOP_CANDIDATE_LIMIT = 10
private const val SCORE_HOSPITAL_SEARCH_RADIUS_KM = 30

/** 사진 있음 우선 → 가까운 순으로 1차 정렬한 뒤 */
private suspend fun scoreAndSort(
    candidates: List<TourPlace>,
    destinationType: DestinationType,
    effectiveMaxKm: Double?,
    originLat: Double?,
    originLon: Double?,
    profile: ConditionProfile,
    dangerZones: List<BicycleAccidentZone>
): List<TourPlace> {
    val prelim = sortByPhotoThenDistance(candidates, originLat, originLon)
    if (originLat == null || originLon == null) return prelim
    val toScore = prelim.take(SCORE_TOP_CANDIDATE_LIMIT)
    val rest = prelim.drop(SCORE_TOP_CANDIDATE_LIMIT)
    if (toScore.isEmpty()) return prelim
    val treatAsSafe = destinationType == DestinationType.CULTURE
    val scored = coroutineScope {
        toScore.map { place ->
            async {
                val lat = place.latitude!!
                val lon = place.longitude!!
                val distKm = distanceKm(originLat, originLon, lat, lon)
                var score = 0.0
                if (effectiveMaxKm != null && effectiveMaxKm > 0) {
                    score += SCORE_DISTANCE_WEIGHT * (1 - (distKm / effectiveMaxKm)).coerceIn(0.0, 1.0)
                }
                if (place.imageUrl != null) score += SCORE_PHOTO_WEIGHT
                if (profile.needSeat) {
                    val hasSeatedNearby = coroutineScope {
                        val cafeDeferred = async { TourRepository.getPlacesNear(lat, lon, TourCategory.CAFE, 500).getOrDefault(emptyList()) }
                        val stayDeferred = async { TourRepository.getPlacesNear(lat, lon, TourCategory.STAY, 500).getOrDefault(emptyList()) }
                        cafeDeferred.await().isNotEmpty() || stayDeferred.await().isNotEmpty()
                    }
                    if (hasSeatedNearby) score += SCORE_SEATED_NEARBY_WEIGHT
                }
                if (profile.hospitalMaxKm != null) {
                    val hospitals = HospitalRepository.getNearbyHospitals(lat, lon, SCORE_HOSPITAL_SEARCH_RADIUS_KM).getOrDefault(emptyList())
                    val nearest = hospitals.minByOrNull { it.distanceKm ?: Double.MAX_VALUE }
                    val nearestKm = nearest?.distanceKm
                    if (nearestKm == null || nearestKm > profile.hospitalMaxKm) {
                        score -= SCORE_HOSPITAL_FAR_PENALTY
                    } else if (profile.preferDelivery && deliveryStatusOf(nearest!!) == true) {
                        score += SCORE_DELIVERY_WEIGHT
                    }
                }
                if (!treatAsSafe) {
                    if (dangerZones.any { distanceKm(lat, lon, it.latitude, it.longitude) <= 1.0 }) score -= SCORE_DANGER_ZONE_PENALTY
                    if (profile.avoidSteep && destinationType == DestinationType.MOUNTAIN) score -= SCORE_STEEP_PENALTY
                }
                place to score
            }
        }.awaitAll()
    }
    val orderedScored = scored.sortedByDescending { it.second }
    // "매번 똑같은 1등" 문제 완화
    val topScore = orderedScored.firstOrNull()?.second
    val finalOrder = if (topScore != null) {
        val tieThreshold = topScore - kotlin.math.abs(topScore) * 0.1
        val topTier = orderedScored.filter { it.second >= tieThreshold }
        val representative = topTier.random()
        listOf(representative) + (topTier - representative) + (orderedScored - topTier.toSet())
    } else {
        orderedScored
    }
    return finalOrder.map { it.first } + rest
}

/** 목적지 후보가 이 거리 안에 없으면(구체적 유형 매칭 실패) */
private suspend fun rankDestinations(
    candidates: List<TourPlace>,
    destinationType: DestinationType,
    maxKm: Double?,
    originLat: Double?,
    originLon: Double?,
    profile: ConditionProfile,
    dangerZones: List<BicycleAccidentZone>,
    fallbackProvider: (suspend () -> List<TypedCandidate>)? = null
): RankedDestinations {
    val withCoords = candidates.filter { it.latitude != null && it.longitude != null }
    val distanceFiltered = if (maxKm != null && originLat != null && originLon != null) {
        withCoords.filter { distanceKm(originLat, originLon, it.latitude!!, it.longitude!!) <= maxKm }
    } else {
        withCoords
    }
    if (distanceFiltered.isNotEmpty()) {
        val scored = scoreAndSort(distanceFiltered, destinationType, maxKm, originLat, originLon, profile, dangerZones)
        return RankedDestinations(scored, NoResultReason.NONE)
    }
    if (fallbackProvider == null) {
        return RankedDestinations(emptyList(), NoResultReason.NO_CANDIDATE_IN_DISTANCE)
    }
    val fallbackPool = fallbackProvider()
    val fallbackDistanceFiltered = if (maxKm != null && originLat != null && originLon != null) {
        fallbackPool.filter { it.place.latitude != null && it.place.longitude != null && distanceKm(originLat, originLon, it.place.latitude!!, it.place.longitude!!) <= maxKm }
    } else {
        fallbackPool.filter { it.place.latitude != null && it.place.longitude != null }
    }
    if (fallbackDistanceFiltered.isEmpty()) {
        return RankedDestinations(emptyList(), NoResultReason.NO_CANDIDATE_IN_DISTANCE)
    }
    val mostCommon = fallbackDistanceFiltered.groupingBy { it.type }.eachCount().maxByOrNull { it.value }?.key
    val scoredFallback = scoreAndSort(fallbackDistanceFiltered.map { it.place }, destinationType, maxKm, originLat, originLon, profile, dangerZones)
    return RankedDestinations(
        places = emptyList(),
        reason = NoResultReason.NO_THEME_IN_DISTANCE,
        fallbackWithinDistance = scoredFallback,
        fallbackMostCommonType = mostCommon
    )
}

/** 목적지 근처 숙소/카페/음식점 등을 거리순으로 몇 개만 추려온다 */
private suspend fun fetchNearbySorted(region: String, category: TourCategory, destLat: Double, destLon: Double, limit: Int): List<TourPlace> {
    val places = TourRepository.getPlaces(region, category).getOrDefault(emptyList())
        .filter { it.latitude != null && it.longitude != null }
    return places.sortedBy { distanceKm(destLat, destLon, it.latitude!!, it.longitude!!) }.take(limit)
}

/** 지오코딩까지 마친 화장실 — 목적지 근처 목록에도, 미니맵 마커에도 그대로 쓴다 */
private data class NearbyRestroom(val restroom: Restroom, val latitude: Double, val longitude: Double)

/** 목적지 근처 공중화장실을 거리순으로 몇 개 찾는다 */
private suspend fun findNearbyRestrooms(context: android.content.Context, region: String, destLat: Double, destLon: Double): List<NearbyRestroom> {
    // 화장실 API엔 좌표가 없어서 미리 거리순으로 못 추리고, 지오코딩해봐야 거리를 알 수 있다
    val restrooms = RestroomRepository.getRestrooms(region).getOrDefault(emptyList()).take(40)
    if (restrooms.isEmpty()) return emptyList()
    val geocoded = coroutineScope {
        restrooms.map { r -> async(Dispatchers.IO) { geocodeAddress(context, r.address)?.let { NearbyRestroom(r, it.latitude, it.longitude) } } }.awaitAll()
    }.filterNotNull()
    return geocoded
        .filter { distanceKm(destLat, destLon, it.latitude, it.longitude) <= 5.0 }
        .sortedBy { distanceKm(destLat, destLon, it.latitude, it.longitude) }
}

/** 목적지 근처에서 가장 가까운 병원과, 지금 분만 가능한지를 같이 돌려준다 */
private suspend fun deliveryStatusOf(hospital: HospitalMarker): Boolean? {
    val capacity = HospitalRepository.getDeliveryCapacity(hospital.id)
    return when {
        capacity?.normalDelivery == true || capacity?.highRiskDelivery == true -> true
        capacity != null && capacity.normalDelivery == false && capacity.highRiskDelivery == false -> false
        else -> HospitalRepository.getHospitalDetail(hospital.id)?.departments?.contains("산부인과")
    }
}

/** [preferDelivery]가 false면(초기/중기) 그냥 가장 가까운 병원 하나만 본다 */
private suspend fun findNearestHospital(destLat: Double, destLon: Double, preferDelivery: Boolean): Pair<HospitalMarker, Boolean?>? {
    val hospitals = HospitalRepository.getNearbyHospitals(destLat, destLon, 5).getOrDefault(emptyList())
        .sortedBy { it.distanceKm ?: Double.MAX_VALUE }
    if (hospitals.isEmpty()) return null
    if (!preferDelivery) {
        val nearest = hospitals.first()
        return nearest to deliveryStatusOf(nearest)
    }
    // 가까운 순 상위 5곳까지만 분만가능 여부를 같이 확인한다(전부 확인하면 느려진다)
    val candidates = hospitals.take(5)
    val withCapacity = coroutineScope {
        candidates.map { h -> async { h to deliveryStatusOf(h) } }.awaitAll()
    }
    val deliverable = withCapacity.filter { it.second == true }
    return deliverable.firstOrNull() ?: withCapacity.first()
}

private const val DANGER_ZONE_RADIUS_KM = 5.0

/** 실내(문화시설) 대안 후보를 찾을 반경 — 목적지 바로 근처(도보/짧은 이동 범위)만 본다 */
private const val INDOOR_ALTERNATIVE_RADIUS_METERS = 15_000

private suspend fun fetchDangerZonesForRegion(region: String): List<BicycleAccidentZone> {
    val sidoCode = SidoCodes.codeForAdminArea(region.substringBefore(' ')) ?: return emptyList()
    return BicycleAccidentZoneRepository.getZonesForSido(sidoCode).getOrDefault(emptyList())
}

private suspend fun findDangerZoneNear(region: String, destLat: Double, destLon: Double): BicycleAccidentZone? {
    val zones = fetchDangerZonesForRegion(region)
    return zones.filter { distanceKm(destLat, destLon, it.latitude, it.longitude) <= DANGER_ZONE_RADIUS_KM }
        .minByOrNull { distanceKm(destLat, destLon, it.latitude, it.longitude) }
}

private suspend fun findNearbyConvenienceStores(
    needSnackStore: Boolean,
    careChoices: Map<Symptom, CareChoice>,
    destLat: Double,
    destLon: Double
): List<MartSpot> {
    if (!needSnackStore) return emptyList()
    val marts = MartRepository.getNearbyMarts(destLat, destLon, 1500).getOrDefault(emptyList())
        .filter { it.category == MartCategory.PRODUCE || it.category == MartCategory.CONVENIENCE }
    val preferredFirst = when (careChoices[Symptom.NAUSEA] ?: careChoices[Symptom.NAUSEA_REMAIN]) {
        CareChoice.FRUIT -> MartCategory.PRODUCE
        CareChoice.SODA, CareChoice.PLAIN_SNACK -> MartCategory.CONVENIENCE
        else -> null
    }
    return marts.sortedWith(
        compareByDescending<MartSpot> { preferredFirst != null && it.category == preferredFirst }
            .thenBy { distanceKm(destLat, destLon, it.latitude, it.longitude) }
    ).take(5)
}

/** "가볍게 걷고 싶어요"를 골랐을 때만 참고용으로 같이 보여줄 두루누비 걷기 코스 */
private suspend fun fetchWalkingCourseSummaries(region: String, maxWalkLevel: Int): List<SavedCourseWalkingCourse> {
    if (maxWalkLevel <= 0) return emptyList()
    return DurunubiRepository.getWalkingCourses(region).getOrDefault(emptyList())
        .filter { it.level == null || it.level <= maxWalkLevel }
        .take(2)
        .map { SavedCourseWalkingCourse(it.title, it.distanceKm, it.durationMinutes, it.level) }
}

/** 목적지에서 가장 가까운 약국 하나 — 병원과 달리 항상(입덧 여부와 무관하게) 시도한다 */
private suspend fun findNearbyPharmacy(region: String, destLat: Double, destLon: Double): MartSpot? =
    MartRepository.getNearbyPharmacies(region).getOrDefault(emptyList())
        .minByOrNull { distanceKm(destLat, destLon, it.latitude, it.longitude) }

private suspend fun findRestStop(
    context: android.content.Context,
    region: String,
    originLat: Double?,
    originLon: Double?,
    destLat: Double,
    destLon: Double,
    restIntervalMin: Int
): SavedCourseRestStop? {
    if (originLat == null || originLon == null) return null
    val totalKm = distanceKm(originLat, originLon, destLat, destLon)
    val estimatedMinutes = totalKm / 60.0 * 60.0
    if (estimatedMinutes <= restIntervalMin) return null
    val midLat = (originLat + destLat) / 2.0
    val midLon = (originLon + destLon) / 2.0
    val restroom = findNearbyRestrooms(context, region, midLat, midLon).firstOrNull()
    val cafe = fetchNearbySorted(region, TourCategory.CAFE, midLat, midLon, 1).firstOrNull()
    if (restroom == null && cafe == null) return null
    return SavedCourseRestStop(
        restroomName = restroom?.restroom?.name,
        restroomLatitude = restroom?.latitude,
        restroomLongitude = restroom?.longitude,
        cafeName = cafe?.title,
        cafeLatitude = cafe?.latitude,
        cafeLongitude = cafe?.longitude
    )
}

private suspend fun buildAndStoreDraftCourse(
    context: android.content.Context,
    region: String,
    originLat: Double?,
    originLon: Double?,
    picked: TourPlace,
    moreAttractions: List<TourPlace>,
    activityIntent: ActivityIntent,
    conditionProfile: ConditionProfile,
    careChoices: Map<Symptom, CareChoice>,
    // 프리셋 판정([resolvePreset])에서 이미 계산해둔 값
    indoorMode: Boolean,
    destinationType: DestinationType
) {
    val dLat = picked.latitude ?: return
    val dLon = picked.longitude ?: return
    val destinationRegion = runCatching {
        geocodeLocationName(context, Location("kongi").apply { latitude = dLat; longitude = dLon })
    }.getOrNull() ?: region
    return coroutineScope {
        val staysDeferred = async { fetchNearbySorted(destinationRegion, TourCategory.STAY, dLat, dLon, 4) }
        val cafesDeferred = async { fetchNearbySorted(destinationRegion, TourCategory.CAFE, dLat, dLon, 4) }
        val foodDeferred = async { fetchNearbySorted(destinationRegion, TourCategory.FOOD, dLat, dLon, 4) }
        val restroomsDeferred = async { findNearbyRestrooms(context, destinationRegion, dLat, dLon) }
        val hospitalDeferred = async { findNearestHospital(dLat, dLon, preferDelivery = conditionProfile.preferDelivery) }
        val dangerDeferred = async { findDangerZoneNear(destinationRegion, dLat, dLon) }
        val convenienceDeferred = async { findNearbyConvenienceStores(conditionProfile.needSnackStore, careChoices, dLat, dLon) }
        val needsIndoorAlternative = indoorMode && activityIntent == ActivityIntent.SIGHTSEE && destinationType != DestinationType.CULTURE
        val indoorCandidatesDeferred = async {
            if (needsIndoorAlternative) {
                fetchCultureCandidates(SelectedRegionScope(RegionScopeMode.NEARBY_LOCATION), dLat, dLon, INDOOR_ALTERNATIVE_RADIUS_METERS)
            } else {
                emptyList()
            }
        }
        val walkingCoursesDeferred = async {
            if (activityIntent == ActivityIntent.LIGHT_WALK) fetchWalkingCourseSummaries(destinationRegion, conditionProfile.maxWalkLevel) else emptyList()
        }
        val pharmacyDeferred = async { findNearbyPharmacy(destinationRegion, dLat, dLon) }
        val restStopDeferred = async { findRestStop(context, destinationRegion, originLat, originLon, dLat, dLon, conditionProfile.restIntervalMin) }
        val stays = staysDeferred.await()
        val cafes = cafesDeferred.await()
        val food = foodDeferred.await()
        val restrooms = restroomsDeferred.await()
        val hospitalResult = hospitalDeferred.await()
        val dangerZone = dangerDeferred.await()
        val convenienceStores = convenienceDeferred.await()
        val indoorCandidates = indoorCandidatesDeferred.await()
        val walkingCourses = walkingCoursesDeferred.await()
        val pharmacy = pharmacyDeferred.await()
        val restStop = restStopDeferred.await()
        // 실내 대안이 있으면 "갈만한 곳" 맨 앞에 하나 끼워준다
        val finalMoreAttractions = if (needsIndoorAlternative && indoorCandidates.isNotEmpty()) {
            val nearestIndoor = indoorCandidates.minByOrNull { distanceKm(dLat, dLon, it.latitude!!, it.longitude!!) }
            listOfNotNull(nearestIndoor) + moreAttractions.filterNot { it.id == nearestIndoor?.id }
        } else {
            moreAttractions
        }
        DraftCourseHolder.current = SavedCourse(
            name = picked.title,
            destination = picked.toSavedCoursePlace(),
            moreAttractions = finalMoreAttractions.take(4).map { it.toSavedCoursePlace() },
            stays = stays.map { it.toSavedCoursePlace() },
            cafes = cafes.map { it.toSavedCoursePlace() },
            food = food.map { it.toSavedCoursePlace() },
            restrooms = restrooms.map { SavedCourseRestroom(it.restroom.name, it.restroom.address, it.latitude, it.longitude) },
            convenienceStores = convenienceStores.map { SavedCourseMart(it.name, it.address, it.category == MartCategory.PRODUCE, it.latitude, it.longitude) },
            hospitalName = hospitalResult?.first?.name,
            hospitalAddress = hospitalResult?.first?.address,
            hospitalTel = hospitalResult?.first?.tel,
            hospitalLatitude = hospitalResult?.first?.latitude,
            hospitalLongitude = hospitalResult?.first?.longitude,
            hospitalCanDeliver = hospitalResult?.second,
            dangerZoneNote = dangerZone?.spotName,
            dangerZoneLatitude = dangerZone?.latitude,
            dangerZoneLongitude = dangerZone?.longitude,
            dangerZoneOccurrenceCount = dangerZone?.occurrenceCount,
            pharmacyName = pharmacy?.name,
            pharmacyAddress = pharmacy?.address,
            pharmacyLatitude = pharmacy?.latitude,
            pharmacyLongitude = pharmacy?.longitude,
            walkingCourses = walkingCourses,
            restStop = restStop
        )
    }
}

@Composable
private fun ResultStep(
    region: String,
    destLat: Double?,
    destLon: Double?,
    stage: KongiStage,
    stageData: PregnancyStage?,
    role: KongiRole,
    symptoms: Set<Symptom>,
    careChoices: Map<Symptom, CareChoice>,
    conditionProfile: ConditionProfile,
    activityIntent: ActivityIntent,
    regionScope: SelectedRegionScope,
    destinationType: DestinationType,
    // 프리셋 판정에서 이미 계산해둔 값 — 여기서 다시 계산하지 않는다
    indoorMode: Boolean,
    courseSaved: Boolean,
    onSaved: () -> Unit,
    onPlaceClick: (TourPlace) -> Unit,
    onSeeMoreClick: () -> Unit,
    // 저장 전이면 null(draft), 저장 후면 실제 저장된 코스 id를 넘긴다
    onViewOnMap: (savedCourseId: String?) -> Unit,
    // "근처에 없어요" 재시도 버튼
    onPickDifferentArea: () -> Unit = {},
    onSwitchDestinationType: (DestinationType) -> Unit = {},
    // destType==CULTURE인데 근처에 문화시설이 하나도 없을 때 "그래도 야외로 나가기"
    onGoOutdoorInstead: () -> Unit = {}
) {
    val context = LocalContext.current
    var isLoading by remember { mutableStateOf(true) }
    var noResultReason by remember { mutableStateOf(NoResultReason.NONE) }
    // NO_THEME_IN_DISTANCE일 때 "그냥 이 거리에서 볼래요"를 누르면 채워진다
    var fallbackCandidates by remember { mutableStateOf<List<TourPlace>>(emptyList()) }
    // "근처 다른 곳 보기"가 자동전환할 대상
    var fallbackMostCommonType by remember { mutableStateOf<DestinationType?>(null) }
    var usingFallbackTheme by remember { mutableStateOf(false) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    // NEARBY_LOCATION일 때만 의미 있는 실제 반경 — 컨디션 때문에 좁혀졌으면 배너로 알려준다
    val effMaxKm = remember(regionScope, conditionProfile) { effectiveMaxKm(regionScope, conditionProfile) }
    val distanceCapped = remember(regionScope, conditionProfile) { isDistanceCapped(regionScope, conditionProfile) }
    // 이 조건으로 이미 한 번 받아왔는지 기억해둔다
    var fetchedSignature by rememberSaveable { mutableStateOf<String?>(null) }
    val currentSignature = "$region|$destLat|$destLon|$activityIntent|$regionScope|$destinationType"

    // "근처 다른 곳 보기"용 6유형 조회는 실제로 필요할 때만(테마 필터가 비었을 때) 부른다
    val fallbackProvider: (suspend () -> List<TypedCandidate>)? =
        if (activityIntent != ActivityIntent.REST && destinationType != DestinationType.CULTURE) {
            {
                val nearbyRadiusMeters = ((effMaxKm ?: NEARBY_LOCATION_RADIUS_KM) * 1000).toInt().coerceIn(3_000, 600_000)
                fetchAllDestinationCandidates(regionScope, destLat, destLon, nearbyRadiusMeters)
            }
        } else null

    LaunchedEffect(currentSignature) {
        if (fetchedSignature == currentSignature && DraftCourseHolder.current != null) {
            isLoading = false
            noResultReason = NoResultReason.NONE
            return@LaunchedEffect
        }
        isLoading = true
        noResultReason = NoResultReason.NONE
        usingFallbackTheme = false
        fallbackCandidates = emptyList()
        fallbackMostCommonType = null
        val candidates = fetchIntentCandidates(regionScope, activityIntent, destinationType, destLat, destLon, effMaxKm)
        // 점수제의 사고구역 감점은 출발지 기준 시/도 하나만 미리 받아 재사용한다
        val dangerZones = fetchDangerZonesForRegion(region)
        val ranked = rankDestinations(candidates, destinationType, effMaxKm, destLat, destLon, conditionProfile, dangerZones, fallbackProvider)
        if (ranked.reason == NoResultReason.NO_THEME_IN_DISTANCE) {
            fallbackCandidates = ranked.fallbackWithinDistance
            fallbackMostCommonType = ranked.fallbackMostCommonType
        }
        val picked = ranked.places.firstOrNull()
        if (picked == null || picked.latitude == null || picked.longitude == null) {
            DraftCourseHolder.current = null
            noResultReason = ranked.reason
            isLoading = false
            return@LaunchedEffect
        }
        val moreAttractions = ranked.places.drop(1).take(4)
        buildAndStoreDraftCourse(context, region, destLat, destLon, picked, moreAttractions, activityIntent, conditionProfile, careChoices, indoorMode, destinationType)
        fetchedSignature = currentSignature
        isLoading = false
    }

    // "그냥 이 거리에서 볼래요"
    fun acceptFallbackDestination() {
        val picked = fallbackCandidates.firstOrNull() ?: return
        usingFallbackTheme = true
        noResultReason = NoResultReason.NONE
        scope.launch {
            isLoading = true
            buildAndStoreDraftCourse(
                context, region, destLat, destLon, picked, fallbackCandidates.drop(1).take(4), activityIntent, conditionProfile, careChoices, indoorMode, destinationType
            )
            fetchedSignature = currentSignature
            isLoading = false
        }
    }

    // 증상이 여러 개 선택돼 있어도 카드 문구는 한 줄만 보여준다
    val primaryDisplaySymptom = symptomOptionsFor(stage, null).firstOrNull { it in symptoms && it != Symptom.FINE }
        ?: symptoms.firstOrNull { it != Symptom.FINE }
    val moodNote = when (primaryDisplaySymptom) {
        Symptom.NAUSEA -> "입덧 때문에 힘드실 텐데, 무리하지 않고 다녀올 만한 곳들이에요"
        Symptom.TIRED -> "피곤하실 텐데 천천히 둘러보세요"
        Symptom.FREQUENT_URINE -> "화장실 위치까지 같이 챙겨드렸어요!"
        Symptom.DIZZY -> "어지러우실 수 있으니 천천히, 무리하지 마세요"
        Symptom.BACK_PAIN -> "허리도 아프신데 고생 많으세요. 천천히 다녀오세요"
        Symptom.NAUSEA_REMAIN -> "입덧이 아직 남아있으시죠, 무리하지 마세요"
        Symptom.LEG_CRAMP -> "다리가 저릴 수 있으니 자주 쉬어가며 다녀오세요"
        Symptom.SWELLING -> "부종 있으실 땐 무리하지 않는 게 최고예요"
        Symptom.SHORT_BREATH -> "숨이 찰 수 있으니 천천히 다녀오세요"
        Symptom.SLEEPLESS -> "푹 쉬시면서 편하게 다녀오세요"
        Symptom.FINE, null -> "콩알이가 골라봤어요"
    }
    var showSaveSheet by remember { mutableStateOf(false) }
    var savedNameLocal by remember { mutableStateOf<String?>(null) }

    // 이 시점부터는 DraftCourseHolder가 유일한 소스다
    val draftNow = DraftCourseHolder.current
    val displayMoreAttractions = draftNow?.moreAttractions?.map { it.toTourPlace() } ?: emptyList()
    val displayStays = draftNow?.stays?.map { it.toTourPlace() } ?: emptyList()
    val displayCafes = draftNow?.cafes?.map { it.toTourPlace() } ?: emptyList()
    val displayFood = draftNow?.food?.map { it.toTourPlace() } ?: emptyList()

    fun removeFromDraft(placeId: String) {
        val course = DraftCourseHolder.current ?: return
        DraftCourseHolder.current = course.copy(
            moreAttractions = course.moreAttractions.filterNot { it.contentId == placeId },
            stays = course.stays.filterNot { it.contentId == placeId },
            cafes = course.cafes.filterNot { it.contentId == placeId },
            food = course.food.filterNot { it.contentId == placeId }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(painter = painterResource(id = KongiImages.resultLoading), contentDescription = null, modifier = Modifier.size(160.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    AnimatedLoadingText(
                        messages = listOf(
                            "콩알이가 열심히 찾아보고 있어요",
                            "근처 장소를 살펴보는 중",
                            "날씨랑 컨디션도 같이 확인하는 중",
                            "거의 다 됐어요"
                        )
                    )
                }
            }
            noResultReason != NoResultReason.NONE || draftNow == null -> NoResultRetryCard(
                reason = if (draftNow == null && noResultReason == NoResultReason.NONE) NoResultReason.NO_RESULT_AT_ALL else noResultReason,
                destinationType = destinationType,
                onPickDifferentArea = onPickDifferentArea,
                onSwitchDestinationType = { fallbackMostCommonType?.let(onSwitchDestinationType) },
                onAcceptFallback = ::acceptFallbackDestination,
                onGoOutdoorInstead = onGoOutdoorInstead
            )
            else -> {
                val dest = draftNow.destination.toTourPlace()
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "${dest.title} 어때요?\n근처 정보도 같이 챙겨드릴게요",
                                style = AppTextStyles.cardTitle,
                                fontFamily = KongiFontFamily,
                                color = TextDark,
                                fontSize = 20.sp,
                                lineHeight = 28.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(text = moodNote, style = AppTextStyles.caption, color = TextGray)
                        }
                    }
                    if (indoorMode) {
                        item {
                            Text(
                                text = "☔ 오늘 날씨·미세먼지가 안 좋아요. 실내 위주 대안도 같이 챙겨드렸어요",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextDark,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AccentGreenSoft)
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                    if (distanceCapped && effMaxKm != null) {
                        item {
                            Text(
                                text = "컨디션을 고려해 ${effMaxKm.toInt()}km 이내로 찾았어요",
                                fontSize = 12.sp,
                                color = TextGray,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CardBackgroundGray)
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                    if (usingFallbackTheme) {
                        item {
                            Text(
                                text = "요청하신 \"${destinationType.label}\"은(는) 아니지만, 이 거리 안에서 찾은 곳이에요",
                                fontSize = 12.sp,
                                color = TextGray,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CardBackgroundGray)
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = { onViewOnMap(if (courseSaved) draftNow.id else null) }
                                ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_map_pin),
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(AccentGreen),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "지도로 보기",
                                style = AppTextStyles.label,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = AccentGreen

                            )
                        }
                    }
                    item {
                        NearbyPlaceCard(
                            place = dest,
                            myLocation = null,
                            category = TourCategory.ATTRACTION,
                            modifier = Modifier.fillMaxWidth().height(180.dp),
                            onClick = { onPlaceClick(dest) },
                            showFavorite = false
                        )
                    }
                    item { TravelTipsCard(stageData = stageData, symptoms = symptoms) }
                    if (role == KongiRole.DAD) {
                        item {
                            DadChecklistCard(
                                symptoms = symptoms,
                                stage = stage,
                                restIntervalMin = conditionProfile.restIntervalMin
                            )
                        }
                    }
                    val onRemovePlace: ((TourPlace) -> Unit)? = if (courseSaved) null else {
                        { place -> removeFromDraft(place.id) }
                    }
                    if (displayMoreAttractions.isNotEmpty()) {
                        item { ResultSectionTitle("이 근처 갈만한 곳") }
                        item {
                            PlaceGrid(
                                places = displayMoreAttractions,
                                onPlaceClick = onPlaceClick,
                                onRemove = onRemovePlace
                            )
                        }
                    }
                    val hasHospital =
                        draftNow.hospitalName != null && draftNow.hospitalLatitude != null && draftNow.hospitalLongitude != null
                    // 화장실/편의점/약국/걷기코스/쉬어가기 지점
                    val quickInfoItems = buildList {
                        add(
                            if (draftNow.restrooms.isNotEmpty()) {
                                QuickInfoItem(
                                    R.drawable.ic_restroom,
                                    "화장실 ${draftNow.restrooms.size}곳",
                                    draftNow.restrooms.first().name
                                )
                            } else {
                                QuickInfoItem(R.drawable.ic_restroom, "화장실", "이 근처엔 등록된 정보가 없어요")
                            }
                        )
                        if (draftNow.convenienceStores.isNotEmpty()) {
                            add(QuickInfoItem(R.drawable.ic_convenience, "근처 편의점·과일", draftNow.convenienceStores.first().name))
                        }
                        if (draftNow.pharmacyName != null) {
                            add(QuickInfoItem(R.drawable.ic_pharmacy, "근처 약국", draftNow.pharmacyName!!))
                        }
                        draftNow.restStop?.let { stop ->
                            val stopLabel =
                                listOfNotNull(stop.restroomName, stop.cafeName).joinToString(" · ")
                            if (stopLabel.isNotBlank()) add(QuickInfoItem(R.drawable.ic_route, "가는 길에 쉬어가기", stopLabel))
                        }
                    }
                    // 병원/화장실 등을 시기·증상에 따라 이리저리 옮기던 것 대신, 항상 같은 순서로 고정한다
                    item { ResultSectionTitle("빠른 정보") }
                    if (hasHospital) {
                        item {
                            HospitalResultCard(
                                hospital = HospitalMarker(
                                    id = "draft_hospital",
                                    name = draftNow.hospitalName.orEmpty(),
                                    address = draftNow.hospitalAddress.orEmpty(),
                                    tel = draftNow.hospitalTel,
                                    latitude = draftNow.hospitalLatitude ?: 0.0,
                                    longitude = draftNow.hospitalLongitude ?: 0.0,
                                    distanceKm = null,
                                    hours = null
                                ),
                                canDeliver = draftNow.hospitalCanDeliver
                            )
                        }
                    }
                    item { QuickInfoGrid(quickInfoItems) }
                    item {
                        if (draftNow.dangerZoneNote != null) {
                            ResultInfoCard(
                                iconRes = R.drawable.ic_bike,
                                title = "주의구역",
                                subtitle = "근처에 자전거 사고 다발 구간 있어요\n보행 시 조심하세요!",
                                detail = draftNow.dangerZoneNote,
                                borderColor = ErrorRed,
                                iconTint = ErrorRed,
                                iconBg = Color(0xFFFBEAE8)
                            )
                        } else {
                            Text(
                                text = "등록된 자전거 사고구역 정보는 아직 없어요",
                                style = AppTextStyles.caption,
                                color = TextGray
                            )
                        }
                    }
                    item {
                        Text(
                            text = "* 빠른정보 위치는 지도에서 확인하실 수 있어요",
                            style = AppTextStyles.caption,
                            color = Color.Red
                        )
                    }
                    if (displayStays.isNotEmpty()) {
                        item { ResultSectionTitle("근처 숙소") }
                        item {
                            PlaceRow(
                                places = displayStays,
                                onPlaceClick = onPlaceClick,
                                onRemove = onRemovePlace
                            )
                        }
                    }
                    if (displayCafes.isNotEmpty()) {
                        item { ResultSectionTitle("근처 카페") }
                        item {
                            PlaceRow(
                                places = displayCafes,
                                onPlaceClick = onPlaceClick,
                                onRemove = onRemovePlace
                            )
                        }
                    }
                    if (displayFood.isNotEmpty()) {
                        item { ResultSectionTitle("근처 음식점") }
                        item {
                            PlaceRow(
                                places = displayFood,
                                onPlaceClick = onPlaceClick,
                                onRemove = onRemovePlace
                            )
                        }
                    }
                    item {
                        Text(
                            text = "실제 이동 거리·방문은 담당 의사와 상담 후 결정하세요",
                            fontSize = 11.sp,
                            color = TextGray,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    item {
                        if (courseSaved) {
                            Text(
                                text = savedNameLocal?.let { "'$it'으로 저장했어요!\nMY 탭에서 다시 볼 수 있어요!" }
                                    ?: "저장했어요!\nMY 탭에서 다시 볼 수 있어요!",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AccentGreenDark,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        } else {
                            OptionRow(
                                label = "이 여행 저장하기",
                                onClick = { showSaveSheet = true },
                                emphasized = true
                            )
                        }
                    }
                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }

    if (showSaveSheet) {
        // DraftCourseHolder를 그대로 저장한다
        SaveCourseSheet(
            defaultName = draftNow?.destination?.title.orEmpty(),
            existingNames = remember { SavedCourseStore.getAll(context).map { it.name }.toSet() },
            onDismiss = { showSaveSheet = false },
            onConfirm = { name ->
                val draft = DraftCourseHolder.current
                if (draft != null) {
                    val saved = draft.copy(name = name)
                    SavedCourseStore.save(context, saved)
                    DraftCourseHolder.current = saved
                    savedNameLocal = name
                    onSaved()
                }
                showSaveSheet = false
            }
        )
    }
}

/** 로딩 중 몇 초마다 문구가 바뀌면서 페이드로 전환되는 텍스트 */
@Composable
private fun AnimatedLoadingText(messages: List<String>, intervalMs: Long = 1800L) {
    var index by remember { mutableStateOf(0) }
    LaunchedEffect(messages) {
        while (true) {
            kotlinx.coroutines.delay(intervalMs)
            index = (index + 1) % messages.size
        }
    }
    var dotCount by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(450L)
            dotCount = (dotCount + 1) % 4
        }
    }
    androidx.compose.animation.AnimatedContent(
        targetState = index,
        transitionSpec = { fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(200)) },
        label = "loading_text"
    ) { i ->
        Text(
            text = messages[i] + ".".repeat(dotCount),
            fontSize = 13.sp,
            color = TextGray
        )
    }
}

/** "근처에 없어요" 화면 — [NoResultReason]에 따라 문구와 재시도 버튼이 달라진다 */
@Composable
private fun NoResultRetryCard(
    reason: NoResultReason,
    destinationType: DestinationType,
    onPickDifferentArea: () -> Unit,
    onSwitchDestinationType: () -> Unit,
    onAcceptFallback: () -> Unit,
    onGoOutdoorInstead: () -> Unit
) {
    val isCulture = destinationType == DestinationType.CULTURE
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        Image(painter = painterResource(id = KongiImages.noResult), contentDescription = null, modifier = Modifier.size(140.dp))
        Spacer(modifier = Modifier.height(16.dp))
        val message = when {
            isCulture -> "근처엔 문화시설이 마땅치 않네요 🥲"
            reason == NoResultReason.NO_THEME_IN_DISTANCE -> "이 지역 안엔 \"${destinationType.label}\"이(가) 없어요 🥲\n대신 이런 걸 보여드릴게요"
            reason == NoResultReason.NO_CANDIDATE_IN_DISTANCE -> "이 지역엔 콩알이가 찾은 곳이 아직 없어요."
            else -> "이 조건에 맞는 곳을 아직 못 찾았어요. 검색 범위나 목적지 종류를 바꿔서 다시 물어봐 주세요"
        }
        SpeechBubble(message)
        Spacer(modifier = Modifier.height(20.dp))
        if (!isCulture && reason != NoResultReason.NONE) {
            OptionRow(label = "다른 지역에서 찾기", onClick = onPickDifferentArea, emphasized = true)
            Spacer(modifier = Modifier.height(10.dp))
        }
        if (isCulture) {
            OptionRow(label = "그래도 야외로 나가기", onClick = onGoOutdoorInstead)
        } else if (reason == NoResultReason.NO_THEME_IN_DISTANCE) {
            OptionRow(label = "근처 다른 곳 보기", onClick = onSwitchDestinationType)
            Spacer(modifier = Modifier.height(10.dp))
            OptionRow(label = "그냥 이 지역에서 볼래요", onClick = onAcceptFallback)
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun ResultSectionTitle(text: String) {
    Text(text = text, style = AppTextStyles.body, fontWeight = FontWeight.Bold, color = TextDark, modifier = Modifier.padding(horizontal = 4.dp))
}

/** 숙소/카페/음식점/"갈만한 곳 더보기" 공용 가로 스크롤 카드 줄 */
@Composable
private fun PlaceRow(places: List<TourPlace>, onPlaceClick: (TourPlace) -> Unit, onRemove: ((TourPlace) -> Unit)? = null) {
    androidx.compose.foundation.lazy.LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(places, key = { it.id }) { place ->
            Box {
                NearbyPlaceCard(place = place, myLocation = null, category = TourCategory.ATTRACTION, onClick = { onPlaceClick(place) }, showFavorite = false)
                if (onRemove != null) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_x),
                        contentDescription = "이 곳 빼기",
                        colorFilter = ColorFilter.tint(Color.White),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f))
                            .padding(3.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onRemove(place) }
                            )
                    )
                }
            }
        }
    }
}

/** "이 근처 갈만한 곳" 전용 2열 그리드 */
@Composable
private fun PlaceGrid(places: List<TourPlace>, onPlaceClick: (TourPlace) -> Unit, onRemove: ((TourPlace) -> Unit)? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        places.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { place ->
                    Box(modifier = Modifier.weight(1f)) {
                        NearbyPlaceCard(
                            place = place,
                            myLocation = null,
                            category = TourCategory.ATTRACTION,
                            modifier = Modifier.fillMaxWidth().height(140.dp),
                            onClick = { onPlaceClick(place) },
                            showFavorite = false
                        )
                        if (onRemove != null) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_x),
                                contentDescription = "이 곳 빼기",
                                colorFilter = ColorFilter.tint(Color.White),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.45f))
                                    .padding(3.dp)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = { onRemove(place) }
                                    )
                            )
                        }
                    }
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
internal fun HospitalResultCard(hospital: HospitalMarker, canDeliver: Boolean?) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .border(width = 1.dp, color = NeutralBorder, shape = RoundedCornerShape(18.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFE4F0E6)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_hospital),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(AccentGreenDark),
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "가장 가까운 응급실", style = AppTextStyles.caption, color = TextGray)
                    Spacer(modifier = Modifier.width(4.dp))
                    val (badgeText, badgeColor) = when (canDeliver) {
                        true -> "· 분만가능" to AccentGreenDark
                        false -> "· 분만불가" to ErrorRed
                        null -> "· 분만정보 미제공" to TextGray
                    }
                    Text(text = badgeText, style = AppTextStyles.caption, fontWeight = FontWeight.Bold, color = badgeColor)
                }
                Text(text = hospital.name, style = AppTextStyles.body, fontWeight = FontWeight.Bold, color = TextDark)
            }
        }
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(NeutralBorder))
        Text(text = hospital.address, style = AppTextStyles.label, fontWeight = FontWeight.Normal, color = TextGray)
        val tel = hospital.tel
        if (tel != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    try {
                        context.startActivity(android.content.Intent(android.content.Intent.ACTION_DIAL, android.net.Uri.parse("tel:$tel")))
                    } catch (e: Exception) {
                        // 전화 앱이 없는 극히 드문 경우 — 조용히 무시
                    }
                }
            ) {
                Icon(imageVector = Icons.Filled.Call, contentDescription = null, tint = AccentGreenDark, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = tel,
                    style = AppTextStyles.caption,
                    fontWeight = FontWeight.SemiBold,
                    color = AccentGreenDark
                )
            }
        }
    }
}

/** [QuickInfoGrid] 한 칸 */
internal data class QuickInfoItem(val iconRes: Int, val title: String, val subtitle: String)

@Composable
internal fun QuickInfoGrid(items: List<QuickInfoItem>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { item ->
                    QuickInfoCard(iconRes = item.iconRes, title = item.title, subtitle = item.subtitle, modifier = Modifier.weight(1f))
                }
                repeat(3 - row.size) { Spacer(modifier = Modifier.weight(1f)) }
            }
        }
    }
}

/** 증상별로 실제로 도움 되는 여행 요령 */
private fun travelTipFor(symptom: Symptom): String = when (symptom) {
    Symptom.NAUSEA, Symptom.NAUSEA_REMAIN -> "차 안 냄새를 줄이고 창문을 자주 환기해주세요.\n새콤한 과일·탄산음료가 도움이 될 수 있고,\n공복 상태로 오래 이동하면 더 심해질 수 있어요."
    Symptom.TIRED -> "무리하지 말고 중간중간 쉬어가세요.\n짧게라도 눈을 붙이면 한결 나아져요."
    Symptom.FREQUENT_URINE -> "출발 전 화장실을 미리 들르고,\n이동 중에도 화장실 위치를 미리 확인해두세요."
    Symptom.DIZZY -> "자세를 바꿀 땐 천천히 움직이세요.\n어지러우면 참지 말고 바로 앉아서 쉬어가세요."
    Symptom.BACK_PAIN -> "틈틈이 스트레칭 해주세요!!\n평평한 길 위주로 걷고, 같은 자세로 오래 앉아있지 않는 게 좋아요."
    Symptom.LEG_CRAMP -> "다리를 자주 움직여주고 발목을 돌려주세요.\n수분을 충분히 드시는 것도 도움이 돼요."
    Symptom.SWELLING -> "쉴 때는 다리를 심장보다 높게 올려주세요.\n꽉 조이는 신발은 피하는 게 좋아요."
    Symptom.SHORT_BREATH -> "무리한 활동은 피하고,\n숨이 차면 바로 멈춰서 천천히 쉬어가세요."
    Symptom.SLEEPLESS -> "낮 동안 짧게라도 눈을 붙이세요\n 편하게 기댈 수 있는 곳 위주로 챙겨드렸어요."
    Symptom.FINE -> "컨디션이 좋으시다니 다행이에요!\n그래도 무리하지 않는 선에서 즐겁게 다녀오세요."
}

/** 결과 화면 상단의 "이 시기에 맞는 여행법" */
@Composable
private fun TravelTipsCard(stageData: PregnancyStage?, symptoms: Set<Symptom>) {
    val tipSymptoms = symptoms.filter { it != Symptom.FINE }.take(2).ifEmpty { listOf(Symptom.FINE) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .border(width = 1.dp, color = NeutralBorder, shape = RoundedCornerShape(18.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "이 시기에 맞는 여행법", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextDark)
        }
        if (stageData != null) {
            Text(text = stageData.travelGuideTab.subMessage, fontSize = 13.sp, color = TextDark, lineHeight = 19.sp)
            if (stageData.travelGuideTab.badges.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    stageData.travelGuideTab.badges.take(3).forEach { badge ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(AccentGreen))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = badge, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = AccentGreenDark)
                        }
                    }
                }
            }
        }
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(NeutralBorder))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            tipSymptoms.forEach { symptom ->
                Row {
                    Text(text = "· ", fontSize = 13.sp, color = TextGray)
                    Text(text = travelTipFor(symptom), fontSize = 13.sp, color = TextGray, lineHeight = 19.sp)
                }
            }
        }
    }
}

/** 아빠 전용 체크리스트 카드. 증상/시기에 따라 항목이 늘어난다 */
@Composable
private fun DadChecklistCard(symptoms: Set<Symptom>, stage: KongiStage, restIntervalMin: Int) {
    val tips = buildList {
        add("산모수첩·신분증·담당 병원 번호 챙기기")
        add("안전벨트는 어깨끈은 가슴 사이로, 허리끈은 배 아래 골반에")
        add("물·간식은 아빠 가방에")
        add("${restIntervalMin}분마다 쉬어가요, 휴게 포인트를 같이 챙겨드렸어요")
        if (Symptom.NAUSEA in symptoms) add("차 안 냄새(방향제·음식)를 줄여주세요. 창문 환기도 도움이 돼요")
        if (Symptom.SWELLING in symptoms || Symptom.LEG_CRAMP in symptoms) add("쉴 때 다리를 올릴 수 있게 쿠션을 챙겨주세요")
        if (Symptom.FREQUENT_URINE in symptoms) add("화장실 위치를 먼저 확인해두면 아내분이 훨씬 편해요")
        if (stage == KongiStage.LATE || stage == KongiStage.FULL_TERM) add("가장 가까운 분만 병원 번호를 미리 저장해두세요")
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardBackgroundGray)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(text = "아빠는 이렇게 해주세요", style = AppTextStyles.body, fontWeight = FontWeight.Bold, color = TextDark)
        tips.forEach { tip -> Text(text = "· $tip", style = AppTextStyles.caption, color = TextGray) }
    }
}

/** MY 탭 "저장한 코스" 상세 화면([SavedCourseDetailScreen])에서도 그대로 재사용한다 */
@Composable
internal fun ResultInfoCard(
    iconRes: Int,
    title: String,
    subtitle: String,
    detail: String?,
    badge: Pair<String, Color>? = null,
    borderColor: Color? = null,
    iconTint: Color = TextDark,
    iconBg: Color = CardBackgroundGray
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .let { if (borderColor != null) it.border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(16.dp)) else it }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                colorFilter = ColorFilter.tint(iconTint),
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = title, style = AppTextStyles.caption, color = TextGray)
            Text(text = subtitle, style = AppTextStyles.body, fontWeight = FontWeight.Bold, color = TextDark)
            if (detail != null) {
                Text(text = detail, style = AppTextStyles.label, fontWeight = FontWeight.Normal, color = TextGray)
            }
        }
        if (badge != null) {
            val (badgeText, badgeColor) = badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(badgeColor.copy(alpha = 0.12f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(text = badgeText, style = AppTextStyles.label, fontWeight = FontWeight.Bold, color = badgeColor)
            }
        }
    }
}

/** "빠른 정보" 섹션의 2열 카드 하나 */
private fun quickInfoAccent(iconRes: Int): Pair<Color, Color> = when (iconRes) {
    R.drawable.ic_restroom -> Color(0xFF4A72B8) to Color(0xFFE8EEFA)
    R.drawable.ic_convenience -> Color(0xFFB4791F) to Color(0xFFFBF1DF)
    R.drawable.ic_pharmacy -> Color(0xFF7B61B0) to Color(0xFFEFE9F7)
    R.drawable.ic_route -> Color(0xFF2F8F82) to Color(0xFFE1F3F0)
    else -> TextDark to CardBackgroundGray
}

@Composable
private fun QuickInfoCard(iconRes: Int, title: String, subtitle: String, modifier: Modifier = Modifier) {
    val (iconTint, iconBg) = quickInfoAccent(iconRes)
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                colorFilter = ColorFilter.tint(iconTint),
                modifier = Modifier.size(16.dp)
            )
        }
        Text(text = title, style = AppTextStyles.caption, fontWeight = FontWeight.SemiBold, color = TextDark)
        Text(text = subtitle, style = AppTextStyles.label, color = TextGray)
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
internal fun SaveCourseSheet(
    defaultName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    // 이미 저장된 다른 코스들의 이름 — 여기 있는 이름으로는 저장을 막고 "이름이 중복돼요!" 안내를 보여준다
    existingNames: Set<String> = emptySet()
) {
    val sheetState = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetScope = rememberCoroutineScope()
    var name by remember { mutableStateOf(defaultName) }
    val trimmedExisting = remember(existingNames) { existingNames.map { it.trim() }.toSet() }
    val isDuplicate = name.trim().isNotEmpty() && name.trim() in trimmedExisting
    androidx.compose.material3.ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
            Text(text = "코스 이름을 지어주세요", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Spacer(modifier = Modifier.height(12.dp))
            TextField(
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(text = "예: 속초여행", fontSize = 14.sp, color = TextGray) },
                singleLine = true,
                isError = isDuplicate,
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = CardBackgroundGray,
                    focusedContainerColor = CardBackgroundGray,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    errorContainerColor = CardBackgroundGray,
                    cursorColor = AccentGreen
                )
            )
            if (isDuplicate) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = "이름이 중복돼요! 다른 이름을 입력해주세요", fontSize = 12.sp, color = ErrorRed)
            }
            Spacer(modifier = Modifier.height(16.dp))
            OptionRow(
                label = "저장",
                onClick = {
                    val finalName = name.ifBlank { defaultName }.ifBlank { "나의 코스" }
                    if (finalName.trim() !in trimmedExisting) {
                        sheetScope.launch {
                            sheetState.hide()
                        }.invokeOnCompletion {
                            if (!sheetState.isVisible) onConfirm(finalName)
                        }
                    }
                },
                emphasized = true
            )
        }
    }
}