package com.example.baby_trip_finall.ui.screen.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.baby_trip_finall.R
import com.example.baby_trip_finall.data.tour.TourCategory
import com.example.baby_trip_finall.data.tour.TourPlace
import com.example.baby_trip_finall.ui.theme.AccentGreen
import com.example.baby_trip_finall.ui.theme.AppBackground
import com.example.baby_trip_finall.ui.theme.AppTextStyles
import com.example.baby_trip_finall.ui.theme.CardBackgroundGray
import com.example.baby_trip_finall.ui.theme.TextDark
import com.example.baby_trip_finall.ui.theme.TextGray
import kotlinx.coroutines.launch

private val BROWSE_TABS = listOf(
    TourCategory.ATTRACTION,
    TourCategory.FOOD,
    TourCategory.CAFE,
    TourCategory.STAY,
    TourCategory.CULTURE,
    TourCategory.SHOPPING,
    TourCategory.WELLNESS
)

@Composable
fun CategoryBrowseScreen(
    initialCategory: TourCategory,
    onBack: () -> Unit,
    onPlaceClick: (TourPlace) -> Unit,
    onOpenMap: () -> Unit,
    initialSearchQuery: String = "",
    initialRegion: String? = null,
    // 콩알이 채팅 결과 화면의 "근처 맛집·숙소 더보기"로 들어왔으면 true
    addToTripMode: Boolean = false
) {
    val pagerState = rememberPagerState(initialPage = BROWSE_TABS.indexOf(initialCategory).coerceAtLeast(0)) { BROWSE_TABS.size }
    val scope = rememberCoroutineScope()
    var isSearchActive by remember { mutableStateOf(initialSearchQuery.isNotBlank()) }
    var searchQuery by remember { mutableStateOf(initialSearchQuery) }
    val focusRequester = remember { FocusRequester() }

    val context = LocalContext.current
    val regionPrefs = remember { context.getSharedPreferences(REGION_PREFS_NAME, android.content.Context.MODE_PRIVATE) }
    var region by remember {
        mutableStateOf(
            initialRegion
                ?: regionPrefs.getString(REGION_PREFS_KEY, null)
                ?: REGION_GROUPS.first().let { "${it.province} ${it.cities.first()}" }
        )
    }
    var showRegionSheet by remember { mutableStateOf(false) }

    // 검색창이 슥 열릴 때 바로 입력할 수 있게 포커스를 준다
    LaunchedEffect(isSearchActive) {
        if (isSearchActive) focusRequester.requestFocus()
    }

    // 탭(카테고리)이 바뀌면 검색어는 그 탭 기준으로 다시 시작한다
    var lastPage by remember { mutableStateOf(pagerState.currentPage) }
    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage != lastPage) {
            searchQuery = ""
            lastPage = pagerState.currentPage
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "뒤로가기(홈으로)", tint = TextDark)
            }

            Box(modifier = Modifier.weight(1f)) {
                AnimatedContent(
                    targetState = isSearchActive,
                    transitionSpec = {
                        (fadeIn() + expandHorizontally()) togetherWith (fadeOut() + shrinkHorizontally())
                    },
                    label = "search_bar"
                ) { active ->
                    if (active) {
                        // 완전히 둥근 알약 모양 검색창
                        TextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester),
                            placeholder = {
                                Text(text = "${BROWSE_TABS[pagerState.currentPage].label} 검색", style = AppTextStyles.body, color = TextGray)
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(50),
                            trailingIcon = {
                                IconButton(onClick = { searchQuery = ""; isSearchActive = false }) {
                                    Icon(imageVector = Icons.Filled.Close, contentDescription = "검색 닫기", tint = TextGray)
                                }
                            },
                            colors = TextFieldDefaults.colors(
                                unfocusedContainerColor = CardBackgroundGray,
                                focusedContainerColor = CardBackgroundGray,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                cursorColor = AccentGreen
                            )
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { showRegionSheet = true }
                            )
                        ) {
                            Text(
                                text = region,
                                style = AppTextStyles.cardTitle,
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                            Icon(imageVector = Icons.Filled.KeyboardArrowDown, contentDescription = "지역 변경", tint = TextDark)
                        }
                    }
                }
            }

            // 검색 중엔 검색창 자체의 X로 닫으므로, 이 열기 버튼은 검색이 꺼져 있을 때만 보여준다
            if (!isSearchActive) {
                IconButton(onClick = { isSearchActive = true }) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_search),
                        contentDescription = "검색",
                        colorFilter = ColorFilter.tint(TextDark),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

        }

        // 탭이 7개라 고정폭 TabRow에 다 욱여넣으면 글자가 잘리거나 너무 좁아진다
        ScrollableTabRow(
            selectedTabIndex = pagerState.currentPage,
            containerColor = Color.White,
            contentColor = AccentGreen,
            edgePadding = 12.dp
        ) {
            BROWSE_TABS.forEachIndexed { index, category ->
                Tab(
                    selected = pagerState.currentPage == index,
                    onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                    text = { Text(text = category.label, style = AppTextStyles.bodySmall) }
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            TourPlaceListContent(
                region = region,
                category = BROWSE_TABS[page],
                searchQuery = searchQuery,
                onPlaceClick = onPlaceClick,
                addToTripMode = addToTripMode
            )
        }
    }

    if (showRegionSheet) {
        RegionPickerSheet(
            onDismiss = { showRegionSheet = false },
            onRegionSelected = { newRegion ->
                region = newRegion
                regionPrefs.edit().putString(REGION_PREFS_KEY, newRegion).apply()
                showRegionSheet = false
            }
        )
    }
}

