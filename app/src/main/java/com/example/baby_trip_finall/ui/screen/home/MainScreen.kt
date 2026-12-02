package com.example.baby_trip_finall.ui.screen.home

import android.Manifest
import android.annotation.SuppressLint
import androidx.compose.foundation.border
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Looper
import android.util.Log
import com.example.baby_trip_finall.ui.theme.KongiFontFamily

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.draw.alpha
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Navigation
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.baby_trip_finall.R
import com.example.baby_trip_finall.data.tour.AccessibilityFilter
import com.example.baby_trip_finall.data.tour.BarrierFreeItem
import com.example.baby_trip_finall.data.tour.FavoritePlace
import com.example.baby_trip_finall.data.tour.FavoritesStore
import com.example.baby_trip_finall.data.tour.TourCategory
import com.example.baby_trip_finall.data.tour.TourPlace
import com.example.baby_trip_finall.data.tour.TourPlaceDetail
import com.example.baby_trip_finall.data.tour.TourRepository
import com.example.baby_trip_finall.data.tour.RestroomRepository
import com.example.baby_trip_finall.data.tour.businessHoursStatus
import com.example.baby_trip_finall.data.tour.distanceKm
import com.example.baby_trip_finall.data.tour.oneLineSummary
import com.example.baby_trip_finall.data.tour.placeholderEmojiFor
import com.example.baby_trip_finall.data.tour.toTourPlace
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
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.PI
import kotlin.math.roundToInt

private val CATEGORY_TABS = listOf("이시기엔", "관광명소", "맛집·카페", "숙소")

private enum class BottomTab(
    val route: String,
    val label: String,
    @DrawableRes val selectedIcon: Int,
    @DrawableRes val unselectedIcon: Int
) {
    HOME("home_tab", "홈", R.drawable.icon_select_home, R.drawable.icon_not_select_home),
    MAP("map_tab", "지도", R.drawable.icon_select_map, R.drawable.icon_not_select_map),
    SAVED("saved_tab", "저장", R.drawable.icon_select_save, R.drawable.icon_not_select_save),
    MY("my_tab", "MY", R.drawable.icon_select_user, R.drawable.icon_not_select_user)
}

private const val PLACE_DETAIL_ROUTE = "place_detail/{contentId}/{contentTypeId}"
private fun placeDetailRoute(contentId: String, contentTypeId: String) = "place_detail/$contentId/$contentTypeId"
private const val CATEGORY_BROWSE_ROUTE = "category_browse/{initialCategory}?query={query}&region={region}&addToTrip={addToTrip}"
private fun categoryBrowseRoute(category: TourCategory, query: String = "", region: String? = null, addToTripMode: Boolean = false) =
    "category_browse/${category.name}?query=${java.net.URLEncoder.encode(query, "UTF-8")}" +
            "&region=${java.net.URLEncoder.encode(region.orEmpty(), "UTF-8")}" +
            "&addToTrip=${if (addToTripMode) "1" else "0"}"
private const val RESTROOM_LIST_ROUTE = "restroom_list/{region}"
private fun restroomListRoute(region: String) = "restroom_list/${java.net.URLEncoder.encode(region, "UTF-8")}"
private const val KONGI_CHAT_ROUTE = "kongi_chat?region={region}"
private fun kongiChatRoute(region: String) = "kongi_chat?region=${java.net.URLEncoder.encode(region, "UTF-8")}"
private const val SAVED_COURSE_ROUTE = "saved_course/{courseId}"
private fun savedCourseRoute(courseId: String) = "saved_course/${java.net.URLEncoder.encode(courseId, "UTF-8")}"
private const val MAP_COURSE_ROUTE = "map_course/{courseId}"
private fun mapCourseRoute(courseId: String) = "map_course/${java.net.URLEncoder.encode(courseId, "UTF-8")}"
// SavedCourseStore에 진짜로 저장되기 전
private const val DRAFT_COURSE_ID = "draft"
private object ExhibitionMarkerCache {
    var markers: List<ExhibitionMapMarker>? = null
}

private object MapCameraCache {
    var initialized: Boolean = false
    var latitude: Double? = null
    var longitude: Double? = null
    var locationLabel: String? = null
    var visibleRegionLabel: String? = null
    var searchRegion: String? = null
    var cameraCenter: Pair<Double, Double>? = null
    var searchCenter: Pair<Double, Double>? = null
    var mapZoomLevel: Int? = null
}
private const val TabTransitionMs = 260

private fun AnimatedContentTransitionScope<NavBackStackEntry>.involvesMapTab(): Boolean {
    fun isMapLike(route: String?) = route == BottomTab.MAP.route || route == MAP_COURSE_ROUTE
    return isMapLike(initialState.destination.route) || isMapLike(targetState.destination.route)
}

@Composable
fun MainScreen(
    userLabel: String,
    currentWeek: Int?,
    pregnancyDay: Int? = null,
    babyName: String? = null,
    guardianRole: String? = null,
    dueDateMillis: Long? = null,
    isPreparing: Boolean = false,
    // 로그인 직후 태아 정보를 아직 못 불러왔을 때만 true
    isPregnancyInfoLoading: Boolean = false,
    onViewPregnancyInfo: () -> Unit,
    onLogout: () -> Unit
) {
    val bottomNavController = rememberNavController()
    val backStackEntry by bottomNavController.currentBackStackEntryAsState()
    // 장소 상세/카테고리 둘러보기 화면은 참고 화면처럼 하단바 없이 꽉 채워서 보여준다
    val currentRoute = backStackEntry?.destination?.route
    // 지도 탭은 참고 화면처럼 하단바 없이 전체화면 지도 + 자체 뒤로가기 버튼으로 보여준다
    val showBottomBar = currentRoute != PLACE_DETAIL_ROUTE &&
            currentRoute != CATEGORY_BROWSE_ROUTE &&
            currentRoute != RESTROOM_LIST_ROUTE &&
            currentRoute != KONGI_CHAT_ROUTE &&
            currentRoute != SAVED_COURSE_ROUTE &&
            currentRoute != MAP_COURSE_ROUTE &&
            currentRoute != WELFARE_BENEFITS_ROUTE &&
            currentRoute != BottomTab.MAP.route

    Scaffold(
        containerColor = AppBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = { if (showBottomBar) MainBottomNavigationBar(bottomNavController) }
    ) { innerPadding ->
        val layoutDirection = LocalLayoutDirection.current
        NavHost(
            navController = bottomNavController,
            startDestination = BottomTab.HOME.route,
            modifier = Modifier
                .padding(
                    start = innerPadding.calculateStartPadding(layoutDirection),
                    top = innerPadding.calculateTopPadding(),
                    end = innerPadding.calculateEndPadding(layoutDirection),
                    bottom = innerPadding.calculateBottomPadding()
                )
                .fillMaxSize(),
            enterTransition = { if (involvesMapTab()) EnterTransition.None else fadeIn(animationSpec = tween(TabTransitionMs)) },
            exitTransition = { if (involvesMapTab()) ExitTransition.None else fadeOut(animationSpec = tween(TabTransitionMs)) },
            popEnterTransition = { if (involvesMapTab()) EnterTransition.None else fadeIn(animationSpec = tween(TabTransitionMs)) },
            popExitTransition = { if (involvesMapTab()) ExitTransition.None else fadeOut(animationSpec = tween(TabTransitionMs)) }
        ) {
            composable(BottomTab.HOME.route) {
                HomeTabContent(
                    currentWeek = currentWeek,
                    pregnancyDay = pregnancyDay,
                    babyName = babyName,
                    dueDateMillis = dueDateMillis,
                    isLoading = isPregnancyInfoLoading,
                    onRegisterClick = onViewPregnancyInfo,
                    onSeeAllClick = { category, region -> bottomNavController.navigate(categoryBrowseRoute(category, region = region)) },
                    onPlaceClick = { category, place ->
                        bottomNavController.navigate(categoryBrowseRoute(category))
                        bottomNavController.navigate(placeDetailRoute(place.contentId, place.contentTypeId))
                    },
                    onNearbyPlaceClick = { place ->
                        bottomNavController.navigate(placeDetailRoute(place.id, place.contentTypeId))
                    },
                    onOpenKongiChat = { region -> bottomNavController.navigate(kongiChatRoute(region)) },
                    onOpenWelfareBenefits = { bottomNavController.navigate(WELFARE_BENEFITS_ROUTE) }
                )
            }
            composable(
                route = KONGI_CHAT_ROUTE,
                arguments = listOf(navArgument("region") { type = NavType.StringType; defaultValue = "" })
            ) { entry ->
                val region = entry.arguments?.getString("region")
                    ?.let { java.net.URLDecoder.decode(it, "UTF-8") }
                    .orEmpty()
                KongiChatScreen(
                    region = region.ifBlank { REGION_GROUPS.first().let { "${it.province} ${it.cities.first()}" } },
                    currentWeek = currentWeek,
                    pregnancyDay = pregnancyDay,
                    babyName = babyName,
                    guardianRole = guardianRole,
                    onBack = { bottomNavController.popBackStack() },
                    onPlaceClick = { place ->
                        bottomNavController.navigate(placeDetailRoute(place.id, place.contentTypeId))
                    },
                    onBrowseMore = { browseRegion ->
                        bottomNavController.navigate(categoryBrowseRoute(TourCategory.FOOD, region = browseRegion, addToTripMode = true))
                    },
                    onViewDraftOnMap = { savedCourseId ->
                        bottomNavController.navigate(mapCourseRoute(savedCourseId ?: DRAFT_COURSE_ID))
                    }
                )
            }
            composable(BottomTab.MAP.route) {
                MapTabContent(
                    onPlaceClick = { place ->
                        bottomNavController.navigate(placeDetailRoute(place.id, place.contentTypeId))
                    },
                    onBackClick = {
                        val backTarget = if (com.example.baby_trip_finall.data.tour.MapFocusHolder.cameFromSaved) {
                            com.example.baby_trip_finall.data.tour.MapFocusHolder.cameFromSaved = false
                            BottomTab.SAVED.route
                        } else {
                            BottomTab.HOME.route
                        }
                        bottomNavController.navigate(backTarget) {
                            popUpTo(bottomNavController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenCollectionClick = { region ->
                        bottomNavController.navigate(categoryBrowseRoute(TourCategory.ATTRACTION, region = region))
                    }
                )
            }
            composable(BottomTab.SAVED.route) {
                SavedPlacesScreen(
                    onPlaceClick = { place ->
                        bottomNavController.navigate(placeDetailRoute(place.id, place.contentTypeId))
                    },
                    onShowOnMap = { place ->
                        val lat = place.latitude
                        val lon = place.longitude
                        if (lat != null && lon != null) {
                            com.example.baby_trip_finall.data.tour.MapFocusHolder.request(
                                id = place.id,
                                contentTypeId = place.contentTypeId,
                                title = place.title,
                                address = place.address,
                                imageUrl = place.imageUrl,
                                latitude = lat,
                                longitude = lon,
                                fromSaved = true
                            )
                            bottomNavController.navigate(BottomTab.MAP.route) {
                                popUpTo(bottomNavController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    onCourseClick = { course -> bottomNavController.navigate(savedCourseRoute(course.id)) }
                )
            }
            composable(BottomTab.MY.route) {
                HomeScreen(
                    userLabel = userLabel,
                    currentWeek = currentWeek,
                    babyName = babyName,
                    guardianRole = guardianRole,
                    dueDateMillis = dueDateMillis,
                    isPreparing = isPreparing,
                    onEditInfo = onViewPregnancyInfo,
                    onOpenWelfareBenefits = { bottomNavController.navigate(WELFARE_BENEFITS_ROUTE) },
                    onOpenDataSources = { bottomNavController.navigate(DATA_SOURCE_ROUTE) },
                    onLogout = onLogout
                )
            }
            composable(WELFARE_BENEFITS_ROUTE) {
                WelfareBenefitsScreen(onBack = { bottomNavController.popBackStack() })
            }
            composable(DATA_SOURCE_ROUTE) {
                DataSourceScreen(onBack = { bottomNavController.popBackStack() })
            }
            composable(
                route = SAVED_COURSE_ROUTE,
                arguments = listOf(navArgument("courseId") { type = NavType.StringType })
            ) { entry ->
                SavedCourseDetailScreen(
                    courseId = entry.arguments?.getString("courseId").orEmpty(),
                    onBack = { bottomNavController.popBackStack() },
                    onViewOnMap = { courseId -> bottomNavController.navigate(mapCourseRoute(courseId)) }
                )
            }
            composable(
                route = MAP_COURSE_ROUTE,
                arguments = listOf(navArgument("courseId") { type = NavType.StringType })
            ) { entry ->
                MapTabContent(
                    onPlaceClick = { place ->
                        bottomNavController.navigate(placeDetailRoute(place.id, place.contentTypeId))
                    },
                    onBackClick = { bottomNavController.popBackStack() },
                    onBackToHome = {
                        bottomNavController.navigate(BottomTab.HOME.route) {
                            popUpTo(bottomNavController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenCollectionClick = { region ->
                        bottomNavController.navigate(categoryBrowseRoute(TourCategory.ATTRACTION, region = region))
                    },
                    initialCourseId = entry.arguments?.getString("courseId").orEmpty()
                )
            }
            composable(
                route = PLACE_DETAIL_ROUTE,
                arguments = listOf(
                    navArgument("contentId") { type = NavType.StringType },
                    navArgument("contentTypeId") { type = NavType.StringType }
                )
            ) { entry ->
                PlaceDetailScreen(
                    contentId = entry.arguments?.getString("contentId").orEmpty(),
                    contentTypeId = entry.arguments?.getString("contentTypeId").orEmpty(),
                    onBack = { bottomNavController.popBackStack() }
                )
            }
            composable(
                route = CATEGORY_BROWSE_ROUTE,
                arguments = listOf(
                    navArgument("initialCategory") { type = NavType.StringType },
                    navArgument("query") {
                        type = NavType.StringType
                        defaultValue = ""
                    },
                    navArgument("region") {
                        type = NavType.StringType
                        defaultValue = ""
                    },
                    navArgument("addToTrip") {
                        type = NavType.StringType
                        defaultValue = "0"
                    }
                )
            ) { entry ->
                val initialCategory = entry.arguments?.getString("initialCategory")
                    ?.let { name -> TourCategory.entries.find { it.name == name } }
                    ?: TourCategory.ATTRACTION
                val initialQuery = entry.arguments?.getString("query")
                    ?.let { java.net.URLDecoder.decode(it, "UTF-8") }
                    .orEmpty()
                // 홈의 "전체보기"(GPS 기준)로 들어온 경우에만 채워진다
                val initialRegion = entry.arguments?.getString("region")
                    ?.let { java.net.URLDecoder.decode(it, "UTF-8") }
                    ?.takeIf { it.isNotBlank() }
                val addToTripMode = entry.arguments?.getString("addToTrip") == "1"
                CategoryBrowseScreen(
                    initialCategory = initialCategory,
                    initialSearchQuery = initialQuery,
                    initialRegion = initialRegion,
                    addToTripMode = addToTripMode,
                    onBack = { bottomNavController.popBackStack() },
                    onPlaceClick = { place ->
                        bottomNavController.navigate(placeDetailRoute(place.id, place.contentTypeId))
                    },
                    onOpenMap = {
                        bottomNavController.navigate(BottomTab.MAP.route) {
                            popUpTo(bottomNavController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
            composable(
                route = RESTROOM_LIST_ROUTE,
                arguments = listOf(navArgument("region") { type = NavType.StringType })
            ) { entry ->
                val region = entry.arguments?.getString("region")
                    ?.let { java.net.URLDecoder.decode(it, "UTF-8") }
                    .orEmpty()
                RestroomListScreen(regionText = region, onBack = { bottomNavController.popBackStack() })
            }
        }
    }
}

@Composable
private fun MainBottomNavigationBar(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Column(modifier = Modifier.fillMaxWidth().background(Color.White)) {
        // 콘텐츠와 하단바를 살짝 구분해주는 얇은 경계선
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(NeutralBorder)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomTab.entries.forEach { tab ->
                val isSelected = currentRoute == tab.route
                BottomNavItem(
                    tab = tab,
                    isSelected = isSelected,
                    onClick = {
                        // 하단바로 "지도"를 직접 눌러 들어온 거면, 혹시 남아있을 수 있는 "저장에서 들어왔다" 플래그부터 지운다
                        if (tab == BottomTab.MAP) {
                            com.example.baby_trip_finall.data.tour.MapFocusHolder.cameFromSaved = false
                        }
                        navController.navigate(tab.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
        Spacer(modifier = Modifier.navigationBarsPadding())
    }
}

/** 눌렀을 때 살짝 눌리듯 작아졌다가 돌아오는 스케일 애니메이션이 붙은 하단 탭 아이템 */
@Composable
private fun RowScope.BottomNavItem(tab: BottomTab, isSelected: Boolean, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.85f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "bottomNavItemScale"
    )

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .weight(1f)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Spacer(modifier = Modifier.height(3.dp))
        Icon(
            painter = painterResource(id = if (isSelected) tab.selectedIcon else tab.unselectedIcon),
            contentDescription = tab.label,
            tint = Color.Unspecified,
            modifier = Modifier
                .size(22.dp)
                .scale(scale)
        )
        Text(
            text = tab.label,
            fontSize = 10.sp,
            color = if (isSelected) AccentGreen else TextGray,
            modifier = Modifier.scale(scale)
        )
    }
}

internal const val REGION_PREFS_NAME = "region_prefs"
internal const val REGION_PREFS_KEY = "selected_region"
private const val WELFARE_BENEFITS_ROUTE = "welfare_benefits"
private const val DATA_SOURCE_ROUTE = "data_source"

@Composable
private fun HomeTabContent(
    currentWeek: Int?,
    pregnancyDay: Int?,
    babyName: String?,
    dueDateMillis: Long?,
    isLoading: Boolean,
    onRegisterClick: () -> Unit,
    onSeeAllClick: (TourCategory, String) -> Unit,
    onPlaceClick: (TourCategory, RecommendedPlace) -> Unit,
    onNearbyPlaceClick: (TourPlace) -> Unit,
    onOpenKongiChat: (String) -> Unit,
    onOpenWelfareBenefits: () -> Unit
) {
    HomeHeroContent(
        currentWeek = currentWeek,
        pregnancyDay = pregnancyDay,
        babyName = babyName,
        dueDateMillis = dueDateMillis,
        isLoading = isLoading,
        onRegisterClick = onRegisterClick,
        onSeeAllClick = onSeeAllClick,
        onPlaceClick = onPlaceClick,
        onNearbyPlaceClick = onNearbyPlaceClick,
        onOpenKongiChat = onOpenKongiChat,
        onOpenWelfareBenefits = onOpenWelfareBenefits
    )
}

@Composable
private fun RegionDropdownButton(selectedRegion: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = selectedRegion, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
        Icon(imageVector = Icons.Filled.KeyboardArrowDown, contentDescription = "지역 선택", tint = TextDark)
    }
}

@Composable
private fun CategoryTabs(selectedIndex: Int, onSelect: (Int) -> Unit) {
    TabRow(
        selectedTabIndex = selectedIndex,
        containerColor = AppBackground,
        contentColor = AccentGreen
    ) {
        CATEGORY_TABS.forEachIndexed { index, title ->
            Tab(
                selected = selectedIndex == index,
                onClick = { onSelect(index) },
                text = {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = if (selectedIndex == index) FontWeight.Bold else FontWeight.Normal,
                        color = if (selectedIndex == index) AccentGreen else TextGray
                    )
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RegionPickerSheet(
    onDismiss: () -> Unit,
    onRegionSelected: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedGroup by remember { mutableStateOf<RegionGroup?>(null) }
    var isLocating by remember { mutableStateOf(false) }
    var locationError by remember { mutableStateOf<String?>(null) }

    fun resolveCurrentLocation() {
        isLocating = true
        locationError = null
        scope.launch {
            val name = fetchCurrentLocationName(context)
            isLocating = false
            if (name != null) {
                onRegionSelected(name)
            } else {
                locationError = "현재 위치를 확인하지 못했어요. GPS를 켜고 다시 시도해주세요"
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            resolveCurrentLocation()
        } else {
            locationError = "위치 권한을 허용해야 내 현위치를 찾을 수 있어요"
        }
    }

    fun onClickCurrentLocation() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            resolveCurrentLocation()
        } else {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    val sheetHeight = (LocalConfiguration.current.screenHeightDp * 0.62f).dp

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(sheetHeight)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            val group = selectedGroup
            if (group == null) {
                Text(
                    text = "지역을 선택해주세요",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                )

                CurrentLocationRow(isLoading = isLocating, onClick = { onClickCurrentLocation() })
                if (locationError != null) {
                    Text(
                        text = locationError.orEmpty(),
                        color = ErrorRed,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                REGION_GROUPS.forEach { regionGroup ->
                    RegionListRow(text = regionGroup.province, onClick = { selectedGroup = regionGroup })
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    IconButton(onClick = { selectedGroup = null }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "뒤로",
                            tint = TextDark
                        )
                    }
                    Text(
                        text = group.province,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                }
                RegionListRow(
                    text = "전체",
                    onClick = { onRegionSelected("${group.province} 전체") }
                )
                // 시/도 목록은 그대로 두고, 그 안의 시/군/구만 가나다순으로 정렬해서 보여준다
                group.cities.sorted().forEach { city ->
                    RegionListRow(text = city, onClick = { onRegionSelected("${group.province} $city") })
                }
            }
        }
    }
}

@Composable
private fun CurrentLocationRow(isLoading: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.MyLocation,
            contentDescription = null,
            tint = AccentGreen,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = if (isLoading) "내 위치 확인 중..." else "내 현위치로 찾기",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = AccentGreen
        )
        if (isLoading) {
            Spacer(modifier = Modifier.width(8.dp))
            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = AccentGreen)
        }
    }
}

@Composable
private fun RegionListRow(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        fontSize = 16.sp,
        color = TextDark,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 20.dp, vertical = 14.dp)
    )
}

// 위치를 못 구했을 때 대신 보여줄 기본 좌표(서울시청)
private const val DEFAULT_LATITUDE = 37.5665
private const val DEFAULT_LONGITUDE = 126.9780

private fun categoryMarkerStyleForContentType(contentTypeId: String, subCategory: String? = null): Pair<String, String> {
    if (contentTypeId == TourCategory.ATTRACTION.contentTypeId.toString() && subCategory == "아쿠아리움/천문대") {
        return "#9B59B6" to "🎭"
    }
    if (contentTypeId == TourCategory.FOOD.contentTypeId.toString() && subCategory == "카페") {
        return "#FF9800" to "☕"
    }
    return when (contentTypeId) {
        TourCategory.ATTRACTION.contentTypeId.toString() -> "#3A9E6F" to "🧳"
        TourCategory.FOOD.contentTypeId.toString() -> "#FF9800" to "🍽️" // FOOD/CAFE 둘 다 39
        TourCategory.STAY.contentTypeId.toString() -> "#4A90D9" to "🛏️"
        TourCategory.CULTURE.contentTypeId.toString() -> "#9B59B6" to "🎭"
        TourCategory.SHOPPING.contentTypeId.toString() -> "#E67E22" to "🛍️"
        else -> "#3A9E6F" to "📍"
    }
}

internal fun categoryPlaceholderStyleForContentType(contentTypeId: String, subCategory: String? = null): Pair<Int, Color> {
    if (contentTypeId == TourCategory.ATTRACTION.contentTypeId.toString() && subCategory == "아쿠아리움/천문대") {
        return R.drawable.ic_culture to CultureMarkerPurple
    }
    if (contentTypeId == TourCategory.FOOD.contentTypeId.toString() && subCategory == "카페") {
        return R.drawable.coffee to FoodMarkerOrange
    }
    return when (contentTypeId) {
        TourCategory.ATTRACTION.contentTypeId.toString() -> R.drawable.ic_attraction to AttractionMarkerGreen
        TourCategory.FOOD.contentTypeId.toString() -> R.drawable.ic_restaurant to FoodMarkerOrange
        TourCategory.STAY.contentTypeId.toString() -> R.drawable.ic_lodging to StayMarkerBlue
        TourCategory.CULTURE.contentTypeId.toString() -> R.drawable.ic_culture to CultureMarkerPurple
        TourCategory.SHOPPING.contentTypeId.toString() -> R.drawable.ic_shopping to ShoppingMarkerOrange
        else -> R.drawable.ic_map_pin to AttractionMarkerGreen
    }
}

/** 마트 "업종" 필터 버튼/시트에 보여줄 라벨 — [MART_INDUSTRY_OPTIONS] 순서와 맞춘다 */
private fun martIndustryLabel(category: com.example.baby_trip_finall.data.mart.MartCategory): String = when (category) {
    com.example.baby_trip_finall.data.mart.MartCategory.CONVENIENCE -> "편의점"
    com.example.baby_trip_finall.data.mart.MartCategory.SUPERMARKET -> "마트"
    com.example.baby_trip_finall.data.mart.MartCategory.PRODUCE -> "마트"
    com.example.baby_trip_finall.data.mart.MartCategory.MARKET -> "시장"
    com.example.baby_trip_finall.data.mart.MartCategory.PHARMACY -> "약국"
}

/** 마트 "업종" 필터 버튼에 순서대로 보여줄 전체 목록 */
private val MART_INDUSTRY_OPTIONS = listOf("편의점", "마트", "시장")

// "저장된곳" 토글을 켰을 때 "지금 화면 근처"로 칠 반경(km)
private const val FAVORITES_NEARBY_RADIUS_KM = 50.0

// "내 위치로 이동" 버튼을 눌렀을 때 이동해서 맞출 줌 레벨
private const val MY_LOCATION_ZOOM_LEVEL = 16

private const val CLUSTER_FOCUS_ZOOM_LEVEL = 17

private const val FAVORITE_SOURCE_HOSPITAL = "HOSPITAL"
private const val FAVORITE_SOURCE_RESTROOM = "RESTROOM"
private const val FAVORITE_SOURCE_MART = "MART"
private const val FAVORITE_SOURCE_PHARMACY = "PHARMACY"

private sealed interface MapSelection {
    data class Place(val place: TourPlace) : MapSelection
    data class Hospital(val hospital: com.example.baby_trip_finall.data.hospital.HospitalMarker) : MapSelection
    data class Restroom(val restroom: com.example.baby_trip_finall.data.tour.RestroomMapMarker) : MapSelection
    data class Favorite(val favorite: FavoritePlace) : MapSelection
    data class BicycleZone(val zone: com.example.baby_trip_finall.data.traffic.BicycleAccidentZone) : MapSelection
    data class Mart(val mart: com.example.baby_trip_finall.data.mart.MartSpot) : MapSelection
    data class ClusterGroup(val tag: String, val categoryLabel: String, val items: List<MapSelection>) : MapSelection
}

/** "지도" 탭 — 처음 열면 GPS 현재 위치 중심으로 카카오맵을 띄운다 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MapTabContent(
    onPlaceClick: (TourPlace) -> Unit,
    onBackClick: () -> Unit,
    // 검색창 옆 "모아보기" 아이콘
    onOpenCollectionClick: (String) -> Unit = {},
    // MY 탭 "저장한 코스"에서 "지도에서 보기"로 들어오면 채워진다
    initialCourseId: String? = null,
    onBackToHome: () -> Unit = onBackClick
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var detailTarget by remember { mutableStateOf<Pair<String, String>?>(null) }
    androidx.activity.compose.BackHandler(enabled = detailTarget != null) { detailTarget = null }

    DynamicStatusBarEffect(showOpaqueStatusBar = false, useDarkIcons = true)

    var viewingCourse by remember { mutableStateOf<com.example.baby_trip_finall.data.tour.SavedCourse?>(null) }
    val isViewingDraft = initialCourseId == DRAFT_COURSE_ID
    LaunchedEffect(initialCourseId) {
        viewingCourse = when {
            initialCourseId == null -> null
            isViewingDraft -> com.example.baby_trip_finall.data.tour.DraftCourseHolder.current
            else -> com.example.baby_trip_finall.data.tour.SavedCourseStore.get(context, initialCourseId)
        }
    }
    // 하단 칩 on/off
    var courseShowAttractions by remember(viewingCourse) { mutableStateOf(true) }
    var courseShowStay by remember(viewingCourse) { mutableStateOf(true) }
    var courseShowFoodCafe by remember(viewingCourse) { mutableStateOf(true) }
    var courseShowHospital by remember(viewingCourse) { mutableStateOf(true) }
    var courseShowMart by remember(viewingCourse) { mutableStateOf(true) }
    val courseAllPlaces = remember(viewingCourse, courseShowAttractions, courseShowStay, courseShowFoodCafe) {
        val course = viewingCourse ?: return@remember emptyList<TourPlace>()
        (listOf(course.destination) +
            (if (courseShowAttractions) course.moreAttractions else emptyList()) +
            (if (courseShowStay) course.stays else emptyList()) +
            (if (courseShowFoodCafe) course.cafes + course.food else emptyList())
            ).distinctBy { it.contentId }.map { it.toTourPlace() }
    }
    val coursePlaceStyles = remember(viewingCourse) {
        val course = viewingCourse ?: return@remember emptyMap<String, Pair<String, String>>()
        buildMap {
            put(course.destination.contentId, "#E5484D" to "⭐")
            course.moreAttractions.forEach { put(it.contentId, "#3A9E6F" to "🧳") }
            course.stays.forEach { put(it.contentId, "#5B8DEF" to "🛏️") }
            // 카페도 색은 음식점이랑 같은 주황으로 묶고 아이콘만 다르게 구분한다
            course.cafes.forEach { put(it.contentId, "#E08E45" to "☕") }
            course.food.forEach { put(it.contentId, "#E08E45" to "🍽️") }
        }
    }
    val courseMartSpots = remember(viewingCourse, courseShowMart) {
        val course = viewingCourse ?: return@remember emptyList<com.example.baby_trip_finall.data.mart.MartSpot>()
        if (!courseShowMart) return@remember emptyList()
        course.convenienceStores.mapIndexedNotNull { index, m ->
            val lat = m.latitude; val lon = m.longitude
            if (lat != null && lon != null) {
                com.example.baby_trip_finall.data.mart.MartSpot(
                    id = "course_mart_$index",
                    name = m.name,
                    category = if (m.isProduce) com.example.baby_trip_finall.data.mart.MartCategory.PRODUCE else com.example.baby_trip_finall.data.mart.MartCategory.CONVENIENCE,
                    address = m.address,
                    latitude = lat,
                    longitude = lon
                )
            } else null
        }
    }
    val courseRestrooms = remember(viewingCourse) {
        val course = viewingCourse ?: return@remember emptyList<com.example.baby_trip_finall.data.tour.RestroomMapMarker>()
        course.restrooms.mapIndexedNotNull { index, r ->
            val lat = r.latitude; val lon = r.longitude
            if (lat != null && lon != null) {
                com.example.baby_trip_finall.data.tour.RestroomMapMarker(id = "course_wc_$index", name = r.name, address = r.address, tel = null, latitude = lat, longitude = lon)
            } else null
        }
    }
    val courseHospitals = remember(viewingCourse, courseShowHospital) {
        val course = viewingCourse ?: return@remember emptyList<com.example.baby_trip_finall.data.hospital.HospitalMarker>()
        if (!courseShowHospital) return@remember emptyList()
        val lat = course.hospitalLatitude; val lon = course.hospitalLongitude
        if (course.hospitalName != null && lat != null && lon != null) {
            listOf(com.example.baby_trip_finall.data.hospital.HospitalMarker(id = "course_hospital", name = course.hospitalName, address = course.hospitalAddress.orEmpty(), tel = course.hospitalTel, latitude = lat, longitude = lon, distanceKm = null, hours = null))
        } else emptyList()
    }
    // "저장한 코스 보기" 중 하단 시트 목록에 쓴다
    val courseListItems: List<MapSelection> = remember(
        viewingCourse, courseShowAttractions, courseShowStay, courseShowFoodCafe, courseShowHospital, courseMartSpots
    ) {
        val course = viewingCourse ?: return@remember emptyList()
        // 목적지(⭐) 자체는 지도 마커와 마찬가지로 관광명소 토글을 꺼도 계속 남는다
        val attractionItems = listOf(course.destination) + (if (courseShowAttractions) course.moreAttractions else emptyList())
        val stayItems = if (courseShowStay) course.stays else emptyList()
        val foodCafeItems = if (courseShowFoodCafe) course.cafes + course.food else emptyList()
        // courseAllPlaces와 같은 이유로 id 기준 중복 제거
        val places = (attractionItems + stayItems + foodCafeItems)
            .distinctBy { it.contentId }
            .map { MapSelection.Place(it.toTourPlace()) }
        val hospitalItem = if (courseShowHospital && course.hospitalName != null && course.hospitalLatitude != null && course.hospitalLongitude != null) {
            listOf(
                MapSelection.Hospital(
                    com.example.baby_trip_finall.data.hospital.HospitalMarker(
                        id = "course_hospital_list",
                        name = course.hospitalName,
                        address = course.hospitalAddress.orEmpty(),
                        tel = course.hospitalTel,
                        latitude = course.hospitalLatitude,
                        longitude = course.hospitalLongitude,
                        distanceKm = null,
                        hours = null
                    )
                )
            )
        } else emptyList()
        // courseMartSpots는 이미 courseShowMart를 반영해서 비어있거나 채워져 있다
        val martItems = courseMartSpots.map { MapSelection.Mart(it) }
        places + hospitalItem + martItems
    }
    val courseBicycleZones = remember(viewingCourse) {
        val course = viewingCourse ?: return@remember emptyList<com.example.baby_trip_finall.data.traffic.BicycleAccidentZone>()
        val lat = course.dangerZoneLatitude; val lon = course.dangerZoneLongitude
        if (course.dangerZoneNote != null && lat != null && lon != null) {
            listOf(com.example.baby_trip_finall.data.traffic.BicycleAccidentZone(id = "course_danger", spotName = course.dangerZoneNote, occurrenceCount = course.dangerZoneOccurrenceCount ?: 0, casualtyCount = 0, latitude = lat, longitude = lon))
        } else emptyList()
    }
    var courseJustSaved by remember(initialCourseId) { mutableStateOf(false) }
    // "draft"로 들어왔어도 사실 이미 채팅 화면 쪽 "이 여행 저장하기"로 먼저 저장됐을 수 있다
    LaunchedEffect(viewingCourse) {
        val course = viewingCourse
        if (isViewingDraft && course != null &&
            com.example.baby_trip_finall.data.tour.SavedCourseStore.getAll(context).any { it.id == course.id }
        ) {
            courseJustSaved = true
        }
    }
    // 뒤로가기 버튼 아이콘뿐 아니라 기기 뒤로가기(제스처/버튼)도 똑같이 처리한다
    androidx.activity.compose.BackHandler(enabled = viewingCourse != null && detailTarget == null) {
        if (courseJustSaved) onBackToHome() else onBackClick()
    }
    androidx.activity.compose.BackHandler(enabled = viewingCourse == null && detailTarget == null) {
        onBackClick()
    }
    // 우측 아이콘 줄(화장실/사고구역)의 on/off
    val courseHasRestrooms = viewingCourse?.restrooms?.isNotEmpty() == true
    val courseHasDangerZone = viewingCourse?.dangerZoneNote != null
    var courseShowRestrooms by remember(viewingCourse) { mutableStateOf(true) }
    var courseShowDangerZone by remember(viewingCourse) { mutableStateOf(true) }
    var courseFitBoundsRequest by remember { mutableStateOf<MapFitBoundsRequest?>(null) }
    LaunchedEffect(viewingCourse) {
        val course = viewingCourse ?: return@LaunchedEffect
        val points = courseAllPlaces.mapNotNull { p -> val lat = p.latitude; val lon = p.longitude; if (lat != null && lon != null) lat to lon else null } +
            courseRestrooms.map { it.latitude to it.longitude } +
            courseHospitals.map { it.latitude to it.longitude } +
            courseBicycleZones.map { it.latitude to it.longitude }
        if (points.isNotEmpty()) {
            courseFitBoundsRequest = MapFitBoundsRequest(points, 1)
        }
    }

    var latitude by remember { mutableStateOf(MapCameraCache.latitude ?: DEFAULT_LATITUDE) }
    var longitude by remember { mutableStateOf(MapCameraCache.longitude ?: DEFAULT_LONGITUDE) }
    var locationLabel by remember { mutableStateOf(MapCameraCache.locationLabel ?: "") }
    // 하단 시트에 보여줄, locationLabel보다 한 단계 더 자세한 위치
    var visibleRegionLabel by remember { mutableStateOf(MapCameraCache.visibleRegionLabel ?: "") }
    var isLocating by remember { mutableStateOf(false) }
    var mapError by remember { mutableStateOf<String?>(null) }

    // 실제 GPS로 구한 "내 현위치" — 지도 위에 파란 점으로 표시한다
    var myLocation by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    // 화면에 처음 들어왔을 때 GPS로 중심을 한 번이라도 잡았는지
    var initializedCenterFromGps by remember { mutableStateOf(MapCameraCache.initialized) }

    var showAttractions by remember { mutableStateOf(false) }
    var showFoodCafe by remember { mutableStateOf(false) }
    var showStay by remember { mutableStateOf(false) }
    // "문화시설"과 "쇼핑" — 관광명소/음식점·카페/숙소와 같은 그룹(하나만 켜짐)에 속한다
    var showCulture by remember { mutableStateOf(false) }
    var showShopping by remember { mutableStateOf(false) }
    var mapPlaces by remember { mutableStateOf<List<TourPlace>>(emptyList()) }
    // 지금 미리보기 카드가 떠 있는 대상
    var mapSelection by remember { mutableStateOf<MapSelection?>(null) }
    // "저장" 탭 🗺️나 장소 상세의 "지도" 버튼으로 들어온 장소
    var focusedExtraPlace by remember { mutableStateOf<TourPlace?>(null) }

    var placeDetailCache by remember { mutableStateOf<Map<String, TourPlaceDetail?>>(emptyMap()) }
    val placeDetailPrefetchLimit = 30

    // "테마"(관광명소)/"숙소 유형"(숙소) 필터
    var activeAttractionThemes by remember { mutableStateOf(com.example.baby_trip_finall.data.tour.ATTRACTION_THEME_OPTIONS.toSet()) }
    var activeStayTypes by remember { mutableStateOf(com.example.baby_trip_finall.data.tour.STAY_TYPE_OPTIONS.toSet()) }
    var activeCultureThemes by remember { mutableStateOf(com.example.baby_trip_finall.data.tour.CULTURE_THEME_OPTIONS.toSet()) }
    var activeShoppingThemes by remember { mutableStateOf(com.example.baby_trip_finall.data.tour.SHOPPING_THEME_OPTIONS.toSet()) }
    // null=닫힘, ATTRACTION/STAY/CULTURE/SHOPPING=그 카테고리 필터 시트가 열려있음
    var themeFilterSheetTarget by remember { mutableStateOf<TourCategory?>(null) }

    // "음식점·카페" 탭 하위 필터
    var activeFoodCafeTypes by remember { mutableStateOf(setOf("카페", "음식점")) }
    var activeFoodTypes by remember { mutableStateOf(com.example.baby_trip_finall.data.tour.FOOD_TYPE_OPTIONS.toSet()) }
    var foodOpenNowOnly by remember { mutableStateOf(false) }
    var showFoodTypeFilterSheet by remember { mutableStateOf(false) }

    // 검색 — 카테고리 없이도 키워드만으로 결과를 볼 수 있게, 카테고리 선택과는 별도로 관리한다
    var searchQuery by remember { mutableStateOf("") }
    var isSearchMode by remember { mutableStateOf(false) }
    var isSearching by remember { mutableStateOf(false) }
    // 자동완성 목록을 사용자가 방금 골랐거나 검색을 실행해서 닫아야 할 때 true
    var suggestionsDismissed by remember { mutableStateOf(false) }

    // "🏥 병원" 토글 — 켜면 지금 지도 중심 좌표 기준으로 가까운 병원을 받아와서 마커로 찍는다
    var showHospitals by remember { mutableStateOf(false) }
    var hospitals by remember { mutableStateOf<List<com.example.baby_trip_finall.data.hospital.HospitalMarker>>(emptyList()) }
    var isLoadingHospitals by remember { mutableStateOf(false) }
    // 병원 상세(진료과목/응급실/진료시간)는 목록 조회에 안 실려 와서 따로 받아야 한다
    var hospitalDetailCache by remember { mutableStateOf<Map<String, com.example.baby_trip_finall.data.hospital.HospitalDetail?>>(emptyMap()) }
    // "분만가능" 실시간 값(중증질환자 수용가능정보) — 대부분 "정보미제공"이라 null이 훨씬 많다
    var deliveryCapacityCache by remember { mutableStateOf<Map<String, com.example.baby_trip_finall.data.hospital.DeliveryCapacity?>>(emptyMap()) }
    var maternityOnly by remember { mutableStateOf(false) }
    // "약국" 토글
    var showPharmacies by remember { mutableStateOf(false) }
    var pharmacySpots by remember { mutableStateOf<List<com.example.baby_trip_finall.data.mart.MartSpot>>(emptyList()) }
    var isLoadingPharmacies by remember { mutableStateOf(false) }
    var pharmacyOpenNowOnly by remember { mutableStateOf(false) }

    // "🚻 화장실" 토글
    var showRestrooms by remember { mutableStateOf(false) }
    var restroomCandidates by remember { mutableStateOf<List<com.example.baby_trip_finall.data.tour.RestroomMapMarker>>(emptyList()) }
    // 화장실은 하단 시트(목록/미리보기 공용)를 아예 안 쓰고, 지도 바로 위에 따로 뜨는 카드로 보여준다
    var restroomPreview by remember { mutableStateOf<List<com.example.baby_trip_finall.data.tour.RestroomMapMarker>>(emptyList()) }
    var isLoadingRestrooms by remember { mutableStateOf(false) }

    // "🖼️ 전시회" 토글
    var showExhibitions by remember { mutableStateOf(false) }
    // 토글을 껐다 켤 때마다
    var exhibitionCache by remember { mutableStateOf(ExhibitionMarkerCache.markers ?: emptyList()) }
    val exhibitionCandidates = if (showExhibitions) exhibitionCache else emptyList()
    var exhibitionPreview by remember { mutableStateOf<ExhibitionMapMarker?>(null) }
    var isLoadingExhibitions by remember { mutableStateOf(false) }

    // "🚲 자전거 사고 다발 구역" 토글 — 도로교통공단 공공데이터로, 마커 대신 반투명 원으로 표시한다
    var showBicycleZones by remember { mutableStateOf(false) }
    var bicycleZones by remember { mutableStateOf<List<com.example.baby_trip_finall.data.traffic.BicycleAccidentZone>>(emptyList()) }
    var isLoadingBicycleZones by remember { mutableStateOf(false) }
    // 사고구역도 화장실/전시회처럼 하단 시트 대신 지도 위 카드로 띄운다
    var bicycleZonePreview by remember { mutableStateOf<com.example.baby_trip_finall.data.traffic.BicycleAccidentZone?>(null) }

    // "🛒 마트" 토글
    var showMarts by remember { mutableStateOf(false) }
    var martSpots by remember { mutableStateOf<List<com.example.baby_trip_finall.data.mart.MartSpot>>(emptyList()) }
    var isLoadingMarts by remember { mutableStateOf(false) }

    // "❤️ 저장된곳" 토글 — 하트 눌러서 저장해둔 장소들을 지도에도 보여준다(좌표가 있는 것만)
    var showFavorites by remember { mutableStateOf(false) }
    var favoritePlaces by remember { mutableStateOf<List<FavoritePlace>>(emptyList()) }
    var hasFarAwayFavorites by remember { mutableStateOf(false) }
    var fitBoundsRequest by remember { mutableStateOf<MapFitBoundsRequest?>(null) }
    var fitBoundsCounter by remember { mutableStateOf(0) }

    var recenterZoomRequest by remember { mutableStateOf<MapRecenterZoomRequest?>(null) }
    var recenterZoomCounter by remember { mutableStateOf(0) }

    // 사용자가 손가락으로 지도를 누르고 있는 동안엔 상단 검색창/토글들을 숨긴다
    var isDragging by remember { mutableStateOf(false) }
    var mapZoomLevel by remember { mutableStateOf(MapCameraCache.mapZoomLevel ?: 15) }

    // 카메라가 실제로 보고 있는 중심 — searchCenter(조회 기준)와 달리 줌만 바꿔도 갱신된다
    var cameraCenter by remember { mutableStateOf(MapCameraCache.cameraCenter ?: (DEFAULT_LATITUDE to DEFAULT_LONGITUDE)) }
    // GPS 초기화 시도가 끝났는지(성공/실패 무관)
    var gpsInitDone by remember { mutableStateOf(false) }

    val selectedMarkerId = when (val sel = mapSelection) {
        is MapSelection.Place -> sel.place.id
        is MapSelection.Hospital -> sel.hospital.id
        is MapSelection.Restroom -> sel.restroom.id
        is MapSelection.Favorite -> sel.favorite.id
        is MapSelection.BicycleZone -> sel.zone.id
        is MapSelection.Mart -> sel.mart.id
        is MapSelection.ClusterGroup -> sel.tag
        null -> restroomPreview.firstOrNull()?.id ?: exhibitionPreview?.id ?: bicycleZonePreview?.id
    }

    val regionPrefs = remember { context.getSharedPreferences(REGION_PREFS_NAME, android.content.Context.MODE_PRIVATE) }
    val region = regionPrefs.getString(REGION_PREFS_KEY, null)
        ?: REGION_GROUPS.first().let { "${it.province} ${it.cities.first()}" }

    // 검색/웰니스/화장실 조회에 쓰는 지역 문자열
    var searchRegion by remember { mutableStateOf(MapCameraCache.searchRegion ?: region) }

    var searchCenter by remember { mutableStateOf(latitude to longitude) }

    // "여기에서 재검색"을 누르면 지금 화면에 실제로 보이는 범위 밖의 결과는 걸러낸다
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val screenWidthPx = with(density) { configuration.screenWidthDp.dp.toPx() }
    val screenHeightPx = with(density) { configuration.screenHeightDp.dp.toPx() }

    fun viewportHalfExtentsDeg(centerLat: Double, zoomLevel: Int): Pair<Double, Double> {
        val mpp = metersPerPixel(centerLat, zoomLevel)
        val halfWidthM = mpp * screenWidthPx / 2.0
        val halfHeightM = mpp * screenHeightPx / 2.0
        val dLatDeg = halfHeightM / 111_000.0
        val lonScale = cos(centerLat * PI / 180.0).coerceAtLeast(0.15)
        val dLonDeg = halfWidthM / (111_000.0 * lonScale)
        return dLatDeg to dLonDeg
    }

    fun viewportRadiusMeters(centerLat: Double, zoomLevel: Int): Int {
        val mpp = metersPerPixel(centerLat, zoomLevel)
        val halfDiagonalPx = kotlin.math.hypot(screenWidthPx / 2.0, screenHeightPx / 2.0)
        return (mpp * halfDiagonalPx).toInt().coerceIn(2000, 20000)
    }

    fun withinVisibleBounds(lat: Double?, lon: Double?): Boolean {
        if (lat == null || lon == null) return false
        val (centerLat, centerLon) = cameraCenter
        val (dLatDeg, dLonDeg) = viewportHalfExtentsDeg(centerLat, mapZoomLevel)
        return abs(lat - centerLat) <= dLatDeg && abs(lon - centerLon) <= dLonDeg
    }

    var isSyncingLocation by remember { mutableStateOf(false) }
    var recenterJob by remember { mutableStateOf<Job?>(null) }

    fun applyRecenter(lat: Double, lon: Double) {
        recenterJob?.cancel()
        recenterJob = scope.launch {
            isSyncingLocation = true
            val location = Location("pending").apply { this.latitude = lat; this.longitude = lon }
            searchCenter = lat to lon
            val newRegion = geocodeLocationName(context, location) ?: searchRegion
            searchRegion = newRegion
            // 하단 시트의 "지금 보고 있는 위치" 텍스트도 여기서 같이 갱신한다
            regionLabelForZoom(context, location, mapZoomLevel)?.let { visibleRegionLabel = it }
            if (isSearchMode && searchQuery.isNotBlank()) {
                isSearching = true
                TourRepository.searchByKeyword(searchQuery, newRegion)
                    .onSuccess { mapPlaces = it }
                    .onFailure { mapPlaces = emptyList() }
                isSearching = false
            }
            isSyncingLocation = false
        }
    }

    /** 검색 자동완성에서 지역을 고르면 그 지역 중심으로 카메라가 날아간다 */
    fun flyToRegionLabel(label: String) {
        searchQuery = label
        suggestionsDismissed = true
        recenterJob?.cancel()
        recenterJob = scope.launch {
            geocodeRegionCenter(context, label)?.let { location ->
                latitude = location.latitude
                longitude = location.longitude
                searchCenter = location.latitude to location.longitude
                searchRegion = label
                locationLabel = label
                visibleRegionLabel = label
            }
        }
    }

    fun moveToCurrentLocation() {
        recenterJob?.cancel()
        recenterJob = scope.launch {
            isLocating = true
            val location = fetchCurrentLocation(context)
            if (location == null) {
                locationLabel = "현재 위치를 확인하지 못했어요"
            } else {
                latitude = location.latitude
                longitude = location.longitude
                searchCenter = location.latitude to location.longitude
                myLocation = location.latitude to location.longitude
                locationLabel = geocodeLocationName(context, location) ?: "현재 위치"
                // "내 위치로 이동"은 항상 MY_LOCATION_ZOOM_LEVEL로 확대되니 그 줌 기준으로 라벨을 만든다
                regionLabelForZoom(context, location, MY_LOCATION_ZOOM_LEVEL)?.let { visibleRegionLabel = it }
                // 줌 아웃돼 있어도 애니메이션과 함께 확대까지 되면서 이동하게 한다
                recenterZoomCounter++
                recenterZoomRequest = MapRecenterZoomRequest(location.latitude, location.longitude, MY_LOCATION_ZOOM_LEVEL, recenterZoomCounter)
            }
            isLocating = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            moveToCurrentLocation()
        } else {
            locationLabel = "위치 권한이 없어 현재 위치로 이동할 수 없어요"
        }
    }

    fun onClickMyLocation() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            moveToCurrentLocation()
        } else {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    // 화면에 처음 들어왔을 때 위치 권한이 있으면 GPS 위치를 중심으로 지도를 연다
    LaunchedEffect(Unit) {
        // 이미 이번 앱 실행 중에 한 번 위치를 잡아뒀으면(다른 탭 갔다 온 경우) 다시 GPS를 조회 하지 않는다
        if (MapCameraCache.initialized) {
            gpsInitDone = true
            return@LaunchedEffect
        }
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            fetchCurrentLocation(context)?.let { loc ->
                myLocation = loc.latitude to loc.longitude
                if (focusedExtraPlace == null) {
                    latitude = loc.latitude
                    longitude = loc.longitude
                    searchCenter = loc.latitude to loc.longitude
                    cameraCenter = loc.latitude to loc.longitude
                    geocodeLocationName(context, loc)?.let { name ->
                        locationLabel = name
                        searchRegion = name
                    }
                    regionLabelForZoom(context, loc, mapZoomLevel)?.let { visibleRegionLabel = it }
                    initializedCenterFromGps = true
                    MapCameraCache.initialized = true
                    MapCameraCache.latitude = latitude
                    MapCameraCache.longitude = longitude
                    MapCameraCache.searchCenter = searchCenter
                    MapCameraCache.cameraCenter = cameraCenter
                    MapCameraCache.locationLabel = locationLabel
                    MapCameraCache.searchRegion = searchRegion
                    MapCameraCache.visibleRegionLabel = visibleRegionLabel
                }
            }
        }
        gpsInitDone = true
    }

    // 저장된 region으로 여는 건 GPS 시도가 "끝난 뒤"에만 한다
    LaunchedEffect(region, gpsInitDone) {
        if (!gpsInitDone || initializedCenterFromGps || focusedExtraPlace != null) return@LaunchedEffect
        locationLabel = region
        searchRegion = region
        visibleRegionLabel = region
        val location = geocodeRegionCenter(context, region) ?: return@LaunchedEffect
        // suspend를 기다리는 사이에 GPS가 성공했거나 그 지점 포커싱이 시작됐을 수 있어서 한 번 더 확인한다
        if (initializedCenterFromGps || focusedExtraPlace != null) return@LaunchedEffect
        latitude = location.latitude
        longitude = location.longitude
        searchCenter = location.latitude to location.longitude
        cameraCenter = location.latitude to location.longitude
        initializedCenterFromGps = true
        MapCameraCache.initialized = true
        MapCameraCache.latitude = latitude
        MapCameraCache.longitude = longitude
        MapCameraCache.searchCenter = searchCenter
        MapCameraCache.cameraCenter = cameraCenter
        MapCameraCache.locationLabel = locationLabel
        MapCameraCache.searchRegion = searchRegion
        MapCameraCache.visibleRegionLabel = visibleRegionLabel
    }

    // 하단 시트의 "지금 보고 있는 위치" 텍스트는 여기서만 만든다
    LaunchedEffect(cameraCenter, mapZoomLevel) {
        delay(300) // 핀치 도중 단계마다 지오코딩하지 않게. 키가 바뀌면 자동 취소된다
        val (lat, lon) = cameraCenter
        val location = Location("camera").apply { this.latitude = lat; this.longitude = lon }
        regionLabelForZoom(context, location, mapZoomLevel)?.let { visibleRegionLabel = it }
    }

    // 검색 모드일 땐 이 효과가 결과를 덮어쓰면 안 되니 건너뛴다
    suspend fun fetchCategoryPlaces(category: TourCategory, lat: Double, lon: Double, radius: Int): List<TourPlace> {
        val nearResult = TourRepository.getPlacesNear(lat, lon, category, radiusMeters = radius)
        val result = if (nearResult.isFailure) TourRepository.getPlaces(searchRegion, category) else nearResult
        return result.getOrDefault(emptyList())
    }

    LaunchedEffect(showAttractions, showFoodCafe, showStay, showCulture, showShopping, searchCenter, searchRegion, isSearchMode) {
        if (isSearchMode) return@LaunchedEffect
        if (!showAttractions && !showFoodCafe && !showStay && !showCulture && !showShopping) {
            mapPlaces = emptyList()
            if (mapSelection is MapSelection.Place) mapSelection = null
            return@LaunchedEffect
        }
        if (mapSelection is MapSelection.Place) mapSelection = null
        val (lat, lon) = searchCenter
        val radius = viewportRadiusMeters(lat, mapZoomLevel)
        val results = coroutineScope {
            buildList {
                if (showAttractions) add(async { fetchCategoryPlaces(TourCategory.ATTRACTION, lat, lon, radius) })
                if (showFoodCafe) {
                    add(async { fetchCategoryPlaces(TourCategory.FOOD, lat, lon, radius) })
                    add(async { fetchCategoryPlaces(TourCategory.CAFE, lat, lon, radius) })
                }
                if (showStay) add(async { fetchCategoryPlaces(TourCategory.STAY, lat, lon, radius) })
                if (showCulture) add(async { fetchCategoryPlaces(TourCategory.CULTURE, lat, lon, radius) })
                if (showShopping) add(async { fetchCategoryPlaces(TourCategory.SHOPPING, lat, lon, radius) })
            }.awaitAll()
        }
        // 위에서 넉넉하게 받아온 뒤 지금 화면에 실제로 보이는 범위 밖의 것만 최종적으로 잘라낸다
        mapPlaces = results.flatten().distinctBy { it.id }.filter { withinVisibleBounds(it.latitude, it.longitude) }
    }

    fun runSearch() {
        val keyword = searchQuery.trim()
        if (keyword.isBlank()) return
        isSearchMode = true
        mapSelection = null
        scope.launch {
            isSearching = true
            TourRepository.searchByKeyword(keyword, searchRegion)
                .onSuccess { mapPlaces = it }
                .onFailure { mapPlaces = emptyList() }
            isSearching = false
        }
    }

    // 테마/숙소유형 필터가 적용된, 실제로 지도/목록에 보여줄 장소 목록
    val filteredMapPlaces = remember(
        mapPlaces, activeAttractionThemes, activeStayTypes,
        activeFoodCafeTypes, activeFoodTypes, foodOpenNowOnly, placeDetailCache,
        activeCultureThemes, activeShoppingThemes
    ) {
        mapPlaces.filter { place ->
            when (place.contentTypeId) {
                TourCategory.ATTRACTION.contentTypeId.toString() ->
                    activeAttractionThemes.isEmpty() || place.subCategory in activeAttractionThemes
                TourCategory.STAY.contentTypeId.toString() ->
                    activeStayTypes.isEmpty() || place.subCategory in activeStayTypes
                TourCategory.FOOD.contentTypeId.toString() -> {
                    val isCafe = place.subCategory == "카페"
                    val passesCafeFoodToggle = activeFoodCafeTypes.isEmpty() ||
                        (isCafe && "카페" in activeFoodCafeTypes) ||
                        (!isCafe && "음식점" in activeFoodCafeTypes)
                    val passesFoodType = isCafe || activeFoodTypes.isEmpty() || place.subCategory in activeFoodTypes
                    val passesOpenNow = !foodOpenNowOnly ||
                        businessHoursStatus(placeDetailCache[place.id]?.useTime)?.startsWith("영업중") == true
                    passesCafeFoodToggle && passesFoodType && passesOpenNow
                }
                TourCategory.CULTURE.contentTypeId.toString() ->
                    activeCultureThemes.isEmpty() || place.subCategory in activeCultureThemes
                TourCategory.SHOPPING.contentTypeId.toString() ->
                    activeShoppingThemes.isEmpty() || place.subCategory in activeShoppingThemes
                else -> true
            }
        }
    }

    val placeStyles = remember(filteredMapPlaces) {
        filteredMapPlaces.associate { it.id to categoryMarkerStyleForContentType(it.contentTypeId, it.subCategory) }
    }

    LaunchedEffect(filteredMapPlaces) {
        val toFetch = filteredMapPlaces.take(placeDetailPrefetchLimit).filter { it.id !in placeDetailCache }
        if (toFetch.isEmpty()) return@LaunchedEffect
        val fetched = coroutineScope {
            toFetch.map { place ->
                async { place.id to TourRepository.getPlaceDetail(place.id, place.contentTypeId).getOrNull() }
            }.awaitAll()
        }
        placeDetailCache = placeDetailCache + fetched.toMap()
    }

    // searchCenter가 바뀔 때마다 "병원" 토글이 켜져있으면 그 좌표 기준으로 다시 받아온다
    LaunchedEffect(showHospitals, searchCenter) {
        if (!showHospitals) {
            hospitals = emptyList()
            return@LaunchedEffect
        }
        isLoadingHospitals = true
        val started = System.currentTimeMillis()
        val (lat, lon) = searchCenter
        val requestCount = (viewportRadiusMeters(lat, mapZoomLevel) / 250).coerceIn(20, 100)
        com.example.baby_trip_finall.data.hospital.HospitalRepository.getNearbyHospitals(lat, lon, requestCount)
            .onSuccess { hospitals = it.filter { h -> withinVisibleBounds(h.latitude, h.longitude) } }
            .onFailure { hospitals = emptyList() }
        android.util.Log.d("MapPerf", "병원 조회 소요시간: ${System.currentTimeMillis() - started}ms, 결과 ${hospitals.size}건")
        isLoadingHospitals = false
    }

    // 병원 상세(진료과목/응급실/진료시간)를 병렬로 미리 받아온다
    LaunchedEffect(hospitals) {
        val toFetch = hospitals.take(placeDetailPrefetchLimit).map { it.id }.filter { it !in hospitalDetailCache }
        if (toFetch.isEmpty()) return@LaunchedEffect
        val fetched = coroutineScope {
            toFetch.map { id -> async { id to com.example.baby_trip_finall.data.hospital.HospitalRepository.getHospitalDetail(id) } }.awaitAll()
        }
        hospitalDetailCache = hospitalDetailCache + fetched.toMap()
    }

    // 분만 실시간 수용가능정보도 같은 앞쪽 일부만 병렬로 받아온다
    LaunchedEffect(hospitals) {
        val toFetch = hospitals.take(placeDetailPrefetchLimit).map { it.id }.filter { it !in deliveryCapacityCache }
        if (toFetch.isEmpty()) return@LaunchedEffect
        val fetched = coroutineScope {
            toFetch.map { id -> async { id to com.example.baby_trip_finall.data.hospital.HospitalRepository.getDeliveryCapacity(id) } }.awaitAll()
        }
        deliveryCapacityCache = deliveryCapacityCache + fetched.toMap()
    }

    LaunchedEffect(showPharmacies, searchRegion) {
        if (!showPharmacies) {
            pharmacySpots = emptyList()
            return@LaunchedEffect
        }
        isLoadingPharmacies = true
        com.example.baby_trip_finall.data.mart.MartRepository.getNearbyPharmacies(searchRegion)
            .onSuccess { pharmacySpots = it }
            .onFailure { pharmacySpots = emptyList() }
        isLoadingPharmacies = false
    }

    val visibleHospitals = remember(hospitals, hospitalDetailCache, maternityOnly, cameraCenter, mapZoomLevel) {
        hospitals
            .filter { withinVisibleBounds(it.latitude, it.longitude) }
            .filter { hospital ->
                if (!maternityOnly) return@filter true
                val detail = hospitalDetailCache[hospital.id] ?: return@filter false
                "산부인과" in detail.departments
            }
    }

    LaunchedEffect(showRestrooms, searchRegion) {
        if (!showRestrooms) {
            restroomCandidates = emptyList()
            return@LaunchedEffect
        }
        isLoadingRestrooms = true
        val started = System.currentTimeMillis()
        val restrooms = RestroomRepository.getRestrooms(searchRegion).getOrDefault(emptyList()).take(50)
        val geocoded = coroutineScope {
            restrooms.map { restroom ->
                async(Dispatchers.IO) {
                    val location = geocodeAddress(context, restroom.address)
                    location?.let {
                        com.example.baby_trip_finall.data.tour.RestroomMapMarker(
                            id = restroom.name + restroom.address,
                            name = restroom.name,
                            address = restroom.address,
                            tel = restroom.tel,
                            latitude = it.latitude,
                            longitude = it.longitude
                        )
                    }
                }
            }.awaitAll()
        }
        restroomCandidates = geocoded.filterNotNull()
        val elapsed = System.currentTimeMillis() - started
        android.util.Log.d("MapPerf", "화장실 지오코딩 소요시간: ${elapsed}ms, 요청 ${restrooms.size}건 중 성공 ${restroomCandidates.size}건")
        isLoadingRestrooms = false
    }

    // 화장실 후보 풀 중 지금 화면에 실제로 보이는 범위 안에 있는 것만 골라 보여준다
    val restroomMarkers = remember(restroomCandidates, cameraCenter, mapZoomLevel, restroomPreview) {
        if (restroomCandidates.isEmpty()) {
            emptyList()
        } else {
            val previewIds = restroomPreview.map { it.id }.toSet()
            restroomCandidates.filter { withinVisibleBounds(it.latitude, it.longitude) || it.id in previewIds }
        }
    }

    LaunchedEffect(showExhibitions) {
        // 이미 한 번 받아온 캐시가 있으면 다시 부르지 않는다
        if (!showExhibitions || exhibitionCache.isNotEmpty()) return@LaunchedEffect
        isLoadingExhibitions = true
        val today = java.time.LocalDate.now()
        val ongoing = com.example.baby_trip_finall.data.culture.ExhibitionRepository.getExhibitions()
            .getOrDefault(emptyList())
            .filter { it.isOngoing(today) == true }
        val byInstitution = ongoing.groupBy { it.institution }
        val geocoded = coroutineScope {
            byInstitution.map { (institution, list) ->
                async(Dispatchers.IO) {
                    val location = geocodeAddress(context, institution)
                    location?.let {
                        ExhibitionMapMarker(
                            id = institution,
                            institution = institution,
                            latitude = it.latitude,
                            longitude = it.longitude,
                            exhibitions = list
                        )
                    }
                }
            }.awaitAll()
        }
        exhibitionCache = geocoded.filterNotNull()
        ExhibitionMarkerCache.markers = exhibitionCache
        isLoadingExhibitions = false
    }

    val exhibitionMarkers = remember(exhibitionCandidates, cameraCenter, mapZoomLevel, exhibitionPreview) {
        if (exhibitionCandidates.isEmpty()) {
            emptyList()
        } else {
            exhibitionCandidates.filter {
                withinVisibleBounds(it.latitude, it.longitude) || it.institution == exhibitionPreview?.institution
            }
        }
    }

    // "🚲 자전거 사고 다발 구역"
    val bicycleZoneSido = remember(searchRegion) { searchRegion.substringBefore(' ') }
    LaunchedEffect(showBicycleZones, bicycleZoneSido) {
        if (!showBicycleZones) {
            bicycleZones = emptyList()
            return@LaunchedEffect
        }
        val sidoCode = com.example.baby_trip_finall.data.traffic.SidoCodes.codeForAdminArea(bicycleZoneSido)
        if (sidoCode == null) {
            bicycleZones = emptyList()
            return@LaunchedEffect
        }
        isLoadingBicycleZones = true
        com.example.baby_trip_finall.data.traffic.BicycleAccidentZoneRepository.getZonesForSido(sidoCode)
            .onSuccess { bicycleZones = it }
            .onFailure { bicycleZones = emptyList() }
        isLoadingBicycleZones = false
    }
    val visibleBicycleZones = remember(bicycleZones, cameraCenter, mapZoomLevel) {
        if (bicycleZones.isEmpty()) emptyList() else bicycleZones.filter { withinVisibleBounds(it.latitude, it.longitude) }
    }

    // "🛒 마트" — 좌표 기반 반경 조회라 병원처럼 searchCenter가 바뀔 때마다 다시 받아온다
    LaunchedEffect(showMarts, searchCenter) {
        if (!showMarts) {
            martSpots = emptyList()
            return@LaunchedEffect
        }
        isLoadingMarts = true
        val (lat, lon) = searchCenter
        val radius = viewportRadiusMeters(lat, mapZoomLevel).coerceAtMost(1500)
        com.example.baby_trip_finall.data.mart.MartRepository.getNearbyMarts(lat, lon, radius)
            .onSuccess { martSpots = it }
            .onFailure { martSpots = emptyList() }
        isLoadingMarts = false
    }
    var activeMartIndustries by remember { mutableStateOf(MART_INDUSTRY_OPTIONS.toSet()) }
    var showMartIndustryFilterSheet by remember { mutableStateOf(false) }
    val visibleMartSpots = remember(martSpots, activeMartIndustries, cameraCenter, mapZoomLevel) {
        martSpots.asSequence()
            .filter { withinVisibleBounds(it.latitude, it.longitude) }
            .filter { activeMartIndustries.isEmpty() || martIndustryLabel(it.category) in activeMartIndustries }
            .toList()
    }
    val visiblePharmacySpots = remember(pharmacySpots, cameraCenter, mapZoomLevel, pharmacyOpenNowOnly) {
        pharmacySpots
            .filter { withinVisibleBounds(it.latitude, it.longitude) }
            .filter { !pharmacyOpenNowOnly || it.businessStatus?.startsWith("영업중") == true }
    }
    val combinedMartLayer = remember(visibleMartSpots, visiblePharmacySpots) {
        (visibleMartSpots + visiblePharmacySpots).distinctBy { it.id }
    }

    val combinedListItems = remember(filteredMapPlaces, visibleHospitals, combinedMartLayer, myLocation, searchCenter) {
        val (originLat, originLon) = myLocation ?: searchCenter
        val items = buildList {
            filteredMapPlaces.forEach { add(MapSelection.Place(it)) }
            visibleHospitals.forEach { add(MapSelection.Hospital(it)) }
            combinedMartLayer.forEach { add(MapSelection.Mart(it)) }
        }
        items.sortedBy { item ->
            val (lat, lon) = when (item) {
                is MapSelection.Place -> (item.place.latitude ?: return@sortedBy Double.MAX_VALUE) to (item.place.longitude ?: return@sortedBy Double.MAX_VALUE)
                is MapSelection.Hospital -> item.hospital.latitude to item.hospital.longitude
                is MapSelection.Mart -> item.mart.latitude to item.mart.longitude
                else -> return@sortedBy Double.MAX_VALUE
            }
            distanceKm(originLat, originLon, lat, lon)
        }
    }

    val activeTourCategoryLabel = when {
        showFoodCafe -> "음식점·카페"
        showAttractions -> "관광명소"
        showStay -> "숙소"
        showCulture -> "문화시설"
        showShopping -> "쇼핑"
        else -> null
    }
    // 순서는 항상 응급실 → 마트 → → 약국 고정이다
    val listSections: List<Pair<String, List<MapSelection>>> = remember(combinedListItems, showHospitals, showMarts, activeTourCategoryLabel, showPharmacies) {
        buildList {
            if (showHospitals) add("응급실" to combinedListItems.filterIsInstance<MapSelection.Hospital>())
            if (showMarts) add("마트" to combinedListItems.filterIsInstance<MapSelection.Mart>()
                .filter { it.mart.category != com.example.baby_trip_finall.data.mart.MartCategory.PHARMACY })
            if (activeTourCategoryLabel != null) add(activeTourCategoryLabel to combinedListItems.filterIsInstance<MapSelection.Place>())
            if (showPharmacies) add("약국" to combinedListItems.filterIsInstance<MapSelection.Mart>()
                .filter { it.mart.category == com.example.baby_trip_finall.data.mart.MartCategory.PHARMACY })
        }
    }

    // "저장된곳"을 켜면: 병원/화장실이나 카테고리가 뭘 켜져 있든 상관없이 저장한 곳 전부를 보여준다
    LaunchedEffect(showFavorites) {
        if (!showFavorites) {
            favoritePlaces = emptyList()
            if (mapSelection is MapSelection.Favorite) mapSelection = null
            hasFarAwayFavorites = false
            return@LaunchedEffect
        }
        val all = FavoritesStore.getAll(context)
        favoritePlaces = all
        val withCoords = all.mapNotNull { favorite ->
            val lat = favorite.latitude
            val lon = favorite.longitude
            if (lat == null || lon == null) null else Triple(favorite, lat, lon)
        }
        if (withCoords.isEmpty()) {
            hasFarAwayFavorites = false
            return@LaunchedEffect
        }
        val (centerLat, centerLon) = searchCenter
        val nearby = withCoords.filter { (_, lat, lon) -> distanceKm(centerLat, centerLon, lat, lon) <= FAVORITES_NEARBY_RADIUS_KM }
        val toShow = nearby.ifEmpty { withCoords }
        hasFarAwayFavorites = nearby.size < withCoords.size
        fitBoundsCounter++
        fitBoundsRequest = MapFitBoundsRequest(toShow.map { (_, lat, lon) -> lat to lon }, fitBoundsCounter)
    }

    fun showAllFavorites() {
        val allPoints = favoritePlaces.mapNotNull { favorite ->
            val lat = favorite.latitude
            val lon = favorite.longitude
            if (lat == null || lon == null) null else lat to lon
        }
        if (allPoints.isEmpty()) return
        fitBoundsCounter++
        fitBoundsRequest = MapFitBoundsRequest(allPoints, fitBoundsCounter)
        hasFarAwayFavorites = false
    }

    // 화장실 클러스터 안의 좌표가 전부 사실상 같은 지점인지 본다
    fun isEffectivelySameSpot(items: List<com.example.baby_trip_finall.data.tour.RestroomMapMarker>): Boolean {
        if (items.size <= 1) return true
        val first = items.first()
        return items.all { distanceKm(first.latitude, first.longitude, it.latitude, it.longitude) < 0.015 }
    }

    fun focusMarker(lat: Double?, lon: Double?) {
        if (lat == null || lon == null) return
        recenterZoomCounter++
        recenterZoomRequest = MapRecenterZoomRequest(lat, lon, maxOf(mapZoomLevel, CLUSTER_FOCUS_ZOOM_LEVEL), recenterZoomCounter)
    }

    fun clearFloatingPreviews() {
        restroomPreview = emptyList()
        exhibitionPreview = null
        bicycleZonePreview = null
    }

    // ClusterGroup 안의 각 MapSelection 항목에서 좌표를 뽑아낸다
    fun MapSelection.latLonOrNull(): Pair<Double, Double>? = when (this) {
        is MapSelection.Place -> {
            val lat = place.latitude; val lon = place.longitude
            if (lat != null && lon != null) lat to lon else null
        }
        is MapSelection.Hospital -> hospital.latitude to hospital.longitude
        is MapSelection.Restroom -> restroom.latitude to restroom.longitude
        is MapSelection.Favorite -> {
            val lat = favorite.latitude; val lon = favorite.longitude
            if (lat != null && lon != null) lat to lon else null
        }
        is MapSelection.BicycleZone -> zone.latitude to zone.longitude
        is MapSelection.Mart -> mart.latitude to mart.longitude
        is MapSelection.ClusterGroup -> null
    }

    // 카테고리는 한 번에 하나만 선택되니, 지금 지도에 찍힌 장소들은 전부 같은 스타일이면 된다
    val defaultPlaceStyle = remember(isSearchMode) {
        if (isSearchMode) "#3A9E6F" to "🔍" else "#3A9E6F" to "📍"
    }

    // 화면 맨 아래에 항상 "지금 보고 있는 위치"를 살짝 보여주고(peek)
    val navigationBarHeight = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val hasSubFilterRow = showHospitals || showPharmacies || showMarts || showFoodCafe || showAttractions || showStay || showCulture || showShopping
    val sheetPeekHeight = (if (hasSubFilterRow) 208.dp else 140.dp) + navigationBarHeight
    val bottomSheetState = rememberStandardBottomSheetState(initialValue = SheetValue.PartiallyExpanded, skipHiddenState = true)
    val scaffoldState = rememberBottomSheetScaffoldState(bottomSheetState = bottomSheetState)

    LaunchedEffect(com.example.baby_trip_finall.data.tour.MapFocusHolder.pending) {
        val request = com.example.baby_trip_finall.data.tour.MapFocusHolder.pending ?: return@LaunchedEffect
        restroomPreview = emptyList()
        exhibitionPreview = null
        bicycleZonePreview = null
        val focusedPlace = TourPlace(
            id = request.id,
            contentTypeId = request.contentTypeId,
            title = request.title,
            address = request.address,
            imageUrl = request.imageUrl,
            tel = null,
            latitude = request.latitude,
            longitude = request.longitude,
            subCategory = null
        )
        focusedExtraPlace = focusedPlace
        mapSelection = MapSelection.Place(
            focusedPlace
        )
        focusMarker(request.latitude, request.longitude)
        scope.launch { bottomSheetState.expand() }
        com.example.baby_trip_finall.data.tour.MapFocusHolder.pending = null
    }

    // 지도 위 마커를 직접 탭했을 때는 그 자리에서 각자 시트를 expand()까지 끌어올린다

    val haptic = LocalHapticFeedback.current
    LaunchedEffect(bottomSheetState.targetValue) {
        haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
    }

    val statusBarHeightDp = with(density) { WindowInsets.statusBars.getTop(this).toDp() }
    val maxSheetHeight = LocalConfiguration.current.screenHeightDp.dp - statusBarHeightDp - 84.dp
    // 마커를 눌러서 카드 하나(또는 클러스터 몇 개)만 보여줄 때는 항상 화면 끝까지 꽉 채우지 않는다
    val chromeHeight = 150.dp // 위치 라벨 + 카테고리 칩 줄
    val bigCardHeight = 190.dp // 사진 있는 카드(BigInfoCard) 한 장
    val smallCardHeight = 92.dp // 사진 없는 카드(SmallInfoCard) 한 장
    val autoSheetHeight = when (val selection = mapSelection) {
        is MapSelection.ClusterGroup -> {
            val itemHeight = if (selection.items.firstOrNull() is MapSelection.Place) bigCardHeight else smallCardHeight
            if (selection.items.size > 12) {
                (LocalConfiguration.current.screenHeightDp * 0.55f).dp
            } else {
                val visibleFull = minOf(selection.items.size, 2)
                val peekNext = if (selection.items.size > visibleFull) 36.dp else 0.dp
                minOf(chromeHeight + itemHeight * visibleFull + peekNext, maxSheetHeight)
            }
        }
        is MapSelection.Place, is MapSelection.Favorite -> minOf(chromeHeight + bigCardHeight, maxSheetHeight)
        is MapSelection.Hospital, is MapSelection.Mart, is MapSelection.Restroom,
        is MapSelection.BicycleZone -> minOf(chromeHeight + smallCardHeight + 60.dp, maxSheetHeight)
        null -> maxSheetHeight
    }
    var manualHeightPx by remember { mutableStateOf<Float?>(null) }
    LaunchedEffect(mapSelection) {
        manualHeightPx = null
        if (mapSelection != null) {
            restroomPreview = emptyList()
            exhibitionPreview = null
            bicycleZonePreview = null
        }
        // 지도/목록에서 다른 걸 눌러 선택이 그 장소를 벗어나면, 필터 무시하고 얹어뒀던 임시 핀도 같이 치운다
        val selected = mapSelection
        if ((selected as? MapSelection.Place)?.place?.id != focusedExtraPlace?.id) {
            focusedExtraPlace = null
        }
    }
    val peekHeightPx = with(density) { sheetPeekHeight.toPx() }
    val maxSheetHeightPx = with(density) { maxSheetHeight.toPx() }
    val sheetExpandedHeight = manualHeightPx?.let { with(density) { it.toDp() } } ?: autoSheetHeight
    val currentSheetHeightPx = with(density) { sheetExpandedHeight.toPx() }
    val latestSheetHeightPx = rememberUpdatedState(currentSheetHeightPx)

    LaunchedEffect(isDragging) {
        if (isDragging) {
            manualHeightPx = null
            bottomSheetState.partialExpand()
        }
    }

    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        sheetPeekHeight = sheetPeekHeight,
        sheetContainerColor = Color.White,
        sheetShadowElevation = 8.dp,
        sheetDragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 6.dp, bottom = 0.dp)
                    .size(width = 72.dp, height = 24.dp)
                    .pointerInput(peekHeightPx, maxSheetHeightPx) {
                        detectDragGestures(
                            onDragStart = {
                                manualHeightPx = manualHeightPx ?: latestSheetHeightPx.value
                                if (bottomSheetState.currentValue != SheetValue.Expanded) {
                                    scope.launch { bottomSheetState.expand() }
                                }
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                val base = manualHeightPx ?: latestSheetHeightPx.value
                                manualHeightPx = (base - dragAmount.y).coerceIn(peekHeightPx, maxSheetHeightPx)
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(CardBackgroundGray)
                )
            }
        },
        sheetContent = {
            Column(modifier = Modifier.fillMaxWidth().height(sheetExpandedHeight)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_map_pin),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(AccentGreen),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = visibleRegionLabel.ifBlank { locationLabel },
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = KongiFontFamily,
                        color = TextDark,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                if (viewingCourse != null) {
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        CourseCategoryChipRow(
                            course = viewingCourse!!,
                            showAttractions = courseShowAttractions,
                            onToggleAttractions = { courseShowAttractions = !courseShowAttractions },
                            showStay = courseShowStay,
                            onToggleStay = { courseShowStay = !courseShowStay },
                            showFoodCafe = courseShowFoodCafe,
                            onToggleFoodCafe = { courseShowFoodCafe = !courseShowFoodCafe },
                            showHospital = courseShowHospital,
                            onToggleHospital = { courseShowHospital = !courseShowHospital },
                            showMart = courseShowMart,
                            onToggleMart = { courseShowMart = !courseShowMart }
                        )
                    }
                } else {
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    MapCategoryChipRow(
                        showHospitals = showHospitals,
                        isLoadingHospitals = isLoadingHospitals,
                        onToggleHospitals = {
                            if (mapSelection is MapSelection.Hospital) mapSelection = null
                            showHospitals = !showHospitals
                        },
                        showMarts = showMarts,
                        isLoadingMarts = isLoadingMarts,
                        onToggleMarts = {
                            if (mapSelection is MapSelection.Mart) mapSelection = null
                            showMarts = !showMarts
                        },
                        showFoodCafe = showFoodCafe,
                        onToggleFoodCafe = {
                            isSearchMode = false; searchQuery = ""; suggestionsDismissed = false
                            if (mapSelection is MapSelection.Place) mapSelection = null
                            val next = !showFoodCafe
                            showFoodCafe = next
                            if (next) { showAttractions = false; showStay = false; showPharmacies = false; showCulture = false; showShopping = false }
                        },
                        showAttractions = showAttractions,
                        onToggleAttractions = {
                            isSearchMode = false; searchQuery = ""; suggestionsDismissed = false
                            if (mapSelection is MapSelection.Place) mapSelection = null
                            val next = !showAttractions
                            showAttractions = next
                            if (next) { showFoodCafe = false; showStay = false; showPharmacies = false; showCulture = false; showShopping = false }
                        },
                        showStay = showStay,
                        onToggleStay = {
                            isSearchMode = false; searchQuery = ""; suggestionsDismissed = false
                            if (mapSelection is MapSelection.Place) mapSelection = null
                            val next = !showStay
                            showStay = next
                            if (next) { showFoodCafe = false; showAttractions = false; showPharmacies = false; showCulture = false; showShopping = false }
                        },
                        showCulture = showCulture,
                        onToggleCulture = {
                            isSearchMode = false; searchQuery = ""; suggestionsDismissed = false
                            if (mapSelection is MapSelection.Place) mapSelection = null
                            val next = !showCulture
                            showCulture = next
                            if (next) { showFoodCafe = false; showAttractions = false; showStay = false; showPharmacies = false; showShopping = false }
                        },
                        showShopping = showShopping,
                        onToggleShopping = {
                            isSearchMode = false; searchQuery = ""; suggestionsDismissed = false
                            if (mapSelection is MapSelection.Place) mapSelection = null
                            val next = !showShopping
                            showShopping = next
                            if (next) { showFoodCafe = false; showAttractions = false; showStay = false; showPharmacies = false; showCulture = false }
                        },
                        showPharmacies = showPharmacies,
                        isLoadingPharmacies = isLoadingPharmacies,
                        onTogglePharmacies = {
                            if (mapSelection is MapSelection.Mart && (mapSelection as? MapSelection.Mart)?.mart?.category == com.example.baby_trip_finall.data.mart.MartCategory.PHARMACY) mapSelection = null
                            val next = !showPharmacies
                            showPharmacies = next
                            if (next) { showFoodCafe = false; showAttractions = false; showStay = false; showCulture = false; showShopping = false }
                        }
                    )
                }
                }
                Spacer(modifier = Modifier.height(8.dp))
                // 관광명소가 켜져 있으면 "테마", 숙소가 켜져 있으면 "숙소 유형"(호텔·모텔·펜션 등) 필터 버튼
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
                    if (showAttractions && listSections.size < 2) {
                        val themeButtonLabel = filterButtonLabel(
                            defaultLabel = "테마",
                            allSelectedLabel = "테마 전체",
                            allOptions = com.example.baby_trip_finall.data.tour.ATTRACTION_THEME_OPTIONS,
                            active = activeAttractionThemes
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Row(
                            modifier = Modifier
                                .shadow(elevation = 1.dp, shape = RoundedCornerShape(20.dp))
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.White)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { themeFilterSheetTarget = TourCategory.ATTRACTION }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = themeButtonLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = KongiFontFamily,
                                color = TextDark
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = null,
                                tint = TextDark,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    if (showStay && listSections.size < 2) {
                        val stayButtonLabel = filterButtonLabel(
                            defaultLabel = "숙소 유형",
                            allSelectedLabel = "숙소 전체",
                            allOptions = com.example.baby_trip_finall.data.tour.STAY_TYPE_OPTIONS,
                            active = activeStayTypes
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Row(
                            modifier = Modifier
                                .shadow(elevation = 1.dp, shape = RoundedCornerShape(20.dp))
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.White)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { themeFilterSheetTarget = TourCategory.STAY }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stayButtonLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = KongiFontFamily,
                                color = TextDark
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = null,
                                tint = TextDark,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    if (showCulture && listSections.size < 2) {
                        val cultureButtonLabel = filterButtonLabel(
                            defaultLabel = "테마",
                            allSelectedLabel = "테마 전체",
                            allOptions = com.example.baby_trip_finall.data.tour.CULTURE_THEME_OPTIONS,
                            active = activeCultureThemes
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        DropdownPill(label = cultureButtonLabel) { themeFilterSheetTarget = TourCategory.CULTURE }
                    }
                    if (showShopping && listSections.size < 2) {
                        val shoppingButtonLabel = filterButtonLabel(
                            defaultLabel = "테마",
                            allSelectedLabel = "테마 전체",
                            allOptions = com.example.baby_trip_finall.data.tour.SHOPPING_THEME_OPTIONS,
                            active = activeShoppingThemes
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        DropdownPill(label = shoppingButtonLabel) { themeFilterSheetTarget = TourCategory.SHOPPING }
                    }
                }
                if (showHospitals && listSections.size < 2) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HospitalTogglePill(label = "산부인과 보유", selected = maternityOnly) { maternityOnly = !maternityOnly }
                    }
                }
                // "💊 약국" 탭 전용 줄 — "영업중인 약국" 하나만 있다
                if (showPharmacies && listSections.size < 2) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HospitalTogglePill(label = "영업중인 약국", selected = pharmacyOpenNowOnly) { pharmacyOpenNowOnly = !pharmacyOpenNowOnly }
                    }
                }
                // "🛒 마트" 탭 전용 줄
                if (showMarts && listSections.size < 2) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val industryLabel = filterButtonLabel(
                            defaultLabel = "업종",
                            allSelectedLabel = "업종 전체",
                            allOptions = MART_INDUSTRY_OPTIONS,
                            active = activeMartIndustries
                        )
                        DropdownPill(label = industryLabel) { showMartIndustryFilterSheet = true }
                    }
                }
                // "🍽️ 음식점·카페" 탭 전용 줄
                if (showFoodCafe && listSections.size < 2) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("카페", "음식점").forEach { label ->
                            val isActive = label in activeFoodCafeTypes
                            HospitalTogglePill(label = label, selected = isActive) {
                                // 카페/음식점 중 최소 하나는 항상 켜져 있어야 한다
                                activeFoodCafeTypes = when {
                                    isActive && activeFoodCafeTypes.size > 1 -> activeFoodCafeTypes - label
                                    isActive -> activeFoodCafeTypes
                                    else -> activeFoodCafeTypes + label
                                }
                            }
                        }
                        HospitalTogglePill(label = "지금영업중", selected = foodOpenNowOnly) { foodOpenNowOnly = !foodOpenNowOnly }
                        val foodTypeLabel = filterButtonLabel(
                            defaultLabel = "음식점 유형",
                            allSelectedLabel = "음식점 유형 전체",
                            allOptions = com.example.baby_trip_finall.data.tour.FOOD_TYPE_OPTIONS,
                            active = activeFoodTypes
                        )
                        Row(
                            modifier = Modifier
                                .shadow(elevation = 1.dp, shape = RoundedCornerShape(20.dp))
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.White)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { showFoodTypeFilterSheet = true }
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = foodTypeLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextDark)
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(imageVector = Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = TextDark, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                val selection = mapSelection
                if (selection != null) {
                    val cardModifier = Modifier.fillMaxWidth()
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .let { if (selection is MapSelection.ClusterGroup) it else it.verticalScroll(rememberScrollState()) }
                            .padding(horizontal = 20.dp)
                    ) {
                        when (selection) {
                            is MapSelection.Place -> MapPlaceListCard(
                                place = selection.place,
                                detail = placeDetailCache[selection.place.id],
                                myLocation = myLocation,
                                modifier = cardModifier,
                                onClick = { detailTarget = selection.place.id to selection.place.contentTypeId },
                                onShowOnMap = { focusMarker(selection.place.latitude, selection.place.longitude) }
                            )
                            is MapSelection.Hospital -> HospitalListCard(
                                hospital = selection.hospital,
                                detail = hospitalDetailCache[selection.hospital.id],
                                myLocation = myLocation,
                                deliveryCapacity = deliveryCapacityCache[selection.hospital.id],
                                modifier = cardModifier
                            )
                            is MapSelection.Restroom -> RestroomMarkerPreviewCard(
                                restroom = selection.restroom,
                                modifier = cardModifier
                            )
                            is MapSelection.Favorite -> MapPlaceListCard(
                                place = selection.favorite.toTourPlace(),
                                detail = placeDetailCache[selection.favorite.id],
                                myLocation = myLocation,
                                modifier = cardModifier,
                                onClick = { detailTarget = selection.favorite.id to selection.favorite.contentTypeId },
                                onShowOnMap = { focusMarker(selection.favorite.latitude, selection.favorite.longitude) }
                            )
                            is MapSelection.BicycleZone -> BicycleZonePreviewCard(
                                zone = selection.zone,
                                modifier = cardModifier
                            )
                            is MapSelection.Mart -> MartListCard(
                                mart = selection.mart,
                                myLocation = myLocation,
                                modifier = cardModifier
                            )
                            is MapSelection.ClusterGroup -> {
                                val validIds = remember(combinedListItems, viewingCourse) {
                                    if (viewingCourse != null) null else combinedListItems.map { it.stableId() }.toSet()
                                }
                                val reactiveGroup = remember(selection, validIds) {
                                    if (validIds == null) selection else selection.copy(items = selection.items.filter { it.stableId() in validIds })
                                }
                                LaunchedEffect(reactiveGroup.items.isEmpty()) {
                                    if (reactiveGroup.items.isEmpty()) mapSelection = null
                                }
                                if (reactiveGroup.items.isNotEmpty()) {
                                    ClusterGroupPreviewCard(
                                        group = reactiveGroup,
                                        myLocation = myLocation,
                                        placeDetailCache = placeDetailCache,
                                        hospitalDetailCache = hospitalDetailCache,
                                        deliveryCapacityCache = deliveryCapacityCache,
                                        modifier = Modifier.fillMaxSize(),
                                        onPlaceClick = { place -> detailTarget = place.id to place.contentTypeId },
                                        onSelectOnMap = { item ->
                                            mapSelection = item
                                            item.latLonOrNull()?.let { (lat, lon) -> focusMarker(lat, lon) }
                                        }
                                    )
                                }
                            }
                        }
                    }
                } else {
                    val effectiveListItems = viewingCourse?.let { courseListItems } ?: combinedListItems
                    Text(
                        text = "${effectiveListItems.size}개",
                        fontSize = 13.sp,
                        color = TextGray,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (effectiveListItems.isEmpty()) {
                        val anyCategoryOn = viewingCourse != null || showAttractions || showFoodCafe || showStay || showCulture || showShopping || showHospitals || showPharmacies || showMarts
                        Text(
                            text = if (anyCategoryOn) {
                                "검색결과가 없습니다\n다른 검색어를 입력하거나 지도의 위치를 바꿔보세요"
                            } else {
                                "병원·마트·관광명소·음식점·카페·숙소·문화시설·쇼핑 중 하나를 켜면 이 지역 정보가 여기 뜨게 돼요"
                            },
                            fontSize = 13.sp,
                            color = TextGray,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                        )
                    } else {
                        val renderRow: @Composable (MapSelection) -> Unit = { item ->
                            when (item) {
                                is MapSelection.Place -> MapPlaceListCard(
                                    place = item.place,
                                    detail = placeDetailCache[item.place.id],
                                    myLocation = myLocation,
                                    onClick = { detailTarget = item.place.id to item.place.contentTypeId },
                                    onShowOnMap = {
                                        // 지도 아이콘 — 상세화면으로 안 가고 이 자리에서 바로 그 지점이 지도에 선택+확대되어 보이게 한다
                                        mapSelection = MapSelection.Place(item.place)
                                        focusMarker(item.place.latitude, item.place.longitude)
                                        scope.launch { bottomSheetState.partialExpand() }
                                    }
                                )
                                is MapSelection.Hospital -> {
                                    val selectOnMap: () -> Unit = {
                                        mapSelection = MapSelection.Hospital(item.hospital)
                                        focusMarker(item.hospital.latitude, item.hospital.longitude)
                                        scope.launch { bottomSheetState.partialExpand() }
                                    }
                                    HospitalListCard(
                                        hospital = item.hospital,
                                        detail = hospitalDetailCache[item.hospital.id],
                                        myLocation = myLocation,
                                        deliveryCapacity = deliveryCapacityCache[item.hospital.id],
                                        onClick = selectOnMap,
                                        onShowOnMap = selectOnMap
                                    )
                                }
                                is MapSelection.Mart -> {
                                    val selectOnMap: () -> Unit = {
                                        mapSelection = MapSelection.Mart(item.mart)
                                        focusMarker(item.mart.latitude, item.mart.longitude)
                                        scope.launch { bottomSheetState.partialExpand() }
                                    }
                                    MartListCard(
                                        mart = item.mart,
                                        myLocation = myLocation,
                                        onClick = selectOnMap,
                                        onShowOnMap = selectOnMap
                                    )
                                }
                                else -> {}
                            }
                        }
                        if (viewingCourse == null && listSections.size >= 2) {
                            val pagerState = rememberPagerState(initialPage = 0) { listSections.size }
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listSections.forEachIndexed { index, (label, sectionItems) ->
                                    val progress = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                                    val isCurrent = index == pagerState.currentPage.coerceIn(0, listSections.size - 1)
                                    val closeness = (1f - (progress - index).let { if (it < 0) -it else it }).coerceIn(0f, 1f)
                                    val tabColor = androidx.compose.ui.graphics.lerp(TextGray, AccentGreenDark, closeness)
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null
                                            ) { scope.launch { pagerState.animateScrollToPage(index) } }
                                            .padding(vertical = 9.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "$label ${sectionItems.size}",
                                            fontSize = 12.sp,
                                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                            fontFamily = KongiFontFamily,
                                            color = tabColor,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(2.dp)
                                                .clip(RoundedCornerShape(1.dp))
                                                .background(tabColor.copy(alpha = closeness))
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier.fillMaxWidth().weight(1f)
                            ) { page ->
                                val (label, sectionItems) = listSections[page]
                                Column(modifier = Modifier.fillMaxSize()) {
                                    // 업종별 필터 줄 — 공용 헤더가 아니라 그 업종 페이지 안에서만 보인다
                                    when (label) {
                                        "응급실" -> {
                                            Row(
                                                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                HospitalTogglePill(label = "산부인과 보유", selected = maternityOnly) { maternityOnly = !maternityOnly }
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                        }
                                        "약국" -> {
                                            Row(
                                                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                HospitalTogglePill(label = "영업중인 약국", selected = pharmacyOpenNowOnly) { pharmacyOpenNowOnly = !pharmacyOpenNowOnly }
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                        }
                                        "마트" -> {
                                            Row(
                                                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                val industryLabel = filterButtonLabel(
                                                    defaultLabel = "업종",
                                                    allSelectedLabel = "업종 전체",
                                                    allOptions = MART_INDUSTRY_OPTIONS,
                                                    active = activeMartIndustries
                                                )
                                                DropdownPill(label = industryLabel) { showMartIndustryFilterSheet = true }
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                        }
                                        else -> {
                                            Row(
                                                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                if (showFoodCafe) {
                                                    listOf("카페", "음식점").forEach { toggleLabel ->
                                                        val isActive = toggleLabel in activeFoodCafeTypes
                                                        HospitalTogglePill(label = toggleLabel, selected = isActive) {
                                                            // 카페/음식점 중 최소 하나는 항상 켜져 있어야 한다
                                                            activeFoodCafeTypes = when {
                                                                isActive && activeFoodCafeTypes.size > 1 -> activeFoodCafeTypes - toggleLabel
                                                                isActive -> activeFoodCafeTypes
                                                                else -> activeFoodCafeTypes + toggleLabel
                                                            }
                                                        }
                                                    }
                                                    HospitalTogglePill(label = "지금영업중", selected = foodOpenNowOnly) { foodOpenNowOnly = !foodOpenNowOnly }
                                                    val foodTypeLabel = filterButtonLabel(
                                                        defaultLabel = "음식점 유형",
                                                        allSelectedLabel = "음식점 유형 전체",
                                                        allOptions = com.example.baby_trip_finall.data.tour.FOOD_TYPE_OPTIONS,
                                                        active = activeFoodTypes
                                                    )
                                                    DropdownPill(label = foodTypeLabel) { showFoodTypeFilterSheet = true }
                                                } else if (showAttractions) {
                                                    val themeLabel = filterButtonLabel(
                                                        defaultLabel = "테마",
                                                        allSelectedLabel = "테마 전체",
                                                        allOptions = com.example.baby_trip_finall.data.tour.ATTRACTION_THEME_OPTIONS,
                                                        active = activeAttractionThemes
                                                    )
                                                    DropdownPill(label = themeLabel) { themeFilterSheetTarget = TourCategory.ATTRACTION }
                                                } else if (showStay) {
                                                    val stayLabel = filterButtonLabel(
                                                        defaultLabel = "숙소 유형",
                                                        allSelectedLabel = "숙소 전체",
                                                        allOptions = com.example.baby_trip_finall.data.tour.STAY_TYPE_OPTIONS,
                                                        active = activeStayTypes
                                                    )
                                                    DropdownPill(label = stayLabel) { themeFilterSheetTarget = TourCategory.STAY }
                                                } else if (showCulture) {
                                                    val cultureLabel = filterButtonLabel(
                                                        defaultLabel = "테마",
                                                        allSelectedLabel = "테마 전체",
                                                        allOptions = com.example.baby_trip_finall.data.tour.CULTURE_THEME_OPTIONS,
                                                        active = activeCultureThemes
                                                    )
                                                    DropdownPill(label = cultureLabel) { themeFilterSheetTarget = TourCategory.CULTURE }
                                                } else if (showShopping) {
                                                    val shoppingLabel = filterButtonLabel(
                                                        defaultLabel = "테마",
                                                        allSelectedLabel = "테마 전체",
                                                        allOptions = com.example.baby_trip_finall.data.tour.SHOPPING_THEME_OPTIONS,
                                                        active = activeShoppingThemes
                                                    )
                                                    DropdownPill(label = shoppingLabel) { themeFilterSheetTarget = TourCategory.SHOPPING }
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                        }
                                    }
                                    if (sectionItems.isEmpty()) {
                                        Text(
                                            text = "근처에 $label 결과가 없어요",
                                            fontSize = 13.sp,
                                            color = TextGray,
                                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                                        )
                                    } else {
                                        LazyColumn(
                                            modifier = Modifier.fillMaxWidth().weight(1f),
                                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            items(sectionItems, key = { it.stableId() }) { item -> renderRow(item) }
                                        }
                                    }
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxWidth().weight(1f),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(effectiveListItems, key = { it.stableId() }) { item -> renderRow(item) }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.navigationBarsPadding())
            }
        }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            KakaoMapView(
                latitude = latitude,
                longitude = longitude,
                modifier = Modifier.fillMaxSize(),
                places = viewingCourse?.let { courseAllPlaces } ?: run {
                    val extra = focusedExtraPlace
                    if (extra != null && filteredMapPlaces.none { it.id == extra.id }) {
                        filteredMapPlaces + extra
                    } else {
                        filteredMapPlaces
                    }
                },
                onPlaceClick = {
                    clearFloatingPreviews(); mapSelection = MapSelection.Place(it); focusMarker(it.latitude, it.longitude); scope.launch { bottomSheetState.expand() }
                },
                placeStyles = if (viewingCourse != null) coursePlaceStyles else if (isSearchMode) emptyMap() else placeStyles,
                defaultPlaceStyle = defaultPlaceStyle,
                hospitals = viewingCourse?.let { courseHospitals } ?: visibleHospitals,
                onHospitalClick = { clearFloatingPreviews(); mapSelection = MapSelection.Hospital(it); focusMarker(it.latitude, it.longitude); scope.launch { bottomSheetState.expand() } },
                restrooms = viewingCourse?.let { if (courseShowRestrooms) courseRestrooms else emptyList() } ?: restroomMarkers,
                // mapSelection도 같이 비워야 한다
                onRestroomClick = { mapSelection = null; exhibitionPreview = null; bicycleZonePreview = null; restroomPreview = listOf(it); focusMarker(it.latitude, it.longitude) },
                exhibitions = if (viewingCourse != null) emptyList() else exhibitionMarkers,
                onExhibitionClick = {
                    mapSelection = null
                    restroomPreview = emptyList()
                    bicycleZonePreview = null
                    exhibitionPreview = it
                    focusMarker(it.latitude, it.longitude)
                },
                favorites = if (viewingCourse != null) emptyList() else favoritePlaces,
                onFavoriteClick = { clearFloatingPreviews(); mapSelection = MapSelection.Favorite(it); focusMarker(it.latitude, it.longitude); scope.launch { bottomSheetState.expand() } },
                bicycleZones = viewingCourse?.let { if (courseShowDangerZone) courseBicycleZones else emptyList() } ?: visibleBicycleZones,
                // 화장실/전시회와 같은 이유로 하단 시트 대신 지도 위 카드로 띄운다
                onBicycleZoneClick = {
                    mapSelection = null
                    restroomPreview = emptyList()
                    exhibitionPreview = null
                    bicycleZonePreview = it
                    focusMarker(it.latitude, it.longitude)
                },
                martSpots = viewingCourse?.let { courseMartSpots } ?: combinedMartLayer,
                onMartClick = { clearFloatingPreviews(); mapSelection = MapSelection.Mart(it); focusMarker(it.latitude, it.longitude); scope.launch { bottomSheetState.expand() } },
                // "+N개" 클러스터 배지를 탭하면 그 안에 묶인 항목 전체를 리스트로 보여준다
                onPlaceClusterClick = { tag, items ->
                    // 관광명소/음식점·카페/숙소 중 지금 켜져 있는 게 뭐든 그 이름을 그대로 써야 한다
                    clearFloatingPreviews()
                    mapSelection = MapSelection.ClusterGroup(tag, activeTourCategoryLabel ?: "장소", items.map { MapSelection.Place(it) })
                    scope.launch { bottomSheetState.expand() }
                },
                onHospitalClusterClick = { tag, items ->
                    clearFloatingPreviews()
                    mapSelection = MapSelection.ClusterGroup(tag, "응급실", items.map { MapSelection.Hospital(it) })
                    scope.launch { bottomSheetState.expand() }
                },
                // 화장실은 병원/마트/장소와 달리 클러스터를 눌러도 목록을 안 띄운다
                onRestroomClusterClick = { _, items ->
                    if (isEffectivelySameSpot(items)) {
                        mapSelection = null
                        exhibitionPreview = null
                        bicycleZonePreview = null
                        restroomPreview = items
                    } else {
                        val points = items.map { it.latitude to it.longitude }
                        if (points.isNotEmpty()) {
                            fitBoundsCounter++
                            fitBoundsRequest = MapFitBoundsRequest(points, fitBoundsCounter)
                        }
                    }
                },
                onMartClusterClick = { tag, items ->
                    clearFloatingPreviews()
                    mapSelection = MapSelection.ClusterGroup(tag, "마트/편의점", items.map { MapSelection.Mart(it) })
                    scope.launch { bottomSheetState.expand() }
                },
                onMapBackgroundClick = {
                    if (mapSelection != null) {
                        mapSelection = null
                        scope.launch { bottomSheetState.partialExpand() }
                    }
                    restroomPreview = emptyList()
                    exhibitionPreview = null
                    bicycleZonePreview = null
                },
                selectedMarkerId = selectedMarkerId,
                myLocation = myLocation,
                fitBoundsRequest = viewingCourse?.let { courseFitBoundsRequest } ?: fitBoundsRequest,
                recenterZoomRequest = recenterZoomRequest,
                onCameraMovedByUser = { lat, lon -> applyRecenter(lat, lon) },
                onZoomLevelChanged = { zoom -> mapZoomLevel = zoom },
                onCameraIdle = { lat, lon, zoom ->
                    cameraCenter = lat to lon
                    mapZoomLevel = zoom
                    MapCameraCache.cameraCenter = cameraCenter
                    MapCameraCache.mapZoomLevel = mapZoomLevel
                },
                onDragStateChanged = { dragging -> isDragging = dragging },
                onError = { message -> mapError = message }
            )

            // "저장한 코스 보기" 중임을 알려주는 배너 + 저장 버튼 — 하나로 묶어서 같이 뜨고 같이 숨는다
            val currentViewingCourse = viewingCourse
            AnimatedVisibility(
                visible = !isDragging && currentViewingCourse != null,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 16.dp)
                    .padding(horizontal = 60.dp),
                enter = slideInVertically(animationSpec = tween(220)) { -it } + fadeIn(tween(220)),
                exit = slideOutVertically(animationSpec = tween(180)) { -it } + fadeOut(tween(180))
            ) {
                if (currentViewingCourse != null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(
                            modifier = Modifier
                                .shadow(elevation = 3.dp, shape = RoundedCornerShape(20.dp))
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.White)
                                .padding(start = 16.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "'${currentViewingCourse.name}' 코스 보기 중",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextDark,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            // 코스에서 마커 눌러 빼는 편집 기능 자체를 없앴다
                            Spacer(modifier = Modifier.width(8.dp))
                            Image(
                                painter = painterResource(id = R.drawable.ic_x),
                                contentDescription = "코스 보기 닫기",
                                colorFilter = ColorFilter.tint(TextGray),
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        // 저장까지 마쳤으면 ✕도 뒤로가기 화살표랑 똑같이 홈으로 나간다
                                        if (courseJustSaved) onBackToHome() else viewingCourse = null
                                    }
                            )
                        }
                    }
                }
            }

            // "내 위치로 이동" 버튼 — 드래그 중엔 아래로 슬라이드하며 사라지고, 손을 떼면 다시 올라온다
            AnimatedVisibility(
                visible = !isDragging,
                modifier = Modifier.align(Alignment.BottomEnd),
                enter = slideInVertically(animationSpec = tween(220)) { it } + fadeIn(tween(220)),
                exit = slideOutVertically(animationSpec = tween(180)) { it } + fadeOut(tween(180))
            ) {
                Box(
                    modifier = Modifier
                        .padding(16.dp)
                        .padding(bottom = sheetPeekHeight)
                        .size(44.dp)
                        .shadow(elevation = 3.dp, shape = CircleShape)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onClickMyLocation() },
                    contentAlignment = Alignment.Center
                ) {
                    if (isLocating) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = AccentGreen)
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.ic_location),
                            contentDescription = "내 위치로 이동",
                            colorFilter = ColorFilter.tint(AccentGreen),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // 화장실 미리보기 — 하단 시트를 안 쓰고 지도 위에 따로 뜬다
            AnimatedVisibility(
                visible = !isDragging && restroomPreview.isNotEmpty(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 20.dp)
                    .padding(bottom = sheetPeekHeight + 12.dp),
                enter = slideInVertically(animationSpec = tween(220)) { it } + fadeIn(tween(220)),
                exit = slideOutVertically(animationSpec = tween(180)) { it } + fadeOut(tween(180))
            ) {
                RestroomFloatingPreview(
                    restrooms = restroomPreview,
                    myLocation = myLocation,
                    onDismiss = { restroomPreview = emptyList() },
                    onCardClick = { focusMarker(it.latitude, it.longitude) }
                )
            }

            // 전시회 미리보기 — 화장실과 같은 이유로 하단 시트 대신 지도 위 카드로 띄운다
            val currentExhibitionPreview = exhibitionPreview
            AnimatedVisibility(
                visible = !isDragging && currentExhibitionPreview != null,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 20.dp)
                    .padding(bottom = sheetPeekHeight + 12.dp),
                enter = slideInVertically(animationSpec = tween(220)) { it } + fadeIn(tween(220)),
                exit = slideOutVertically(animationSpec = tween(180)) { it } + fadeOut(tween(180))
            ) {
                if (currentExhibitionPreview != null) {
                    ExhibitionFloatingPreview(
                        marker = currentExhibitionPreview,
                        onDismiss = { exhibitionPreview = null },
                        onCardClick = { focusMarker(currentExhibitionPreview.latitude, currentExhibitionPreview.longitude) }
                    )
                }
            }

            // 사고구역 미리보기 — 화장실/전시회와 같은 이유로 하단 시트 대신 지도 위 카드로 띄운다
            val currentBicycleZonePreview = bicycleZonePreview
            AnimatedVisibility(
                visible = !isDragging && currentBicycleZonePreview != null,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 20.dp)
                    .padding(bottom = sheetPeekHeight + 12.dp),
                enter = slideInVertically(animationSpec = tween(220)) { it } + fadeIn(tween(220)),
                exit = slideOutVertically(animationSpec = tween(180)) { it } + fadeOut(tween(180))
            ) {
                if (currentBicycleZonePreview != null) {
                    BicycleZoneFloatingPreview(
                        zone = currentBicycleZonePreview,
                        onDismiss = { bicycleZonePreview = null },
                        onCardClick = { focusMarker(currentBicycleZonePreview.latitude, currentBicycleZonePreview.longitude) }
                    )
                }
            }

            AnimatedVisibility(
                visible = !isDragging,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding(),
                enter = slideInVertically(animationSpec = tween(220)) { -it } + fadeIn(tween(220)),
                exit = slideOutVertically(animationSpec = tween(180)) { -it } + fadeOut(tween(180))
            ) {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 뒤로가기 버튼 + 검색창 — 한 줄에 나란히 (참고 화면처럼)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .shadow(elevation = 2.dp, shape = CircleShape)
                                .clip(CircleShape)
                                .background(Color.White)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { if (courseJustSaved) onBackToHome() else onBackClick() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "뒤로가기",
                                // 검색창/모아보기랑 같은 회색으로 맞췄다
                                tint = TextGray,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        // "저장한 코스 보기" 중엔 검색창/모아보기를 없앤다
                        if (viewingCourse == null) {
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp) // 뒤로가기/모아보기 원형 버튼과 높이를 맞췄다
                                    .shadow(elevation = 2.dp, shape = RoundedCornerShape(24.dp))
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(Color.White)
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(imageVector = Icons.Filled.Search, contentDescription = null, tint = TextGray, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                androidx.compose.foundation.text.BasicTextField(
                                    value = searchQuery,
                                    onValueChange = {
                                        searchQuery = it
                                        suggestionsDismissed = false
                                    },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, color = TextDark),
                                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = androidx.compose.ui.text.input.ImeAction.Search),
                                    keyboardActions = androidx.compose.foundation.text.KeyboardActions(onSearch = {
                                        suggestionsDismissed = true
                                        runSearch()
                                    }),
                                    decorationBox = { inner ->
                                        Box(contentAlignment = Alignment.CenterStart) {
                                            if (searchQuery.isEmpty()) {
                                                Text(text = "어디로 떠나볼까요?", fontSize = 15.sp, color = TextGray)
                                            }
                                            inner()
                                        }
                                    }
                                )
                                if (isSearching) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = AccentGreen)
                                } else if (searchQuery.isNotEmpty()) {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_x),
                                        contentDescription = "검색 지우기",
                                        colorFilter = ColorFilter.tint(TextGray),
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null
                                            ) {
                                                searchQuery = ""
                                                isSearchMode = false
                                                suggestionsDismissed = false
                                                mapPlaces = emptyList()
                                            }
                                    )
                                }
                            }

                            // "모아보기"
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .shadow(elevation = 2.dp, shape = CircleShape)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) { onOpenCollectionClick(searchRegion) },
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_library),
                                    contentDescription = "모아보기",
                                    colorFilter = ColorFilter.tint(TextGray),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // 지역 자동완성 목록 — 타이핑한 글자가 포함된 "시/도 시/군/구"를 보여준다
                    val regionSuggestions = remember(searchQuery, suggestionsDismissed) {
                        if (suggestionsDismissed || searchQuery.isBlank()) {
                            emptyList()
                        } else {
                            ALL_REGION_LABELS.filter { it.contains(searchQuery) }.take(5)
                        }
                    }
                    val showKeywordSearchRow = !suggestionsDismissed && searchQuery.isNotBlank()
                    if (showKeywordSearchRow || regionSuggestions.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(elevation = 2.dp, shape = RoundedCornerShape(16.dp))
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White)
                        ) {
                            if (showKeywordSearchRow) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) {
                                            suggestionsDismissed = true
                                            runSearch()
                                        }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(imageVector = Icons.Filled.Search, contentDescription = null, tint = AccentGreenDark, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = "'$searchQuery' 검색하기", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = AccentGreenDark)
                                }
                            }
                            regionSuggestions.forEachIndexed { index, suggestion ->
                                if (index > 0 || showKeywordSearchRow) HorizontalDivider(color = CardBackgroundGray, thickness = 1.dp)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) { flyToRegionLabel(suggestion) }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(imageVector = Icons.Filled.Search, contentDescription = null, tint = TextGray, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = suggestion, fontSize = 13.sp, color = TextDark)
                                }
                            }
                        }
                    }

                    if (showFavorites && hasFarAwayFavorites) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .shadow(elevation = 3.dp, shape = RoundedCornerShape(20.dp))
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.White)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { showAllFavorites() }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Filled.Favorite, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "저장한 곳 전부 보기", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = ErrorRed)
                        }
                    }
                }
            }

            // 화장실/사고구역/저장된곳
            AnimatedVisibility(
                visible = !isDragging,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding(),
                enter = slideInHorizontally(animationSpec = tween(220)) { it } + fadeIn(tween(220)),
                exit = slideOutHorizontally(animationSpec = tween(180)) { it } + fadeOut(tween(180))
            ) {
                Column(
                    modifier = Modifier
                        .padding(top = 76.dp, end = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = Modifier
                            .shadow(elevation = 3.dp, shape = RoundedCornerShape(22.dp))
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color.White)
                            .padding(vertical = 10.dp, horizontal = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        MapCircleToggle(
                            iconRes = R.drawable.ic_restroom,
                            iconTint = RestroomMarkerBlue,
                            label = "화장실",
                            selected = if (viewingCourse != null) courseShowRestrooms else showRestrooms,
                            isLoading = if (viewingCourse != null) false else isLoadingRestrooms,
                            standalone = false,
                            enabled = viewingCourse == null || courseHasRestrooms
                        ) {
                            if (viewingCourse != null) {
                                if (courseHasRestrooms) courseShowRestrooms = !courseShowRestrooms
                            } else {
                                if (mapSelection is MapSelection.Restroom) mapSelection = null
                                showRestrooms = !showRestrooms
                            }
                        }
                        MapCircleToggle(
                            iconRes = R.drawable.alert, // 🔧 이 앱의 "사고구역"은 자전거 사고구역뿐이라 alert 분기 없이 고정
                            iconTint = ErrorRed,
                            label = "사고구역",
                            selected = if (viewingCourse != null) courseShowDangerZone else showBicycleZones,
                            isLoading = if (viewingCourse != null) false else isLoadingBicycleZones,
                            standalone = false,
                            enabled = viewingCourse == null || courseHasDangerZone
                        ) {
                            if (viewingCourse != null) {
                                if (courseHasDangerZone) courseShowDangerZone = !courseShowDangerZone
                            } else {
                                bicycleZonePreview = null
                                showBicycleZones = !showBicycleZones
                            }
                        }
                        if (viewingCourse == null) {
                            MapCircleToggle(
                                iconRes = R.drawable.ic_exhibition,
                                iconTint = ExhibitionMarkerPurple,
                                label = "전시회",
                                selected = showExhibitions,
                                isLoading = isLoadingExhibitions,
                                standalone = false
                            ) {
                                exhibitionPreview = null
                                showExhibitions = !showExhibitions
                            }
                        }
                    }
                    // "저장한 코스 보기" 중엔 하트(저장된곳) 토글을 없앤다
                    if (viewingCourse == null) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .shadow(elevation = 3.dp, shape = CircleShape)
                                .clip(CircleShape)
                                .background(Color.White)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    if (mapSelection is MapSelection.Favorite) mapSelection = null
                                    showFavorites = !showFavorites
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = if (showFavorites) R.drawable.ic_fill_heart else R.drawable.ic_heart),
                                contentDescription = "저장된곳",
                                colorFilter = ColorFilter.tint(if (showFavorites) ErrorRed else TextGray),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            if (mapError != null) {
                Row(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White)
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 그냥 표시만 하는 아이콘 — 탭해도 아무 동작 안 한다
                    Icon(
                        imageVector = Icons.Filled.WarningAmber,
                        contentDescription = null,
                        tint = ErrorRed,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "지도를 불러오지 못했어요\n${mapError.orEmpty()}",
                        color = ErrorRed,
                        fontSize = 13.sp
                    )
                }
            }

        }
    }

    when (themeFilterSheetTarget) {
        TourCategory.ATTRACTION -> MapThemeFilterSheet(
            title = "테마",
            allOptions = com.example.baby_trip_finall.data.tour.ATTRACTION_THEME_OPTIONS,
            activeFilters = activeAttractionThemes,
            onToggle = { theme ->
                activeAttractionThemes = if (theme in activeAttractionThemes) activeAttractionThemes - theme else activeAttractionThemes + theme
            },
            onToggleAll = { options ->
                activeAttractionThemes = if (activeAttractionThemes.size == options.size) emptySet() else options.toSet()
            },
            onDismiss = { themeFilterSheetTarget = null }
        )
        TourCategory.STAY -> MapThemeFilterSheet(
            title = "숙소 유형",
            allOptions = com.example.baby_trip_finall.data.tour.STAY_TYPE_OPTIONS,
            activeFilters = activeStayTypes,
            onToggle = { type ->
                activeStayTypes = if (type in activeStayTypes) activeStayTypes - type else activeStayTypes + type
            },
            onToggleAll = { options ->
                activeStayTypes = if (activeStayTypes.size == options.size) emptySet() else options.toSet()
            },
            onDismiss = { themeFilterSheetTarget = null }
        )
        TourCategory.CULTURE -> MapThemeFilterSheet(
            title = "테마",
            allOptions = com.example.baby_trip_finall.data.tour.CULTURE_THEME_OPTIONS,
            activeFilters = activeCultureThemes,
            onToggle = { theme ->
                activeCultureThemes = if (theme in activeCultureThemes) activeCultureThemes - theme else activeCultureThemes + theme
            },
            onToggleAll = { options ->
                activeCultureThemes = if (activeCultureThemes.size == options.size) emptySet() else options.toSet()
            },
            onDismiss = { themeFilterSheetTarget = null }
        )
        TourCategory.SHOPPING -> MapThemeFilterSheet(
            title = "테마",
            allOptions = com.example.baby_trip_finall.data.tour.SHOPPING_THEME_OPTIONS,
            activeFilters = activeShoppingThemes,
            onToggle = { theme ->
                activeShoppingThemes = if (theme in activeShoppingThemes) activeShoppingThemes - theme else activeShoppingThemes + theme
            },
            onToggleAll = { options ->
                activeShoppingThemes = if (activeShoppingThemes.size == options.size) emptySet() else options.toSet()
            },
            onDismiss = { themeFilterSheetTarget = null }
        )
        else -> {}
    }

    if (showMartIndustryFilterSheet) {
        MapThemeFilterSheet(
            title = "업종",
            allOptions = MART_INDUSTRY_OPTIONS,
            activeFilters = activeMartIndustries,
            onToggle = { industry ->
                activeMartIndustries = if (industry in activeMartIndustries) activeMartIndustries - industry else activeMartIndustries + industry
            },
            onToggleAll = { options ->
                activeMartIndustries = if (activeMartIndustries.size == options.size) emptySet() else options.toSet()
            },
            onDismiss = { showMartIndustryFilterSheet = false }
        )
    }

    if (showFoodTypeFilterSheet) {
        MapThemeFilterSheet(
            title = "음식점 유형",
            allOptions = com.example.baby_trip_finall.data.tour.FOOD_TYPE_OPTIONS,
            activeFilters = activeFoodTypes,
            onToggle = { type ->
                activeFoodTypes = if (type in activeFoodTypes) activeFoodTypes - type else activeFoodTypes + type
            },
            onToggleAll = { options ->
                activeFoodTypes = if (activeFoodTypes.size == options.size) emptySet() else options.toSet()
            },
            onDismiss = { showFoodTypeFilterSheet = false }
        )
    }

    // 장소 상세를 지도 화면 위에 그대로 겹쳐서 보여준다(별도 라우트로 안 가고)
    val currentDetailTarget = detailTarget
    if (currentDetailTarget != null) {
        PlaceDetailScreen(
            contentId = currentDetailTarget.first,
            contentTypeId = currentDetailTarget.second,
            onBack = { detailTarget = null }
        )
    }
}

private fun FavoritePlace.toTourPlace() = TourPlace(
    id = id,
    contentTypeId = contentTypeId,
    title = title,
    address = address,
    imageUrl = imageUrl,
    tel = null,
    latitude = latitude,
    longitude = longitude
)

// 병원/마트 토글 칩이 켜졌을 때 배경색
internal val HospitalMarkerRed = Color(0xFFE5484D)
internal val MartMarkerOrange = Color(0xFFEC407A)
internal val PharmacyMarkerTeal = Color(0xFF00A86B)
private val ConvenienceMarkerGreen = Color(0xFF34C759)
private val ProduceMarkerLightGreen = Color(0xFF8BC34A)
private val RestroomMarkerBlue = Color(0xFF3AA0D9)
private val ExhibitionMarkerPurple = Color(0xFF8B5CF6)
internal val AttractionMarkerGreen = Color(0xFF3A9E6F)
internal val FoodMarkerOrange = Color(0xFFFF9800)
internal val StayMarkerBlue = Color(0xFF4A90D9)
internal val CultureMarkerPurple = Color(0xFF9B59B6)
internal val ShoppingMarkerOrange = Color(0xFFE67E22)

/** 하단 시트 맨 위의 카테고리 토글 칩 한 줄 */
/** "저장한 코스 보기" 중 쓰는 칩 줄 */
@Composable
private fun CourseCategoryChipRow(
    course: com.example.baby_trip_finall.data.tour.SavedCourse,
    showAttractions: Boolean,
    onToggleAttractions: () -> Unit,
    showStay: Boolean,
    onToggleStay: () -> Unit,
    showFoodCafe: Boolean,
    onToggleFoodCafe: () -> Unit,
    showHospital: Boolean,
    onToggleHospital: () -> Unit,
    showMart: Boolean,
    onToggleMart: () -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (course.hospitalName != null) {
            item {
                MapToggleChip(
                    label = "응급실",
                    iconRes = R.drawable.ic_hospital,
                    selected = showHospital,
                    selectedColor = HospitalMarkerRed,
                    onClick = onToggleHospital
                )
            }
        }
        if (course.convenienceStores.isNotEmpty()) {
            item {
                MapToggleChip(label = "마트", iconRes = R.drawable.ic_mart, selected = showMart, selectedColor = MartMarkerOrange, onClick = onToggleMart)
            }
        }
        if (course.cafes.isNotEmpty() || course.food.isNotEmpty()) {
            item {
                MapToggleChip(label = "음식점·카페", iconRes = R.drawable.ic_restaurant, selected = showFoodCafe, selectedColor = FoodMarkerOrange, onClick = onToggleFoodCafe)
            }
        }
        if (course.moreAttractions.isNotEmpty()) {
            item {
                MapToggleChip(label = "관광명소", iconRes = R.drawable.ic_attraction, selected = showAttractions, selectedColor = AttractionMarkerGreen, onClick = onToggleAttractions)
            }
        }
        if (course.stays.isNotEmpty()) {
            item {
                MapToggleChip(label = "숙소", iconRes = R.drawable.ic_lodging, selected = showStay, selectedColor = StayMarkerBlue, onClick = onToggleStay)
            }
        }
    }
}

@Composable
private fun MapCategoryChipRow(
    showHospitals: Boolean,
    isLoadingHospitals: Boolean,
    onToggleHospitals: () -> Unit,
    showMarts: Boolean,
    isLoadingMarts: Boolean,
    onToggleMarts: () -> Unit,
    showFoodCafe: Boolean,
    onToggleFoodCafe: () -> Unit,
    showAttractions: Boolean,
    onToggleAttractions: () -> Unit,
    showStay: Boolean,
    onToggleStay: () -> Unit,
    showCulture: Boolean,
    onToggleCulture: () -> Unit,
    showShopping: Boolean,
    onToggleShopping: () -> Unit,
    showPharmacies: Boolean,
    isLoadingPharmacies: Boolean,
    onTogglePharmacies: () -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            MapToggleChip(
                label = "응급실",
                iconRes = R.drawable.ic_hospital,
                selected = showHospitals,
                isLoading = isLoadingHospitals,
                selectedColor = HospitalMarkerRed,
                onClick = onToggleHospitals
            )
        }
        item {
            MapToggleChip(
                label = "마트",
                iconRes = R.drawable.ic_mart,
                selected = showMarts,
                isLoading = isLoadingMarts,
                selectedColor = MartMarkerOrange,
                onClick = onToggleMarts
            )
        }
        item {
            MapToggleChip(
                label = "음식점·카페",
                iconRes = R.drawable.ic_restaurant,
                selected = showFoodCafe,
                selectedColor = FoodMarkerOrange,
                onClick = onToggleFoodCafe
            )
        }
        item {
            MapToggleChip(
                label = "관광명소",
                iconRes = R.drawable.ic_attraction,
                selected = showAttractions,
                selectedColor = AttractionMarkerGreen,
                onClick = onToggleAttractions
            )
        }
        item {
            MapToggleChip(
                label = "숙소",
                iconRes = R.drawable.ic_lodging,
                selected = showStay,
                selectedColor = StayMarkerBlue,
                onClick = onToggleStay
            )
        }
        item {
            MapToggleChip(
                label = "문화시설",
                iconRes = R.drawable.ic_culture,
                selected = showCulture,
                selectedColor = CultureMarkerPurple,
                onClick = onToggleCulture
            )
        }
        item {
            MapToggleChip(
                label = "쇼핑",
                iconRes = R.drawable.ic_shopping,
                selected = showShopping,
                selectedColor = ShoppingMarkerOrange,
                onClick = onToggleShopping
            )
        }
        item {
            MapToggleChip(
                label = "약국",
                iconRes = R.drawable.ic_pharmacy,
                selected = showPharmacies,
                isLoading = isLoadingPharmacies,
                selectedColor = PharmacyMarkerTeal,
                onClick = onTogglePharmacies
            )
        }
    }
}

@Composable
private fun MapToggleChip(
    label: String,
    selected: Boolean,
    iconRes: Int? = null, // 🔧 emoji: String? → iconRes: Int?
    isLoading: Boolean = false,
    selectedColor: Color = AccentGreen,
    onClick: () -> Unit
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) selectedColor else Color.White,
        animationSpec = tween(180),
        label = "chipBackground"
    )
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(backgroundColor)
            .border(
                width = 1.dp,
                color = if (selected) selectedColor else Color(0xFFE0E0DA),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(12.dp),
                strokeWidth = 2.dp,
                color = if (selected) Color.White else TextGray
            )
            Spacer(modifier = Modifier.width(4.dp))
        } else if (iconRes != null) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                colorFilter = ColorFilter.tint(if (selected) Color.White else selectedColor),
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = KongiFontFamily,
            color = if (selected) Color.White else TextDark
        )
    }
}

@Composable
private fun HospitalTogglePill(label: String, selected: Boolean, isLoading: Boolean = false, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .border(width = 1.dp, color = if (selected) AccentGreen else Color(0xFFD8D8D2), shape = RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(12.dp),
                strokeWidth = 2.dp,
                color = if (selected) AccentGreenDark else TextGray
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, fontFamily = KongiFontFamily, color = if (selected) AccentGreenDark else TextDark)
    }
}

/** 리스트를 여는 드롭다운 필터 알약 하나 */
@Composable
internal fun DropdownPill(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .border(width = 1.dp, color = Color(0xFFD8D8D2), shape = RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, fontFamily = KongiFontFamily, color = TextDark)
        Spacer(modifier = Modifier.width(2.dp))
        Icon(imageVector = Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = TextDark, modifier = Modifier.size(16.dp))
    }
}

/** 병원/화장실 토글 하나(아이콘 + 라벨) */
@Composable
private fun MapCircleToggle(
    label: String,
    selected: Boolean,
    iconRes: Int? = null, // 🔧 emoji: String? → iconRes: Int?
    iconTint: Color = AccentGreenDark,
    isLoading: Boolean = false,
    standalone: Boolean = true,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .alpha(if (enabled) 1f else 0.35f)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(if (standalone) 48.dp else 28.dp)
                .let {
                    if (standalone) it.shadow(elevation = 3.dp, shape = CircleShape).clip(CircleShape).background(Color.White) else it
                },
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = if (selected) AccentGreenDark else TextGray)
            } else if (iconRes != null) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(if (selected) iconTint else TextGray),
                    modifier = Modifier.size(if (standalone) 18.dp else 16.dp)
                )
            }
        }
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = KongiFontFamily,
            color = if (selected) TextDark else TextGray,
            modifier = Modifier.offset(y = (-7).dp)
        )
    }
}

/** [BigInfoCard]의 영업/진료 상태 줄 색깔 */
private fun statusColor(status: String): Color =
    if (status.contains("영업중") || status.contains("진료중") || status.contains("24시간") || status.contains("분만가능")) {
        AccentGreenDark
    } else {
        ErrorRed
    }

/** 지도 탭에서 장소 하나를 보여주는 공용 카드 */
@Composable
private fun BigInfoCard(
    imageUrl: String?,
    placeholderIconRes: Int,
    placeholderTint: Color,
    title: String,
    distanceText: String?,
    addressLine: String,
    statusText: String?,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onShowOnMap: () -> Unit,
    onDirections: (() -> Unit)?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val cardScale by animateFloatAsState(targetValue = if (pressed) 0.97f else 1f, animationSpec = tween(120), label = "cardPressScale")
    Column(
        modifier = modifier
            .scale(cardScale)
            .fillMaxWidth()
            .shadow(elevation = 3.dp, shape = RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        // 사진 높이를 16:9 전체가 아니라 낮은 고정 높이(100dp)로 줄여서 카드가 너무 커지지 않게 한다
        if (imageUrl == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .background(placeholderTint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = placeholderIconRes),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(placeholderTint),
                    modifier = Modifier.size(32.dp)
                )
            }
        } else {
            AsyncImage(
                model = imageUrl,
                contentDescription = title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                contentScale = ContentScale.Crop
            )
        }
        Column(modifier = Modifier.padding(12.dp)) {
            // 이름이 길면 두 줄까지 그대로 보여주고, 그만큼 아이콘들은 Top 정렬로 맞췄다
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = title,
                    style = AppTextStyles.cardTitle,
                    color = TextDark,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Image(
                    painter = painterResource(id = if (isFavorite) R.drawable.ic_fill_heart else R.drawable.ic_heart),
                    contentDescription = if (isFavorite) "저장됨" else "저장하기",
                    colorFilter = ColorFilter.tint(if (isFavorite) ErrorRed else TextGray),
                    modifier = Modifier
                        .size(18.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onToggleFavorite
                        )
                )
                Spacer(modifier = Modifier.width(10.dp))
                Image(
                    painter = painterResource(id = R.drawable.ic_map_pin),
                    contentDescription = "지도에서 보기",
                    colorFilter = ColorFilter.tint(TextGray),
                    modifier = Modifier
                        .size(18.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onShowOnMap
                        )
                )
                if (onDirections != null) {
                    Spacer(modifier = Modifier.width(10.dp))
                    Image(
                        painter = painterResource(id = R.drawable.ic_route),
                        contentDescription = "길찾기",
                        colorFilter = ColorFilter.tint(TextGray),
                        modifier = Modifier
                            .size(18.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onDirections
                            )
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = buildString {
                    if (distanceText != null) append("$distanceText · ")
                    append(addressLine.ifBlank { "주소 정보 없음" })
                },
                style = AppTextStyles.caption,
                color = TextGray
            )
            if (statusText != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = statusText,
                    style = AppTextStyles.caption,
                    color = statusColor(statusText)
                )
            }
        }
    }
}

/** 내 현위치 ~ 장소 좌표 거리를 "1.2km"/"350m" 형태로. 좌표가 없으면 null */
private fun distanceLabel(myLocation: Pair<Double, Double>?, lat: Double?, lon: Double?): String? {
    val (myLat, myLon) = myLocation ?: return null
    if (lat == null || lon == null) return null
    val km = distanceKm(myLat, myLon, lat, lon)
    return if (km < 1.0) "${(km * 1000).roundToInt()}m" else "${(km * 10).roundToInt() / 10.0}km"
}

/** 병원/약국/마트 카드 주소를 짧게 줄인다 */
private fun simplifyAddress(address: String): String =
    address.replace(Regex("""\s*\([^)]*\)\s*$"""), "").trim().ifBlank { address }

/** 카카오맵 길찾기(도착지) 웹 링크를 연다 */
private fun openDirections(context: android.content.Context, lat: Double, lon: Double, name: String) {
    try {
        val uri = android.net.Uri.parse("https://map.kakao.com/link/to/${android.net.Uri.encode(name)},$lat,$lon")
        context.startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, uri))
    } catch (e: Exception) {
        // 지도 앱/브라우저가 전혀 없는 등 극히 드문 경우 — 조용히 무시
    }
}

/** 지도 탭에서 관광명소/음식점/숙소 등([TourPlace]) 하나를 [BigInfoCard]로 보여준다 */
@Composable
private fun MapPlaceListCard(
    place: TourPlace,
    detail: TourPlaceDetail?,
    myLocation: Pair<Double, Double>?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onShowOnMap: () -> Unit
) {
    val context = LocalContext.current
    var isFavorite by remember(place.id) { mutableStateOf(FavoritesStore.isFavorite(context, place.id)) }
    val (placeholderIconRes, placeholderTint) = categoryPlaceholderStyleForContentType(place.contentTypeId, place.subCategory)
    BigInfoCard(
        imageUrl = place.imageUrl,
        placeholderIconRes = placeholderIconRes,
        placeholderTint = placeholderTint,
        title = place.title,
        distanceText = distanceLabel(myLocation, place.latitude, place.longitude),
        addressLine = place.address,
        statusText = businessHoursStatus(detail?.useTime),
        isFavorite = isFavorite,
        onToggleFavorite = {
            isFavorite = FavoritesStore.toggle(
                context,
                FavoritePlace(
                    id = place.id,
                    contentTypeId = place.contentTypeId,
                    title = place.title,
                    address = place.address,
                    imageUrl = place.imageUrl,
                    latitude = place.latitude,
                    longitude = place.longitude,
                    sourceType = null
                )
            )
        },
        onShowOnMap = onShowOnMap,
        onDirections = place.latitude?.let { lat -> place.longitude?.let { lon -> { openDirections(context, lat, lon, place.title) } } },
        modifier = modifier,
        onClick = onClick
    )
}

/** 지도 탭에서 병원 하나를 [SmallInfoCard]로 보여준다 */
@Composable
private fun HospitalListCard(
    hospital: com.example.baby_trip_finall.data.hospital.HospitalMarker,
    detail: com.example.baby_trip_finall.data.hospital.HospitalDetail?,
    myLocation: Pair<Double, Double>?,
    // 실시간 분만 수용가능정보
    deliveryCapacity: com.example.baby_trip_finall.data.hospital.DeliveryCapacity? = null,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onShowOnMap: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var isFavorite by remember(hospital.id) {
        mutableStateOf(
            FavoritesStore.isFavorite(
                context,
                hospital.id
            )
        )
    }
    SmallInfoCard(
        iconRes = R.drawable.ic_hospital,
        iconTint = HospitalMarkerRed,
        title = hospital.name,
        distanceText = distanceLabel(myLocation, hospital.latitude, hospital.longitude),
        addressLine = simplifyAddress(hospital.address),
        statusText = run {
            val regular = detail?.let {
                com.example.baby_trip_finall.data.hospital.HospitalRepository.businessStatus(it)
            }
            val hasEr = detail?.hasEmergencyRoom == true
            val deliveryText = when {
                deliveryCapacity?.normalDelivery == true || deliveryCapacity?.highRiskDelivery == true -> "분만가능"
                deliveryCapacity != null &&
                        deliveryCapacity.normalDelivery == false && deliveryCapacity.highRiskDelivery == false -> "분만불가"

                else -> null
            }
            listOfNotNull(
                regular,
                if (hasEr) "응급실 24시간" else null,
                deliveryText
            ).joinToString(" · ").ifBlank { null }
        },
        isFavorite = isFavorite,
        onToggleFavorite = {
            isFavorite = FavoritesStore.toggle(
                context,
                FavoritePlace(
                    id = hospital.id,
                    contentTypeId = FAVORITE_SOURCE_HOSPITAL,
                    title = hospital.name,
                    address = hospital.address,
                    imageUrl = null,
                    latitude = hospital.latitude,
                    longitude = hospital.longitude,
                    sourceType = FAVORITE_SOURCE_HOSPITAL
                )
            )
        },
        onDirections = {
            openDirections(
                context,
                hospital.latitude,
                hospital.longitude,
                hospital.name
            )
        },
        onShowOnMap = onShowOnMap,
        modifier = modifier,
        onClick = onClick
    )
}

/** 지도 탭에서 마트/편의점/약국 하나를 [SmallInfoCard]로 보여준다 */
@Composable
private fun MartListCard(
    mart: com.example.baby_trip_finall.data.mart.MartSpot,
    myLocation: Pair<Double, Double>?,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onShowOnMap: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var isFavorite by remember(mart.id) { mutableStateOf(FavoritesStore.isFavorite(context, mart.id)) }
    val isConvenience = mart.category == com.example.baby_trip_finall.data.mart.MartCategory.CONVENIENCE
    val isPharmacy = mart.category == com.example.baby_trip_finall.data.mart.MartCategory.PHARMACY
    val (iconRes, iconTint) = when (mart.category) {
        com.example.baby_trip_finall.data.mart.MartCategory.CONVENIENCE -> R.drawable.ic_convenience to ConvenienceMarkerGreen
        com.example.baby_trip_finall.data.mart.MartCategory.SUPERMARKET -> R.drawable.ic_mart to MartMarkerOrange
        com.example.baby_trip_finall.data.mart.MartCategory.PRODUCE -> R.drawable.ic_produce to ProduceMarkerLightGreen
        com.example.baby_trip_finall.data.mart.MartCategory.MARKET -> R.drawable.ic_mart to MartMarkerOrange // 🔧 마트와 통일
        com.example.baby_trip_finall.data.mart.MartCategory.PHARMACY -> R.drawable.ic_pharmacy to PharmacyMarkerTeal
    }
    SmallInfoCard(
        iconRes = iconRes,
        iconTint = iconTint,
        title = mart.name,
        distanceText = distanceLabel(myLocation, mart.latitude, mart.longitude),
        addressLine = simplifyAddress(mart.address),
        statusText = if (isConvenience) "24시간" else mart.businessStatus,
        isFavorite = isFavorite,
        onToggleFavorite = {
            isFavorite = FavoritesStore.toggle(
                context,
                FavoritePlace(
                    id = mart.id,
                    contentTypeId = if (isPharmacy) FAVORITE_SOURCE_PHARMACY else FAVORITE_SOURCE_MART,
                    title = mart.name,
                    address = mart.address,
                    imageUrl = null,
                    latitude = mart.latitude,
                    longitude = mart.longitude,
                    sourceType = if (isPharmacy) FAVORITE_SOURCE_PHARMACY else FAVORITE_SOURCE_MART
                )
            )
        },
        onDirections = { openDirections(context, mart.latitude, mart.longitude, mart.name) },
        onShowOnMap = onShowOnMap,
        modifier = modifier,
        onClick = onClick
    )
}

@Composable
private fun MapPlacePreviewCard(
    place: TourPlace,
    modifier: Modifier = Modifier,
    sourceType: String? = null,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    var isFavorite by remember(place.id) {
        mutableStateOf(FavoritesStore.isFavorite(context, place.id))
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (place.imageUrl != null) CardBackgroundGray else AccentGreenSoft),
            contentAlignment = Alignment.Center
        ) {
            if (place.imageUrl != null) {
                AsyncImage(
                    model = place.imageUrl,
                    contentDescription = place.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(text = placeholderEmojiFor(place.contentTypeId), fontSize = 20.sp,fontFamily = KongiFontFamily)
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(text = place.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextDark, maxLines = 1,fontFamily = KongiFontFamily)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = place.address.ifBlank { "주소 정보 없음" },
                fontSize = 12.sp,
                fontFamily = KongiFontFamily,
                color = TextGray,
                maxLines = 1
            )
        }

        Image(
            painter = painterResource(id = if (isFavorite) R.drawable.ic_fill_heart else R.drawable.ic_heart),
            contentDescription = if (isFavorite) "저장됨" else "저장하기",
            colorFilter = ColorFilter.tint(if (isFavorite) ErrorRed else TextGray),
            modifier = Modifier
                .size(22.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    isFavorite = FavoritesStore.toggle(
                        context,
                        FavoritePlace(
                            id = place.id,
                            contentTypeId = place.contentTypeId,
                            title = place.title,
                            address = place.address,
                            imageUrl = place.imageUrl,
                            latitude = place.latitude,
                            longitude = place.longitude,
                            sourceType = sourceType
                        )
                    )
                }
        )
    }
}

@Composable
private fun RestroomMarkerPreviewCard(restroom: com.example.baby_trip_finall.data.tour.RestroomMapMarker, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 3.dp, shape = RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_restroom),
            contentDescription = null,
            colorFilter = ColorFilter.tint(RestroomMarkerBlue),
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = restroom.name, style = AppTextStyles.cardTitle, color = TextDark)
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = restroom.address, style = AppTextStyles.caption, color = TextGray)
        }
        // 화장실은 상세페이지도, 저장(하트)도 없다
        Spacer(modifier = Modifier.width(8.dp))
        Image(
            painter = painterResource(id = R.drawable.ic_route),
            contentDescription = "길찾기",
            colorFilter = ColorFilter.tint(TextGray),
            modifier = Modifier
                .size(22.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { openDirections(context, restroom.latitude, restroom.longitude, restroom.name) }
        )
    }
}

/** 화장실을 지도 위에 떠 있는 카드로 보여준다(하단 시트 안 씀) */
@Composable
private fun RestroomFloatingPreview(
    restrooms: List<com.example.baby_trip_finall.data.tour.RestroomMapMarker>,
    myLocation: Pair<Double, Double>?,
    onDismiss: () -> Unit,
    // 카드가 떠 있는 채로 지도를 다른 데로 옮겨놨다가 이 카드를 다시 누르면 그 화장실 위치로 다시 이동한다
    onCardClick: (com.example.baby_trip_finall.data.tour.RestroomMapMarker) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 6.dp, shape = RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(
                start = 14.dp,
                top = if (restrooms.size > 1) 8.dp else 4.dp,
                end = 8.dp,
                bottom = if (restrooms.size > 1) 0.dp else 0.dp
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (restrooms.size > 1) {
                Text(
                    text = "이 건물 화장실 ${restrooms.size}곳 · 좌우로 넘겨보세요",
                    fontSize = 11.sp,
                    fontFamily = KongiFontFamily,
                    color = TextGray,
                    modifier = Modifier.weight(1f)
                )
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
            Image(
                painter = painterResource(id = R.drawable.ic_x),
                contentDescription = "닫기",
                colorFilter = ColorFilter.tint(TextGray),
                modifier = Modifier
                    .size(16.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )
        }
        if (restrooms.size == 1) {
            RestroomFloatingCardContent(restroom = restrooms.first(), myLocation = myLocation, onClick = { onCardClick(restrooms.first()) })
        } else {
            Column(modifier = Modifier.fillMaxWidth()) {
                val pagerState = rememberPagerState(initialPage = 0) { restrooms.size }
                HorizontalPager(state = pagerState, modifier = Modifier.fillMaxWidth()) { page ->
                    RestroomFloatingCardContent(restroom = restrooms[page], myLocation = myLocation, onClick = { onCardClick(restrooms[page]) })
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    repeat(restrooms.size) { index ->
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 2.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (pagerState.currentPage == index) AccentGreen else CardBackgroundGray)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RestroomFloatingCardContent(
    restroom: com.example.baby_trip_finall.data.tour.RestroomMapMarker,
    myLocation: Pair<Double, Double>?,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(start = 16.dp, end = 14.dp, bottom = 16.dp, top = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_restroom),
            contentDescription = null,
            colorFilter = ColorFilter.tint(RestroomMarkerBlue),
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = restroom.name, style = AppTextStyles.cardTitle, color = TextDark)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = buildString {
                    distanceLabel(myLocation, restroom.latitude, restroom.longitude)?.let { append("$it · ") }
                    append(restroom.address)
                },
                style = AppTextStyles.caption,
                color = TextGray
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Image(
            painter = painterResource(id = R.drawable.ic_route),
            contentDescription = "길찾기",
            colorFilter = ColorFilter.tint(TextGray),
            modifier = Modifier
                .size(22.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { openDirections(context, restroom.latitude, restroom.longitude, restroom.name) }
        )
    }
}

/** 전시회를 지도 위에 떠 있는 카드로 보여준다 */
@Composable
private fun ExhibitionFloatingPreview(
    marker: ExhibitionMapMarker,
    onDismiss: () -> Unit,
    onCardClick: () -> Unit
) {
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 6.dp, shape = RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 14.dp, top = 8.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (marker.exhibitions.size > 1) {
                    "${marker.institution} · 지금 하는 전시 ${marker.exhibitions.size}개"
                } else {
                    marker.institution
                },
                style = AppTextStyles.caption,
                color = TextGray,
                modifier = Modifier.weight(1f)
            )
            Image(
                painter = painterResource(id = R.drawable.ic_x),
                contentDescription = "닫기",
                colorFilter = ColorFilter.tint(TextGray),
                modifier = Modifier
                    .size(18.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )
        }
        if (marker.exhibitions.size == 1) {
            ExhibitionFloatingCardContent(exhibition = marker.exhibitions.first(), context = context, onClick = onCardClick)
        } else {
            val pagerState = rememberPagerState(initialPage = 0) { marker.exhibitions.size }
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxWidth()) { page ->
                ExhibitionFloatingCardContent(exhibition = marker.exhibitions[page], context = context, onClick = onCardClick)
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(marker.exhibitions.size) { index ->
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 2.dp)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (pagerState.currentPage == index) AccentGreen else CardBackgroundGray)
                    )
                }
            }
        }
    }
}

@Composable
private fun ExhibitionFloatingCardContent(
    exhibition: com.example.baby_trip_finall.data.culture.Exhibition,
    context: android.content.Context,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(start = 16.dp, end = 14.dp, bottom = 16.dp, top = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_exhibition),
            contentDescription = null,
            colorFilter = ColorFilter.tint(ExhibitionMarkerPurple),
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = exhibition.title,
                style = AppTextStyles.cardTitle,
                color = TextDark,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (exhibition.periodText != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = exhibition.periodText,
                    style = AppTextStyles.caption,
                    color = AccentGreenDark
                )
            }
        }
        if (exhibition.detailUrl != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Image(
                painter = painterResource(id = R.drawable.ic_link),
                contentDescription = "링크",
                colorFilter = ColorFilter.tint(TextGray),
                modifier = Modifier
                    .size(22.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        try {
                            context.startActivity(
                                android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(exhibition.detailUrl))
                            )
                        } catch (e: Exception) {
                            // 링크가 이상한 극히 드문 경우 — 조용히 무시
                        }
                    }
            )
        }
    }
}

/** 사고구역을 지도 위에 떠 있는 카드로 보여준다 */
@Composable
private fun BicycleZoneFloatingPreview(
    zone: com.example.baby_trip_finall.data.traffic.BicycleAccidentZone,
    onDismiss: () -> Unit,
    onCardClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 6.dp, shape = RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onCardClick
                )
                .padding(start = 16.dp, end = 40.dp, bottom = 16.dp, top = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_bike),
                contentDescription = null,
                colorFilter = ColorFilter.tint(ErrorRed),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(text = "자전거 사고 다발 구역", style = AppTextStyles.cardTitle, color = TextDark)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = zone.spotName.ifBlank { "지점 정보 없음" }, style = AppTextStyles.caption, color = TextGray)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "최근 1년간 사고 ${zone.occurrenceCount}건, 보행 시 주의하세요!", style = AppTextStyles.caption, color = ErrorRed)
            }
        }
        Image(
            painter = painterResource(id = R.drawable.ic_x),
            contentDescription = "닫기",
            colorFilter = ColorFilter.tint(TextGray),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .size(18.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
        )
    }
}

/** 병원/마트/약국처럼 사진이 없는 업종용 작은 카드 */
@Composable
private fun SmallInfoCard(
    iconRes: Int,
    iconTint: Color,
    title: String,
    distanceText: String?,
    addressLine: String,
    statusText: String?,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onDirections: (() -> Unit)?,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onShowOnMap: (() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val cardScale by animateFloatAsState(targetValue = if (pressed && onClick != null) 0.97f else 1f, animationSpec = tween(120), label = "smallCardPressScale")
    Row(
        modifier = modifier
            .scale(cardScale)
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .let {
                if (onClick != null) it.clickable(interactionSource = interactionSource, indication = null, onClick = onClick) else it
            }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                colorFilter = ColorFilter.tint(iconTint),
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = title,
                    style = AppTextStyles.cardTitle,
                    color = TextDark,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Image(
                    painter = painterResource(id = if (isFavorite) R.drawable.ic_fill_heart else R.drawable.ic_heart),
                    contentDescription = if (isFavorite) "저장됨" else "저장하기",
                    colorFilter = ColorFilter.tint(if (isFavorite) ErrorRed else TextGray),
                    modifier = Modifier
                        .size(20.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onToggleFavorite
                        )
                )
                if (onShowOnMap != null) {
                    Spacer(modifier = Modifier.width(10.dp))
                    Image(
                        painter = painterResource(id = R.drawable.ic_map_pin),
                        contentDescription = "지도에서 보기",
                        colorFilter = ColorFilter.tint(TextGray),
                        modifier = Modifier
                            .size(20.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onShowOnMap
                            )
                    )
                }
                if (onDirections != null) {
                    Spacer(modifier = Modifier.width(10.dp))
                    Image(
                        painter = painterResource(id = R.drawable.ic_route),
                        contentDescription = "길찾기",
                        colorFilter = ColorFilter.tint(TextGray),
                        modifier = Modifier
                            .size(20.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onDirections
                            )
                    )
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            Row {
                if (distanceText != null) {
                    Text(text = distanceText, fontSize = 12.sp, fontFamily = KongiFontFamily, color = TextGray)
                    Text(text = " · ", fontSize = 12.sp, color = TextGray)
                }
                Text(
                    text = addressLine,
                    fontSize = 12.sp,
                    fontFamily = KongiFontFamily,
                    color = TextGray,
                    letterSpacing = (-0.3).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (statusText != null) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = statusText,
                    fontSize = 12.sp,
                    fontFamily = KongiFontFamily,
                    color = statusColor(statusText),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/** "🚲 자전거 사고 다발 구역" 원을 탭했을 때 뜨는 간단한 정보 카드 */
@Composable
private fun BicycleZonePreviewCard(zone: com.example.baby_trip_finall.data.traffic.BicycleAccidentZone, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 3.dp, shape = RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_bike),
            contentDescription = null,
            colorFilter = ColorFilter.tint(ErrorRed),
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = "자전거 사고 다발 구역", style = AppTextStyles.cardTitle, color = TextDark)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = zone.spotName.ifBlank { "지점 정보 없음" }, style = AppTextStyles.caption, color = TextGray)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = "최근 1년간 사고 ${zone.occurrenceCount}건, 보행 시 주의하세요!", style = AppTextStyles.caption, color = ErrorRed)
        }
    }
}

/** LazyColumn의 key용 — 카테고리별 id에 접두어를 붙여 겹치지 않게 한다 */
/** "테마"/"숙소 유형" 필터 버튼에 보여줄 글자 */
internal fun filterButtonLabel(defaultLabel: String, allSelectedLabel: String, allOptions: List<String>, active: Set<String>): String = when {
    active.isEmpty() || active.size == allOptions.size -> allSelectedLabel
    active.size == 1 -> active.first()
    else -> {
        val first = allOptions.firstOrNull { it in active } ?: active.first()
        "$first 외 ${active.size - 1}"
    }
}

private val ColorHospital = Color(0xFFE5484D)     // 응급실 - 레드
private val ColorMart = Color(0xFFFF9F1C)         // 마트/시장 - 오렌지
private val ColorConvenience = Color(0xFF2EC4B6)  // 편의점 - 틸
private val ColorProduce = Color(0xFF639922)      // 과일·채소 - 그린
private val ColorPharmacy = Color(0xFFD4537E)     // 약국 - 핑크
private val ColorRestaurant = Color(0xFFD85A30)   // 음식점·카페 - 코랄
private val ColorAttraction = Color(0xFF3A9E6F)   // 관광명소 - 메인그린
private val ColorLodging = Color(0xFF185FA5)      // 숙소 - 블루
private val ColorCulture = Color(0xFF534AB7)      // 문화시설 - 퍼플
private val ColorShopping = Color(0xFF993556)     // 쇼핑 - 로즈

private fun MapSelection.stableId(): String = when (this) {
    is MapSelection.Place -> "place:${place.id}"
    is MapSelection.Hospital -> "hosp:${hospital.id}"
    is MapSelection.Restroom -> "wc:${restroom.id}"
    is MapSelection.Favorite -> "fav:${favorite.id}"
    is MapSelection.BicycleZone -> "bike:${zone.id}"
    is MapSelection.Mart -> "mart:${mart.id}"
    is MapSelection.ClusterGroup -> tag
}

/** 이 항목 하나를 화면에 보여줄 이름/부제(주소 등) — ClusterGroup 목록 한 줄에 쓴다 */
private fun MapSelection.displayNameAndSubtitle(): Pair<String, String?> = when (this) {
    is MapSelection.Place -> place.title to place.address
    is MapSelection.Hospital -> hospital.name to hospital.address
    is MapSelection.Restroom -> restroom.name to restroom.address
    is MapSelection.Favorite -> favorite.title to favorite.address
    is MapSelection.BicycleZone -> zone.spotName to null
    is MapSelection.Mart -> mart.name to mart.address
    is MapSelection.ClusterGroup -> categoryLabel to null
}

/** [MapSelection.ClusterGroup] 안의 항목 하나가 어떤 종류인지 한눈에 보여줄 이모지 */
private fun MapSelection.clusterItemEmoji(): String = when (this) {
    is MapSelection.Place -> "📍"
    is MapSelection.Hospital -> "🏥"
    is MapSelection.Restroom -> "🚻"
    is MapSelection.Favorite -> "❤️"
    is MapSelection.BicycleZone -> "🚲"
    is MapSelection.Mart -> if (mart.category == com.example.baby_trip_finall.data.mart.MartCategory.SUPERMARKET) "🛒" else "🏪"
    is MapSelection.ClusterGroup -> "📍"
}

@Composable
private fun CompactClusterItemRow(item: MapSelection, onClick: () -> Unit) {
    val (name, subtitle) = item.displayNameAndSubtitle()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CardBackgroundGray)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = item.clusterItemEmoji(), fontSize = 18.sp)
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = name.ifBlank { "이름 정보 없음" }, fontSize = 13.sp, fontFamily = KongiFontFamily,fontWeight = FontWeight.SemiBold, color = TextDark)
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = subtitle, style = AppTextStyles.label, color = TextGray)
            }
        }
    }
}

/** "+N개" 클러스터 배지를 탭했을 때 뜨는 목록 카드 */
@Composable
private fun ClusterGroupPreviewCard(
    group: MapSelection.ClusterGroup,
    myLocation: Pair<Double, Double>?,
    placeDetailCache: Map<String, TourPlaceDetail?>,
    hospitalDetailCache: Map<String, com.example.baby_trip_finall.data.hospital.HospitalDetail?>,
    deliveryCapacityCache: Map<String, com.example.baby_trip_finall.data.hospital.DeliveryCapacity?> = emptyMap(),
    modifier: Modifier = Modifier,
    onPlaceClick: (TourPlace) -> Unit,
    onSelectOnMap: (MapSelection) -> Unit
) {
    Column(modifier = modifier) {
        Text(
            text = "총 ${group.items.size}건 · ${group.categoryLabel}",
            fontSize = 14.sp,
            fontFamily = KongiFontFamily,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )
        Spacer(modifier = Modifier.height(8.dp))
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(group.items, key = { it.stableId() }) { item ->
                when (item) {
                    is MapSelection.Place -> MapPlaceListCard(
                        place = item.place,
                        detail = placeDetailCache[item.place.id],
                        myLocation = myLocation,
                        onClick = { onPlaceClick(item.place) },
                        onShowOnMap = { onSelectOnMap(item) }
                    )
                    is MapSelection.Hospital -> HospitalListCard(
                        hospital = item.hospital,
                        detail = hospitalDetailCache[item.hospital.id],
                        myLocation = myLocation,
                        deliveryCapacity = deliveryCapacityCache[item.hospital.id],
                        onClick = { onSelectOnMap(item) },
                        onShowOnMap = { onSelectOnMap(item) }
                    )
                    is MapSelection.Mart -> MartListCard(
                        mart = item.mart,
                        myLocation = myLocation,
                        onClick = { onSelectOnMap(item) },
                        onShowOnMap = { onSelectOnMap(item) }
                    )
                    else -> CompactClusterItemRow(item = item, onClick = { onSelectOnMap(item) })
                }
            }
        }
    }
}

/** 지도 탭의 "테마"(관광명소)/"숙소 유형"(숙소) 필터 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MapThemeFilterSheet(
    title: String,
    allOptions: List<String>,
    activeFilters: Set<String>,
    onToggle: (String) -> Unit,
    onToggleAll: (List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val safeToggle: (String) -> Unit = { option ->
        if (activeFilters.size == allOptions.size) {
            // "전체" 상태에서 하나만 고르고 싶을 때, 나머지를 일일이 다 꺼야 하는 게 번거롭다는 지적
            (allOptions - option).forEach { onToggle(it) }
        } else {
            val wouldClearLast = option in activeFilters && activeFilters.size <= 1
            if (!wouldClearLast) onToggle(option)
        }
    }
    val safeToggleAll: () -> Unit = {
        if (activeFilters.size != allOptions.size) onToggleAll(allOptions)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = title, fontSize = 18.sp, fontFamily = KongiFontFamily, fontWeight = FontWeight.Bold, color = TextDark)
                IconButton(onClick = onDismiss) {
                    Image(painter = painterResource(id = R.drawable.ic_x), contentDescription = "닫기", colorFilter = ColorFilter.tint(TextDark), modifier = Modifier.size(24.dp))
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { safeToggleAll() }
                    .padding(vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = activeFilters.size == allOptions.size,
                    onCheckedChange = { safeToggleAll() },
                    colors = CheckboxDefaults.colors(checkedColor = AccentGreen)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "전체", fontSize = 15.sp, fontWeight = FontWeight.SemiBold,fontFamily = KongiFontFamily, color = TextDark)
            }
            HorizontalDivider(color = CardBackgroundGray)
            Spacer(modifier = Modifier.height(4.dp))
            allOptions.chunked(2).forEach { rowOptions ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    rowOptions.forEach { option ->
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { safeToggle(option) }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = option in activeFilters,
                                onCheckedChange = { safeToggle(option) },
                                colors = CheckboxDefaults.colors(checkedColor = AccentGreen)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = option, fontSize = 15.sp, fontFamily = KongiFontFamily,color = TextDark)
                        }
                    }
                    if (rowOptions.size < 2) Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun PlaceholderTabContent(title: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "$title 화면 준비중이에요", color = TextGray, fontFamily = KongiFontFamily,fontSize = 14.sp)
    }
}

// 새 위치를 기다리는 최대 시간 — 이보다 오래 걸리면 그냥 캐시값으로 대체한다
private const val FRESH_LOCATION_TIMEOUT_MS = 8_000L

/** 지금 위치를 읽어온다 */
@SuppressLint("MissingPermission")
internal suspend fun fetchCurrentLocation(context: android.content.Context): Location? =
    withContext(Dispatchers.IO) {
        try {
            val locationManager =
                context.getSystemService(android.content.Context.LOCATION_SERVICE) as? LocationManager
                    ?: return@withContext null

            val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
                .filter { locationManager.isProviderEnabled(it) }
            if (providers.isEmpty()) return@withContext null

            val fresh = withTimeoutOrNull(FRESH_LOCATION_TIMEOUT_MS) {
                suspendCancellableCoroutine<Location?> { cont ->
                    val listener = object : android.location.LocationListener {
                        override fun onLocationChanged(location: Location) {
                            runCatching { locationManager.removeUpdates(this) }
                            if (cont.isActive) cont.resume(location) {}
                        }
                        @Deprecated("Deprecated in Java", ReplaceWith(""))
                        override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) {}
                        override fun onProviderEnabled(provider: String) {}
                        override fun onProviderDisabled(provider: String) {}
                    }
                    cont.invokeOnCancellation { runCatching { locationManager.removeUpdates(listener) } }
                    providers.forEach { provider ->
                        locationManager.requestLocationUpdates(provider, 0L, 0f, listener, Looper.getMainLooper())
                    }
                }
            }
            fresh ?: providers.firstNotNullOfOrNull { locationManager.getLastKnownLocation(it) }
        } catch (e: Exception) {
            null
        }
    }

/** 좌표를 Geocoder로 시/군/구 단위 지명으로 바꾼다 */
private suspend fun geocodeAddressWithRetry(
    context: android.content.Context,
    lat: Double,
    lon: Double,
    attempts: Int = 2
): Address? {
    repeat(attempts) { attempt ->
        try {
            val geocoder = Geocoder(context, Locale.KOREA)
            @Suppress("DEPRECATION")
            geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()?.let { return it }
        } catch (e: Exception) {
        }
        if (attempt < attempts - 1) delay(250)
    }
    return null
}

private val PROVINCE_LEVEL_SUFFIXES = listOf("특별자치시", "특별시", "광역시")

private fun isProvinceLevelName(name: String, province: String?) =
    name == province || PROVINCE_LEVEL_SUFFIXES.any { name.endsWith(it) }

private fun addressLineTokens(address: Address): List<String> =
    address.getAddressLine(0)?.split(" ", "\n").orEmpty()

/** "시/도 + 시/군/구" 두 토큰 형식으로 위치 이름을 만든다 */
internal suspend fun geocodeLocationName(context: android.content.Context, location: Location): String? =
    withContext(Dispatchers.IO) {
        val kakao = com.example.baby_trip_finall.data.location.KakaoLocalRepository
            .reverseGeocode(location.latitude, location.longitude)
            .getOrNull()
        if (kakao != null) {
            return@withContext kakao.city?.let { "${kakao.province} $it" } ?: kakao.province
        }
        val address = geocodeAddressWithRetry(context, location.latitude, location.longitude) ?: return@withContext null
        val province = address.adminArea
        val cityCandidates = listOfNotNull(address.subAdminArea, address.locality)
        var city = cityCandidates.firstOrNull {
            (it.endsWith("시") || it.endsWith("군") || it.endsWith("구")) && !isProvinceLevelName(it, province)
        }
        if (city == null) {
            city = addressLineTokens(address).firstOrNull {
                (it.endsWith("시") || it.endsWith("군") || it.endsWith("구")) && !isProvinceLevelName(it, province)
            }
        }
        // 시/군/구를 못 찾으면 억지로 무언가를 채우지 않고 시/도까지만 돌려준다
        val resolvedCity = city ?: return@withContext province
        province?.let { "$it $resolvedCity" } ?: resolvedCity
    }

/** 위치를 구해서 바로 지명으로 바꾸는 편의 함수. 지역 선택 바텀시트뿐 아니라 홈 히어로에서도 쓴다 */
internal suspend fun fetchCurrentLocationName(context: android.content.Context): String? =
    fetchCurrentLocation(context)?.let { geocodeLocationName(context, it) }

private suspend fun geocodeDetailedLocationName(context: android.content.Context, location: Location): String? =
    withContext(Dispatchers.IO) {
        val address = geocodeAddressWithRetry(context, location.latitude, location.longitude) ?: return@withContext null
        val cityCandidates = listOfNotNull(address.subAdminArea, address.locality)
        val city = cityCandidates.firstOrNull { it.endsWith("시") || it.endsWith("군") || it.endsWith("구") }
            ?: cityCandidates.firstOrNull()
        val detail = address.subLocality ?: address.thoroughfare
        listOfNotNull(city, detail).joinToString(" ").ifBlank { address.adminArea }
    }

// 이 줌 레벨보다 축소돼 있으면 지오코딩된 지명 대신 그냥 "전국"이라고 보여준다
private const val NATIONWIDE_ZOOM_THRESHOLD = 7

// 이 줌 레벨보다 축소돼 있으면 읍/면/동까지 붙은 자세한 지명 대신 시/군/구까지만 보여준다
private const val CITY_ONLY_ZOOM_THRESHOLD = 11

/** 하단 시트에 보여줄 "지금 보고 있는 위치" 텍스트를 지금 줌 레벨에 맞는 굵기로 만든다 */
private suspend fun regionLabelForZoom(context: android.content.Context, location: Location, zoomLevel: Int): String? =
    when {
        zoomLevel <= NATIONWIDE_ZOOM_THRESHOLD -> "전국"
        zoomLevel <= CITY_ONLY_ZOOM_THRESHOLD -> geocodeLocationName(context, location)
        else -> geocodeDetailedLocationName(context, location) ?: geocodeLocationName(context, location)
    }

/** "경기도 평택시" 같은 지역 이름을 좌표로 바꾼다 */
internal suspend fun geocodeRegionCenter(context: android.content.Context, regionName: String): Location? =
    withContext(Dispatchers.IO) {
        try {
            val geocoder = Geocoder(context, Locale.KOREA)
            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocationName(regionName, 1)
            addresses?.firstOrNull()?.let { address ->
                Location("geocoder").apply {
                    latitude = address.latitude
                    longitude = address.longitude
                }
            }
        } catch (e: Exception) {
            null
        }
    }

internal suspend fun geocodeAddress(context: android.content.Context, address: String): Location? =
    withContext(Dispatchers.IO) {
        try {
            val geocoder = Geocoder(context, Locale.KOREA)
            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocationName(address, 1)
            addresses?.firstOrNull()?.let {
                Location("geocoder").apply {
                    latitude = it.latitude
                    longitude = it.longitude
                }
            }
        } catch (e: Exception) {
            null
        }
    }

@Preview(showBackground = true)
@Composable
private fun MainScreenPreview() {
    MainScreen(userLabel = "test@baby.com", currentWeek = 15, onViewPregnancyInfo = {}, onLogout = {})
}
