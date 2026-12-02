package com.example.baby_trip_finall.ui.screen.home

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.annotation.DrawableRes
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import coil.compose.AsyncImage
import com.example.baby_trip_finall.R
import com.example.baby_trip_finall.data.air.AirQualityLevel
import com.example.baby_trip_finall.data.air.AirQualityRepository
import com.example.baby_trip_finall.data.tour.FavoritePlace
import com.example.baby_trip_finall.data.tour.FavoritesStore
import com.example.baby_trip_finall.data.tour.TourCategory
import com.example.baby_trip_finall.data.tour.TourPlace
import com.example.baby_trip_finall.data.tour.TourRepository
import com.example.baby_trip_finall.data.tour.distanceKm
import com.example.baby_trip_finall.data.weather.SkyCondition
import com.example.baby_trip_finall.data.weather.WeatherRepository
import com.example.baby_trip_finall.data.weather.WeatherSnapshot
import com.example.baby_trip_finall.ui.theme.AccentGreen
import com.example.baby_trip_finall.ui.theme.AccentGreenDark
import com.example.baby_trip_finall.ui.theme.AccentGreenSoft
import com.example.baby_trip_finall.ui.theme.CardBackgroundGray
import com.example.baby_trip_finall.ui.theme.CreamBackground
import com.example.baby_trip_finall.ui.theme.ErrorRed
import com.example.baby_trip_finall.ui.theme.KongiFontFamily
import com.example.baby_trip_finall.ui.theme.TextDark
import com.example.baby_trip_finall.ui.theme.TextGray
import kotlin.math.roundToInt
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.util.lerp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.util.lerp
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring

private val CardShadowColor = Color.Black.copy(alpha = 0.12f)
private val HeroTextShadow: Shadow? = null

// 화면 안의 모든 "토글/배지/칩"이 글자 크기·여백·간격을 통일해서 쓰는 공용 치수
private val ChipTextSize = 11.sp
private val ChipHorizontalPadding = 10.dp
private val ChipVerticalPadding = 5.dp
private val ChipSpacing = 6.dp

private object HomeWeatherCache {
    var location: Location? = null
    var regionLabel: String? = null
    var weather: WeatherSnapshot? = null
    var airQualityLevel: AirQualityLevel? = null
}

@Composable
fun HomeHeroContent(
    currentWeek: Int?,
    pregnancyDay: Int?,
    babyName: String?,
    dueDateMillis: Long?,
    isLoading: Boolean = false,
    onRegisterClick: () -> Unit,
    onSeeAllClick: (TourCategory, String) -> Unit,
    onPlaceClick: (TourCategory, RecommendedPlace) -> Unit,
    onNearbyPlaceClick: (TourPlace) -> Unit,
    // "이 시기에 맞는 추천 여행지" 자리에 들어간 콩알이 채팅 추천 진입 카드
    onOpenKongiChat: (String) -> Unit = {},
    onOpenWelfareBenefits: () -> Unit = {}
) {
    val context = LocalContext.current

    val heroHeight = LocalConfiguration.current.screenHeightDp.dp * 0.36f
    val heroHeightPx = with(LocalDensity.current) { heroHeight.toPx() }
    val scrollState = rememberScrollState()
    val isPastHero by remember { derivedStateOf { scrollState.value >= heroHeightPx } }
    DynamicStatusBarEffect(showOpaqueStatusBar = isPastHero)

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted -> hasLocationPermission = granted }
    LaunchedEffect(Unit) {
        if (!hasLocationPermission) permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    // 위치 아이콘을 탭하면 이 값을 올려서 GPS 조회를 다시 시도한다
    var relocateTrigger by remember { mutableIntStateOf(0) }
    var myLocation by remember { mutableStateOf(HomeWeatherCache.location) }
    var regionLabel by remember { mutableStateOf(HomeWeatherCache.regionLabel) }
    LaunchedEffect(hasLocationPermission, relocateTrigger) {
        // 이미 이번 세션에서 한 번 구해뒀으면(다른 탭 갔다 온 경우) 재조회 없이 그대로 쓴다
        if (relocateTrigger == 0 && HomeWeatherCache.location != null) return@LaunchedEffect
        if (!hasLocationPermission) return@LaunchedEffect
        val loc = fetchCurrentLocation(context)
        myLocation = loc
        regionLabel = loc?.let { geocodeLocationName(context, it) }
        HomeWeatherCache.location = loc
        HomeWeatherCache.regionLabel = regionLabel
    }
    // 위치를 아직 못 구했으면(권한 거부/GPS 꺼짐 등) 기본 지역으로 화면은 정상 동작하게 해둔다
    val effectiveRegion = regionLabel ?: REGION_GROUPS.first().let { "${it.province} ${it.cities.first()}" }
    val locationLabel = regionLabel ?: "위치 확인 중…"

    if (isLoading) {
        HeroLoadingState()
        return
    }

    if (currentWeek == null) {
        HeroEmptyState(locationLabel = locationLabel, onRegisterClick = onRegisterClick)
        return
    }

    val week = currentWeek.coerceIn(1, 40)
    val day = pregnancyDay?.coerceIn(0, 6) ?: 0
    val period = remember { currentDayPeriod() }

    // taegyotrip_stages.json에서 지금 주차가 속한 구간을 찾는다
    val stage = remember(week) { PregnancyStageRepository.stageForWeek(context, week) }
    val heroMessage = remember(stage, period) {
        stage?.heroMessages?.get(period) ?: "오늘도 편안한 하루 보내세요"
    }

    var airQualityLevel by remember(effectiveRegion) { mutableStateOf(HomeWeatherCache.airQualityLevel) }
    LaunchedEffect(effectiveRegion) {
        if (HomeWeatherCache.airQualityLevel != null && HomeWeatherCache.regionLabel == regionLabel) return@LaunchedEffect
        airQualityLevel = AirQualityRepository.getAirQualityLevel(effectiveRegion).getOrNull()
        HomeWeatherCache.airQualityLevel = airQualityLevel
    }

    var weather by remember { mutableStateOf(HomeWeatherCache.weather) }
    LaunchedEffect(myLocation) {
        val loc = myLocation ?: return@LaunchedEffect
        if (HomeWeatherCache.weather != null && HomeWeatherCache.location == loc) return@LaunchedEffect
        weather = WeatherRepository.getWeatherSnapshot(loc.latitude, loc.longitude).getOrNull()
        HomeWeatherCache.weather = weather
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(scrollState)
    ) {
        HeroSection(
            heroHeight = heroHeight,
            period = period,
            locationLabel = locationLabel,
            onLocationClick = { relocateTrigger++ },
            babyName = babyName?.takeIf { it.isNotBlank() } ?: "아기",
            week = week,
            day = day,
            dueDateMillis = dueDateMillis,
            message = heroMessage,
            weather = weather,
            airQualityLevel = airQualityLevel
        )

        Spacer(modifier = Modifier.height(12.dp))  // 🔧 4 → 12로 늘려서 콩알이 카드와 간격 맞춤
        StageTabCard(stage = stage)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp) // 🔧 14 → 8로 줄여서 캐러셀 폭과 맞춤
        ) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KongiChatEntryCard(
                    onClick = { onOpenKongiChat(effectiveRegion) },
                    modifier = Modifier.weight(1f)
                )
                WelfareBenefitsEntryCard(
                    onClick = onOpenWelfareBenefits,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))       // 🔧 28 → 16
        NearbySection(
            region = effectiveRegion,
            myLocation = myLocation,
            onPlaceClick = onNearbyPlaceClick,
            onSeeAllClick = onSeeAllClick
        )

        Spacer(modifier = Modifier.height(28.dp))
    }
}
private val STAGE_TAB_TINT_COLORS = listOf(
    Color(0xFFE6F1FB), // 여행 가이드 - 블루
    Color(0xFFFAEEDA),
    Color(0xFFFAECE7)  // 바디 케어 - 코랄로 변경
)
private val STAGE_TAB_ACCENT_COLORS = listOf(
    Color(0xFF185FA5), // 진한 블루
    Color(0xFF854F0B), // 진한 옐로(황토)
    Color(0xFF993C1D)  // 진한 코랄
)
private val STAGE_TAB_ICON_RES = listOf(
    R.drawable.plane_departure, R.drawable.lemon, R.drawable.run
)
private val STAGE_CARD_HEIGHT = 145.dp

@Composable
private fun StageTabCard(stage: PregnancyStage?, modifier: Modifier = Modifier) {
    val realCount = STAGE_TAB_LABELS.size
    val virtualPageCount = 1000
    val startPage = remember { (virtualPageCount / 2) - (virtualPageCount / 2 % realCount) }
    val pagerState = rememberPagerState(initialPage = startPage, pageCount = { virtualPageCount })

    LaunchedEffect(Unit) {
        try {
            kotlinx.coroutines.delay(400)
            pagerState.animateScrollBy(60f, animationSpec = tween(300))
            pagerState.animateScrollBy(-60f, animationSpec = tween(300))
        } finally {
            kotlinx.coroutines.withContext(kotlinx.coroutines.NonCancellable) {
                if (pagerState.currentPage != startPage || pagerState.currentPageOffsetFraction != 0f) {
                    pagerState.scrollToPage(startPage)
                }
            }
        }
    }

    HorizontalPager(
        state = pagerState,
        contentPadding = PaddingValues(horizontal = 14.dp),
        pageSpacing = 10.dp
    ) { virtualPage ->
        val page = virtualPage % realCount
        val pageOffset = ((pagerState.currentPage - virtualPage) + pagerState.currentPageOffsetFraction).let { kotlin.math.abs(it) }
        val scale = lerp(0.90f, 1f, 1f - pageOffset.coerceIn(0f, 1f))
        val alpha = lerp(0.5f, 1f, 1f - pageOffset.coerceIn(0f, 1f))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(STAGE_CARD_HEIGHT + 24.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    this.alpha = alpha
                }
                .shadow(elevation = 6.dp, shape = RoundedCornerShape(16.dp), ambientColor = CardShadowColor, spotColor = CardShadowColor)
                .clip(RoundedCornerShape(16.dp))
                .background(STAGE_TAB_TINT_COLORS[page]) // 🔧 틴트 컬러 복원
                .padding(18.dp)
        ) {
            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = STAGE_TAB_ICON_RES[page]),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(STAGE_TAB_ACCENT_COLORS[page]),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = STAGE_TAB_LABELS[page],
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = KongiFontFamily,
                        color = STAGE_TAB_ACCENT_COLORS[page]
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                if (stage == null) {
                    Text(text = "아직 준비되지 않은 정보예요. 곧 채워질 예정이에요!", fontSize = 13.sp, fontFamily = KongiFontFamily, color = TextGray)
                } else {
                    when (page) {
                        0 -> TravelGuideContent(stage.travelGuideTab)
                        1 -> NutritionContent(stage.nutritionTab)
                        else -> ConditionCareContent(stage.conditionCareTab)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                repeat(realCount) { index ->
                    val selected = pagerState.currentPage % realCount == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) STAGE_TAB_ACCENT_COLORS[page]
                                else STAGE_TAB_ACCENT_COLORS[page].copy(alpha = 0.25f)
                            )
                    )
                }
            }
        }
    }
}
private val ENTRY_CARD_HEIGHT = 132.dp

@Composable
private fun IconEntryCard(
    modifier: Modifier = Modifier,
    tintColor: Color,
    accentColor: Color,
    mascotRes: Int,
    mascotSize: Dp = 56.dp,
    subtitle: String,
    title: String,
    onClick: () -> Unit
) {
    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(ENTRY_CARD_HEIGHT)
                .shadow(
                    elevation = 10.dp,
                    shape = RoundedCornerShape(16.dp),
                    ambientColor = Color.Black.copy(alpha = 0.18f),
                    spotColor = Color.Black.copy(alpha = 0.18f)
                )
                .clip(RoundedCornerShape(16.dp))
                .background(tintColor) // 🔧 파라미터로 받은 색 사용
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick
                )
                .padding(16.dp)
        ) {
            Text(
                text = subtitle,
                fontSize = 11.sp,
                fontFamily = KongiFontFamily,
                fontWeight = FontWeight.SemiBold,
                color = accentColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = KongiFontFamily,
                color = TextDark,
                lineHeight = 18.sp
            )
        }

        Image(
            painter = painterResource(id = mascotRes),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-8).dp, y = 7.dp)
                .size(mascotSize)
        )
    }
}

@Composable
private fun KongiChatEntryCard(onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconEntryCard(
        modifier = modifier,
        tintColor = Color(0xFFF3F8EE), // 🔧 연한 그린
        accentColor = Color(0xFF3B6D11),
        mascotRes = R.drawable.main_search,
        subtitle = "내 컨디션 맞춤",
        title = "콩알이에게\n여행지 추천 받기",
        onClick = onClick
    )
}

@Composable
private fun WelfareBenefitsEntryCard(onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconEntryCard(
        modifier = modifier,
        tintColor = Color(0xFFFBF2F5), // 🔧 연한 핑크
        accentColor = Color(0xFF993556), // 🔧 진한 핑크(로즈)
        mascotRes = R.drawable.main_box,
        mascotSize = 44.dp,
        subtitle = "우리 지역 혜택은?",
        title = "임신·출산\n지원 혜택 보러가기",
        onClick = onClick
    )
}

@Composable
internal fun DynamicStatusBarEffect(showOpaqueStatusBar: Boolean, useDarkIcons: Boolean = showOpaqueStatusBar) {
    val view = LocalView.current
    if (view.isInEditMode) return
    val activity = view.context as? Activity ?: return
    val window = activity.window

    DisposableEffect(Unit) {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        onDispose {
            WindowCompat.setDecorFitsSystemWindows(window, true)
            window.statusBarColor = android.graphics.Color.WHITE
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = true
        }
    }

    LaunchedEffect(showOpaqueStatusBar, useDarkIcons) {
        window.statusBarColor = if (showOpaqueStatusBar) android.graphics.Color.WHITE else android.graphics.Color.TRANSPARENT
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = useDarkIcons
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = KongiFontFamily,
        color = TextDark
    )
}

/** 섹션 제목 + 우측 "전체보기" 링크 */
@Composable
private fun SectionHeader(title: String, onSeeAllClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        SectionTitle(title)
        Text(
            text = "전체보기 ›",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = AccentGreen,
            fontFamily = KongiFontFamily,
            modifier = Modifier.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onSeeAllClick
            )
        )
    }
}

val DayPeriod.isLight: Boolean
    get() = when (this) {
        DayPeriod.MORNING, DayPeriod.AFTERNOON ->  true
        DayPeriod.SUNSET, DayPeriod.NIGHT -> true
    }

@Composable
private fun HeroSection(
    heroHeight: Dp,
    period: DayPeriod,
    locationLabel: String,
    onLocationClick: () -> Unit,
    babyName: String,
    week: Int,
    day: Int,
    dueDateMillis: Long?,
    message: String,
    weather: WeatherSnapshot?,
    airQualityLevel: AirQualityLevel?
) {
    // 콩이 캐릭터도 주수에 맞는 배 크기로 보여준다
    val imageStage = remember(week) { imageStageForWeek(week) }
    val kongiRes = remember(imageStage) { layingKongiRes(imageStage) }
    val kongiContentRatio = 0.78f
    val kongiVisualHeight = (heroHeight * 0.20f).coerceIn(110.dp, 180.dp)
    val kongiBoxSize = kongiVisualHeight / kongiContentRatio
    val dDay = remember(dueDateMillis) {
        dueDateMillis?.let { due ->
            val msPerDay = 24L * 60 * 60 * 1000
            ((due - System.currentTimeMillis()) / msPerDay).toInt()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF3A9E6F))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onLocationClick
                )
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_map_pin),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(Color.White),
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = locationLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = KongiFontFamily,
                    color = Color.White,
                    style = TextStyle(shadow = HeroTextShadow)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "${babyName}와 만난지 ${week}주 ${day}일차",
                    fontSize = 22.sp,
                    letterSpacing = 0.5.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = KongiFontFamily,
                    color = Color.White,
                    style = TextStyle(shadow = HeroTextShadow)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            WeatherBadgeRow(weather = weather, airQualityLevel = airQualityLevel, period = period)
            Spacer(modifier = Modifier.height(14.dp))

            val progress = (week.coerceIn(1, 40) / 40f).coerceIn(0f, 1f)
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color.White.copy(alpha = 0.25f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color.White)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "출산까지 ${(progress * 100).roundToInt()}% 왔어요!",
                    fontSize = 11.sp,
                    fontFamily = KongiFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(alpha = 0.85f)
                )
            } // 진행률 Column 닫기
        } // 바깥 Column 닫기 (🔧 이게 빠져 있었음)
    } // Box 닫기
}

/** [imageStageForWeek]가 돌려주는 1~9 단계 번호 → img_laying_N 리소스 */
@DrawableRes
private fun layingKongiRes(stage: Int): Int = when (stage) {
    1 -> R.drawable.img_laying_1
    2 -> R.drawable.img_laying_2
    3 -> R.drawable.img_laying_3
    4 -> R.drawable.img_laying_4
    5 -> R.drawable.img_laying_5
    6 -> R.drawable.img_laying_6
    7 -> R.drawable.img_laying_7
    8 -> R.drawable.img_laying_8
    else -> R.drawable.img_laying_9
}

/** 히어로 문구는 JSON에 통짜 문장으로 들어있어서 그냥 놔두면 화면 폭에 맞춰 아무 데서나 잘려 줄바꿈된다 */
private fun prettyLineBreak(text: String): String =
    text.replace(Regex("(?<=[,?])\\s+"), "\n")

/** 날씨(기온·하늘상태) + 추천 문구를 한 줄로, 미세먼지를 그 아래 한 줄로 보여준다 */
@Composable
private fun WeatherBadgeRow(
    weather: WeatherSnapshot?,
    airQualityLevel: AirQualityLevel?,
    period: DayPeriod
) {
    val context = LocalContext.current
    val airLabel = remember(context, airQualityLevel) {
        airQualityLevel?.let { com.example.baby_trip_finall.data.air.AirQualityBriefingRepository.briefingFor(context, it)?.label }
    }
    val suggestion = remember(weather, airQualityLevel) { deriveWeatherSuggestion(weather, airQualityLevel) }
    val skyLine = weather?.let { w -> listOfNotNull(w.sky?.label, w.tempC?.let { "${it}°" }).joinToString(" ") }?.takeIf { it.isNotBlank() }
    val skyIcon = weather?.sky?.let { skyIconRes(it, period) }

    // 🔧 날씨/미세먼지 문구를 전부 한 리스트에 모아서 동일한 " · "로 join — 간격이 다 똑같아짐
    val allParts = listOfNotNull(
        skyLine,
        suggestion,
        airLabel?.let { "미세먼지 $it" }
    )

    if (allParts.isEmpty()) return

    val combinedText = allParts.joinToString(" · ")

    Row(verticalAlignment = Alignment.CenterVertically) {
        if (skyIcon != null) {
            Image(painter = painterResource(id = skyIcon), contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(5.dp))
        }
        Text(
            text = combinedText,
            fontSize = ChipTextSize,
            fontWeight = FontWeight.SemiBold,
            fontFamily = KongiFontFamily,
            color = Color.White,
            style = TextStyle(shadow = HeroTextShadow),
            maxLines = 1,
            softWrap = false
        )
    }
}

/** 하늘상태 → 사용자가 drawable에 직접 넣어둔 날씨 아이콘 */
@DrawableRes
private fun skyIconRes(sky: SkyCondition, period: DayPeriod): Int = when (sky) {
    SkyCondition.CLEAR -> if (period.isLight) R.drawable.whiite_sunny else R.drawable.sunny
    SkyCondition.PARTLY_CLOUDY -> if (period.isLight) R.drawable.whiite_sun_cloude else R.drawable.sunny_cloudy
    SkyCondition.CLOUDY -> if (period.isLight) R.drawable.whiite_cloudy else R.drawable.cloudy
    SkyCondition.RAIN, SkyCondition.SHOWER -> if (period.isLight) R.drawable.whiite_rainny else R.drawable.rainy
    SkyCondition.SNOW, SkyCondition.RAIN_SNOW -> if (period.isLight) R.drawable.whiite_snowy else R.drawable.snowy
}

/** 대기질 등급 → 사용자가 drawable에 직접 넣어둔 미세먼지 아이콘 */
@DrawableRes
private fun airQualityIconRes(level: AirQualityLevel): Int = when (level) {
    AirQualityLevel.GOOD -> R.drawable.very_good
    AirQualityLevel.MODERATE -> R.drawable.good
    AirQualityLevel.BAD -> R.drawable.bad
    AirQualityLevel.VERY_BAD -> R.drawable.very_bad
}

/** 날씨/미세먼지를 종합해서 지금 산책이 좋을지 */
private fun deriveWeatherSuggestion(weather: WeatherSnapshot?, airQualityLevel: AirQualityLevel?): String? {
    return when {
        weather?.needsUmbrella == true -> {
            val hint = weather.rainTimeHint
            if (hint != null) "$hint 우산 챙기세요" else "우산을 챙기세요"
        }
        airQualityLevel == AirQualityLevel.VERY_BAD -> "오늘은 실내가 좋아요"
        airQualityLevel == AirQualityLevel.BAD -> "마스크 챙기세요"
        weather?.tempC != null && (weather.tempC >= 33 || weather.tempC <= -5) -> "오늘은 실내가 좋아요"
        weather != null || airQualityLevel != null -> "산책하기 좋은 날"
        else -> null
    }
}

private val STAGE_TAB_LABELS = listOf("여행 가이드", "영양·철분", "바디 케어")

@Composable
private fun TravelGuideContent(tab: TravelGuideTab) {
    Column {
        val phaseLabel = tab.phaseLabel.removeSuffix("시기").trimEnd()
        Text(
            text = "$phaseLabel 시기예요",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = KongiFontFamily,
            color = TextDark
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = tab.subMessage, fontSize = 13.sp, lineHeight = 19.sp, fontFamily = KongiFontFamily, color = TextDark.copy(alpha = 1f))
    }
}

@Composable
private fun NutritionContent(tab: NutritionTab) {
    Column {
        Text(text = tab.title, fontSize = 17.sp, fontWeight = FontWeight.Bold, fontFamily = KongiFontFamily, color = TextDark)
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = tab.description, fontSize = 13.sp, lineHeight = 19.sp, fontFamily = KongiFontFamily,  color = TextDark.copy(alpha = 1f))
    }
}

@Composable
private fun ConditionCareContent(tab: ConditionCareTab) {
    Column {
        Text(text = tab.title, fontSize = 17.sp, fontWeight = FontWeight.Bold, fontFamily = KongiFontFamily, color = TextDark)
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = tab.description, fontSize = 13.sp, lineHeight = 19.sp, fontFamily = KongiFontFamily,  color = TextDark.copy(alpha = 1f))
    }
}

/** 여행 가이드의 조건 뱃지, 영양·철분의 음식 태그가 공용으로 쓰는 초록 필 칩 */
@Composable
private fun FilledTag(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(AccentGreenSoft)
            .padding(horizontal = ChipHorizontalPadding, vertical = ChipVerticalPadding)
    ) {
        Text(text = text, fontSize = ChipTextSize, fontWeight = FontWeight.SemiBold, color = AccentGreenDark, maxLines = 1, softWrap = false)
    }
}

/** "내 주변 맞춤 힐링 & 나들이" 필터 */
internal enum class NearbyFilter(val label: String) {
    LIGHT_WALK("가벼운 산책"),
    FOOD_CAFE("맛집·카페"),
    DAY_TRIP("근교 여행지"),
    CULTURE("문화시설")
}

/** "전체보기"를 눌렀을 때 어느 카테고리 둘러보기 탭으로 보낼지 */
internal fun NearbyFilter.toBrowseCategory(): TourCategory = when (this) {
    NearbyFilter.LIGHT_WALK, NearbyFilter.DAY_TRIP -> TourCategory.ATTRACTION
    NearbyFilter.FOOD_CAFE -> TourCategory.FOOD
    NearbyFilter.CULTURE -> TourCategory.CULTURE
}

@Composable
private fun NearbySection(
    region: String,
    myLocation: Location?,
    onPlaceClick: (TourPlace) -> Unit,
    onSeeAllClick: (TourCategory, String) -> Unit
) {
    var selectedFilter by remember { mutableStateOf(NearbyFilter.LIGHT_WALK) }

    Column(modifier = Modifier.padding(horizontal = 14.dp)) {
        SectionHeader(
            title = "내 주변, 이런 곳은 어때요?",
            // "전체보기"는 항상 이 섹션과 같은 기준인 GPS 지역으로 열려야 한다
            onSeeAllClick = { onSeeAllClick(selectedFilter.toBrowseCategory(), region) }
        )
    }
    Spacer(modifier = Modifier.height(12.dp))

    LazyRow(
        contentPadding = PaddingValues(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(ChipSpacing)
    ) {
        items(NearbyFilter.entries.toList()) { filter ->
            val selected = filter == selectedFilter
            // 주차별 맞춤케어 카드의 토글과 같은 톤으로 맞췄다
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (selected) AccentGreen else Color.White)
                    .border(
                        width = 1.dp,
                        color = if (selected) AccentGreen else Color(0xFFE0E0DA),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { selectedFilter = filter }
                    )
                    .padding(horizontal = ChipHorizontalPadding, vertical = ChipVerticalPadding)
            ) {
                Text(
                    text = filter.label,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = KongiFontFamily,
                    color = if (selected) Color.White else TextDark,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    var isLoading by remember(region, selectedFilter) { mutableStateOf(true) }
    var places by remember(region, selectedFilter) { mutableStateOf<List<TourPlace>>(emptyList()) }
    LaunchedEffect(region, selectedFilter, myLocation) {
        isLoading = true
        places = fetchNearbyPlaces(region, selectedFilter, myLocation)
        isLoading = false
    }

    if (isLoading) {
        Box(modifier = Modifier.fillMaxWidth().height(140.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = AccentGreen, modifier = Modifier.size(28.dp))
        }
    } else if (places.isEmpty()) {
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp)) {
            Text(text = "이 근처에서는 아직 정보를 찾지 못했어요", fontSize = 13.sp, color = TextGray)
        }
    } else {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(places, key = { it.id }) { place ->
                NearbyPlaceCard(place, myLocation, selectedFilter.toBrowseCategory()) { onPlaceClick(place) }
            }
        }
    }
}

internal suspend fun fetchNearbyPlaces(region: String, filter: NearbyFilter, myLocation: Location?): List<TourPlace> {
    val rawPlaces = when (filter) {
        NearbyFilter.FOOD_CAFE ->
            TourRepository.getPlaces(region, TourCategory.FOOD).getOrDefault(emptyList()) +
                    TourRepository.getPlaces(region, TourCategory.CAFE).getOrDefault(emptyList())
        NearbyFilter.LIGHT_WALK, NearbyFilter.DAY_TRIP ->
            TourRepository.getPlaces(region, TourCategory.ATTRACTION).getOrDefault(emptyList())
        NearbyFilter.CULTURE ->
            TourRepository.getPlaces(region, TourCategory.CULTURE).getOrDefault(emptyList())
    }
    val withCoords = rawPlaces.filter { it.latitude != null && it.longitude != null }
    val sorted = if (myLocation != null) {
        withCoords.sortedBy { distanceKm(myLocation.latitude, myLocation.longitude, it.latitude!!, it.longitude!!) }
    } else {
        withCoords
    }
    val ordered = if (filter == NearbyFilter.DAY_TRIP) sorted.asReversed() else sorted
    return ordered.take(10)
}

/** "이 시기에 맞는 추천 여행지" 큰 카드용 */
private suspend fun fetchNearbyRecommendedDestinations(region: String, myLocation: Location?): List<RecommendedPlace> {
    val places = TourRepository.getPlaces(region, TourCategory.ATTRACTION).getOrDefault(emptyList())
        .filter { it.imageUrl != null && it.latitude != null && it.longitude != null }
    val sorted = if (myLocation != null) {
        places.sortedBy { distanceKm(myLocation.latitude, myLocation.longitude, it.latitude!!, it.longitude!!) }
    } else {
        places
    }
    return sorted.take(6).map { place ->
        RecommendedPlace(
            title = place.title,
            description = place.address.ifBlank { "내 주변 추천 여행지예요" },
            infoLabel = "관광명소",
            regionLabel = shortAddress(place.address),
            imageUrl = place.imageUrl!!,
            latitude = place.latitude!!,
            longitude = place.longitude!!,
            contentId = place.id,
            contentTypeId = place.contentTypeId
        )
    }
}

@Composable
internal fun NearbyPlaceCard(
    place: TourPlace,
    myLocation: Location?,
    category: TourCategory,
    modifier: Modifier = Modifier.width(240.dp).height(160.dp),
    showFavorite: Boolean = true,
    onClick: () -> Unit
) {
    val distanceLabel = remember(place, myLocation) {
        if (myLocation == null || place.latitude == null || place.longitude == null) {
            null
        } else {
            "내 위치에서 " + formatDistanceKm(distanceKm(myLocation.latitude, myLocation.longitude, place.latitude, place.longitude))
        }
    }

    Box(
        modifier = modifier
            .shadow(elevation = 6.dp, shape = RoundedCornerShape(12.dp), ambientColor = CardShadowColor, spotColor = CardShadowColor)
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    ) {
        if (place.imageUrl != null) {
            AsyncImage(
                model = place.imageUrl,
                contentDescription = place.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            val (placeholderIconRes, placeholderTint) = categoryPlaceholderStyleForContentType(place.contentTypeId, place.subCategory)
            Box(
                modifier = Modifier.fillMaxSize().background(placeholderTint.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = placeholderIconRes),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(placeholderTint),
                    modifier = Modifier.size(36.dp)
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.15f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.85f)
                        ),
                        startY = 0f,
                        endY = Float.POSITIVE_INFINITY
                    )
                )
        )
        if (showFavorite) {
            SaveHeartButton(
                place = FavoritePlace(
                    id = place.id,
                    contentTypeId = place.contentTypeId,
                    title = place.title,
                    address = place.address,
                    imageUrl = place.imageUrl,
                    latitude = place.latitude,
                    longitude = place.longitude,
                    sourceType = category.name
                ),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(14.dp)
        ) {
            Text(
                text = place.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = KongiFontFamily,
                color = Color.White,
                style = TextStyle(shadow = Shadow(color = Color.Black.copy(alpha = 0.5f), offset = Offset(0f, 1f), blurRadius = 4f)),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = shortAddress(place.address), fontSize = 11.sp, fontFamily = KongiFontFamily, color = Color.White.copy(alpha = 0.9f))
            if (distanceLabel != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = distanceLabel, fontSize = 11.sp, fontFamily = KongiFontFamily, color = Color.White.copy(alpha = 0.85f))
            }
        }
    }
}

/** 하트를 눌러 장소를 저장/해제한다 */
@Composable
private fun SaveHeartButton(place: FavoritePlace, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var saved by remember(place.id) { mutableStateOf(FavoritesStore.isFavorite(context, place.id)) }
    Box(
        modifier = modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.9f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { saved = FavoritesStore.toggle(context, place) }
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = if (saved) R.drawable.ic_fill_heart else R.drawable.ic_heart),
            contentDescription = if (saved) "저장 취소" else "저장하기",
            colorFilter = ColorFilter.tint(if (saved) ErrorRed else TextGray),
            modifier = Modifier.size(15.dp)
        )
    }
}

/** 전체 도로명주소 대신 "시/도 + 시/군/구"까지만 짧게 잘라서 보여준다(예: "경기도 평택시") */
private fun shortAddress(address: String): String =
    address.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.take(2).joinToString(" ")

private fun formatDistanceKm(km: Double): String =
    if (km < 1.0) "${(km * 1000).roundToInt()}m" else "${(km * 10).roundToInt() / 10.0}km"

/** 추천 여행지 큰 이미지 카드 */
@Composable
private fun RecommendedPlaceRow(places: List<RecommendedPlace>, myLocation: Location?, onCardClick: (RecommendedPlace) -> Unit) {
    if (places.isEmpty()) return
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(places) { place -> RecommendedPlaceCard(place, myLocation) { onCardClick(place) } }
    }
}

@Composable
private fun RecommendedPlaceCard(place: RecommendedPlace, myLocation: Location?, onClick: () -> Unit) {
    val distanceText = remember(place, myLocation) {
        if (myLocation == null) {
            null
        } else {
            val km = distanceKm(myLocation.latitude, myLocation.longitude, place.latitude, place.longitude)
            "내 위치에서 ${formatDistanceKm(km)}"
        }
    }

    Box(
        modifier = Modifier
            .width(280.dp)
            .height(190.dp)
            .shadow(elevation = 3.dp, shape = RoundedCornerShape(12.dp), ambientColor = CardShadowColor, spotColor = CardShadowColor)
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    ) {
        AsyncImage(
            model = place.imageUrl,
            contentDescription = place.title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f)),
                        startY = 0f,
                        endY = Float.POSITIVE_INFINITY
                    )
                )
        )
        SaveHeartButton(
            place = FavoritePlace(
                id = place.contentId,
                contentTypeId = place.contentTypeId,
                title = place.title,
                address = place.regionLabel,
                imageUrl = place.imageUrl,
                latitude = place.latitude,
                longitude = place.longitude,
                // "이 시기에 맞는 추천 여행지"는 항상 관광명소(ATTRACTION) 기준으로 뽑는다
                sourceType = TourCategory.ATTRACTION.name
            ),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        ) {
            Text(
                text = place.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = KongiFontFamily,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = place.description, fontSize = 12.sp, lineHeight = 17.sp, fontFamily = KongiFontFamily, color = Color.White.copy(alpha = 0.9f))
            Spacer(modifier = Modifier.height(8.dp))
            if (distanceText != null) {
                Text(text = distanceText, fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                Spacer(modifier = Modifier.height(2.dp))
            }
            Text(text = "클릭해서 바로가기 ›", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
    }
}

@Composable
private fun HeroEmptyState(locationLabel: String, onRegisterClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .statusBarsPadding()
    ) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painter = painterResource(id = R.drawable.location), contentDescription = null, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = locationLabel, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
        }

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                Image(painter = painterResource(id = R.drawable.img_splash), contentDescription = null, modifier = Modifier.size(140.dp))
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "출산예정일을 등록하면\n임신 주차에 맞는 정보를 보여드려요",
                    fontSize = 14.sp,
                    color = TextGray,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "출산예정일 등록하러 가기",
                    color = AccentGreen,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onRegisterClick
                    )
                )
            }
        }
    }
}

@Composable
private fun HeroLoadingState() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .statusBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(painter = painterResource(id = R.drawable.img_loding), contentDescription = null, modifier = Modifier.size(140.dp))
            Spacer(modifier = Modifier.height(14.dp))
            AnimatedWaitingText()
        }
    }
}

/** "잠시만 기다려주세요" 뒤에 붙는 점(...)이 0~3개를 오가며 반복되는 대기 문구 */
@Composable
private fun AnimatedWaitingText() {
    var dotCount by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(450L)
            dotCount = (dotCount + 1) % 4
        }
    }
    Text(text = "잠시만 기다려주세요" + ".".repeat(dotCount), fontSize = 14.sp, color = TextGray)
}