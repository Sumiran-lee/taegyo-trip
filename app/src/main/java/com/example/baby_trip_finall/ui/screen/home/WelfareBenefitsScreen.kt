package com.example.baby_trip_finall.ui.screen.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
// TODO(디자인 교체)
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HomeWork
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Summarize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.baby_trip_finall.R
import com.example.baby_trip_finall.data.welfare.WelfareDetail
import com.example.baby_trip_finall.data.welfare.WelfareListItem
import com.example.baby_trip_finall.data.welfare.WelfareRepository
import com.example.baby_trip_finall.ui.theme.AccentGreen
import com.example.baby_trip_finall.ui.theme.AccentGreenDark
import com.example.baby_trip_finall.ui.theme.AppTextStyles
import com.example.baby_trip_finall.ui.theme.CardBackgroundGray
import com.example.baby_trip_finall.ui.theme.KongiFontFamily
import com.example.baby_trip_finall.ui.theme.NeutralBorder
import com.example.baby_trip_finall.ui.theme.TextDark
import com.example.baby_trip_finall.ui.theme.TextGray
import kotlinx.coroutines.launch

/** 카드류 전체에서 공용으로 쓰는 그림자색 */
private val WelfareCardShadowColor = Color.Black.copy(alpha = 0.08f)

private val TextSecondary = TextDark.copy(alpha = 0.65f)

private val WelfareCardFill = Color.White

/** "중앙부처"/"우리 지역" — 데이터 출처가 다른 API 두 개라 화면도 이 값으로 완전히 갈라 보여준다 */
private enum class WelfareSection(val label: String) {
    NATIONAL("중앙부처"),
    LOCAL("우리 지역")
}

/** MY 탭 "임신·출산 지원 혜택" */
@Composable
fun WelfareBenefitsScreen(onBack: () -> Unit) {
    val context = LocalContext.current

    // 홈 화면이 "내 위치" 기준으로 지역을 보여주는 것과 똑같이, 여기도 기본은 GPS로 잡는다
    var region by remember { mutableStateOf<String?>(null) }
    var isResolvingRegion by remember { mutableStateOf(true) }
    var showRegionSheet by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        val gpsRegion = runCatching { fetchCurrentLocationName(context) }.getOrNull()
        val savedRegion = context.getSharedPreferences(REGION_PREFS_NAME, android.content.Context.MODE_PRIVATE)
            .getString(REGION_PREFS_KEY, null)
        region = gpsRegion ?: savedRegion ?: REGION_GROUPS.first().let { "${it.province} ${it.cities.first()}" }
        isResolvingRegion = false
    }
    val province = remember(region) { region?.substringBefore(' ')?.takeIf { it.isNotBlank() } ?: REGION_GROUPS.first().province }
    val city = remember(region) { region?.substringAfter(' ', "")?.takeIf { it.isNotBlank() && it != "전체" } }
    var showThemeSheet by remember { mutableStateOf(false) }

    val pagerState = rememberPagerState(pageCount = { WelfareSection.entries.size })
    val pagerScope = rememberCoroutineScope()
    val section = WelfareSection.entries[pagerState.currentPage]

    // 중앙부처/우리 지역 두 목록을 각각 독립적으로 들고 있는다
    var isLoadingNational by remember { mutableStateOf(true) }
    var isLoadingLocal by remember { mutableStateOf(true) }
    var errorNational by remember { mutableStateOf<String?>(null) }
    var errorLocal by remember { mutableStateOf<String?>(null) }
    var nationalItems by remember { mutableStateOf<List<WelfareListItem>>(emptyList()) }
    var localItems by remember { mutableStateOf<List<WelfareListItem>>(emptyList()) }
    var selected by remember { mutableStateOf<WelfareListItem?>(null) }
    var activeThemes by remember(section) { mutableStateOf<Set<String>>(emptySet()) }

    LaunchedEffect(Unit) {
        isLoadingNational = true
        WelfareRepository.getNationalPregnancyBenefits()
            .onSuccess { nationalItems = it }
            .onFailure { errorNational = "정보를 불러오지 못했어요" }
        isLoadingNational = false
    }
    LaunchedEffect(province, isResolvingRegion) {
        if (isResolvingRegion) return@LaunchedEffect
        isLoadingLocal = true
        errorLocal = null
        WelfareRepository.getLocalPregnancyBenefits(province)
            .onSuccess { localItems = it }
            .onFailure { errorLocal = "정보를 불러오지 못했어요" }
        isLoadingLocal = false
    }

    val currentSelected = selected
    if (currentSelected != null) {
        WelfareDetailContent(item = currentSelected, onBack = { selected = null })
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CardBackgroundGray)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "뒤로가기", tint = TextDark)
            }
            Text(text = "임신·출산 지원 혜택", style = AppTextStyles.sectionTitle, fontWeight = FontWeight.Bold, color = TextDark)
        }

        // 중앙부처/우리 지역 탭
        androidx.compose.foundation.layout.BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 14.dp, bottom = 10.dp)
        ) {
            val progress = pagerState.currentPage + pagerState.currentPageOffsetFraction
            val tabWidth = maxWidth / WelfareSection.entries.size
            Column {
                Row(modifier = Modifier.fillMaxWidth()) {
                    WelfareSection.entries.forEachIndexed { index, entry ->
                        val isSelected = section == entry
                        val closeness = (1f - kotlin.math.abs(progress - index)).coerceIn(0f, 1f)
                        val tabColor = androidx.compose.ui.graphics.lerp(TextGray, Color(0xFF993556), closeness)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = { pagerScope.launch { pagerState.animateScrollToPage(index) } }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = entry.label,
                                style = AppTextStyles.sectionTitle,
                                fontFamily = KongiFontFamily,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = tabColor,
                                maxLines = 1
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                val indicatorWidth = 130.dp
                Box(
                    modifier = Modifier
                        .offset(x = tabWidth * progress + (tabWidth - indicatorWidth) / 2)
                        .width(indicatorWidth)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF993556))
                )
            }
        }

        val listToShow = if (section == WelfareSection.NATIONAL) nationalItems else localItems
        val availableThemes = remember(listToShow) { listToShow.flatMap { it.themes }.distinct().sorted() }
        // "관심주제 전체"로 보일 땐 시트를 열어도 체크박스가 전부 선택된 채로 보여야 라벨이랑 안 어긋난다
        LaunchedEffect(availableThemes) { activeThemes = availableThemes.toSet() }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (section == WelfareSection.LOCAL && !isResolvingRegion) {
                DropdownPill(label = region.orEmpty()) { showRegionSheet = true }
            }
            if (availableThemes.isNotEmpty()) {
                val themeLabel = filterButtonLabel(
                    defaultLabel = "관심주제",
                    allSelectedLabel = "관심주제 전체",
                    allOptions = availableThemes,
                    active = activeThemes
                )
                DropdownPill(label = themeLabel) { showThemeSheet = true }
            }
        }

        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
            val pageSection = WelfareSection.entries[page]
            WelfareSectionPage(
                pageSection = pageSection,
                list = if (pageSection == WelfareSection.NATIONAL) nationalItems else localItems,
                isLoading = if (pageSection == WelfareSection.NATIONAL) isLoadingNational else isLoadingLocal,
                errorMessage = if (pageSection == WelfareSection.NATIONAL) errorNational else errorLocal,
                activeThemes = activeThemes,
                city = city,
                province = province,
                onItemClick = { selected = it }
            )
        }
    }

    if (showRegionSheet) {
        RegionPickerSheet(
            onDismiss = { showRegionSheet = false },
            onRegionSelected = { newRegion ->
                region = newRegion
                showRegionSheet = false
            }
        )
    }

    if (showThemeSheet) {
        val listToShowForThemes = if (section == WelfareSection.NATIONAL) nationalItems else localItems
        val themeOptions = remember(listToShowForThemes) { listToShowForThemes.flatMap { it.themes }.distinct().sorted() }
        MapThemeFilterSheet(
            title = "관심주제",
            allOptions = themeOptions,
            activeFilters = activeThemes,
            onToggle = { theme -> activeThemes = if (theme in activeThemes) activeThemes - theme else activeThemes + theme },
            onToggleAll = { options -> activeThemes = if (activeThemes.size == options.size) emptySet() else options.toSet() },
            onDismiss = { showThemeSheet = false }
        )
    }
}

/** 리스트/필터/로딩 처리를 페이지 하나(중앙부처 또는 우리 지역) 단위로 캡슐화 */
@Composable
private fun WelfareSectionPage(
    pageSection: WelfareSection,
    list: List<WelfareListItem>,
    isLoading: Boolean,
    errorMessage: String?,
    activeThemes: Set<String>,
    city: String?,
    province: String,
    onItemClick: (WelfareListItem) -> Unit
) {
    val filteredList = remember(list, activeThemes, city, pageSection) {
        val filtered = list
            .filter { item -> pageSection != WelfareSection.LOCAL || city == null || item.sggNm == city }
            .filter { item -> activeThemes.isEmpty() || item.themes.isEmpty() || item.themes.any { it in activeThemes } }
        if (pageSection == WelfareSection.LOCAL && city == null) {
            filtered.sortedBy { it.sggNm.orEmpty() }
        } else {
            filtered
        }
    }
    when {
        isLoading -> WelfareLoadingState()
        errorMessage != null -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = errorMessage, style = AppTextStyles.bodySmall, color = TextGray)
        }
        list.isEmpty() -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = if (pageSection == WelfareSection.LOCAL) "\"$province\"에 등록된 임신·출산 지원 혜택이 아직 없어요" else "등록된 혜택이 없어요",
                style = AppTextStyles.bodySmall,
                color = TextGray
            )
        }
        filteredList.isEmpty() -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = "고른 조건(지역·관심주제)에 해당하는 혜택이 없어요", style = AppTextStyles.bodySmall, color = TextGray)
        }
        else -> LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredList, key = { it.servId }) { item ->
                WelfareCard(item = item, onClick = { onItemClick(item) })
            }
        }
    }
}

@Composable
private fun SectionTitle(icon: ImageVector?, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFFBF2F5)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = Color(0xFF993556), modifier = Modifier.size(15.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = title,
            style = AppTextStyles.bodySmall,
            fontWeight = FontWeight.Bold,
            fontFamily = KongiFontFamily,
            color = TextDark
        )
    }
}

@Composable
private fun WelfareCard(item: WelfareListItem, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(targetValue = if (isPressed) 0.97f else 1f, label = "welfareCardScale")
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .scale(pressScale)
            .shadow(elevation = 3.dp, shape = RoundedCornerShape(16.dp), ambientColor = WelfareCardShadowColor, spotColor = WelfareCardShadowColor)
            .clip(RoundedCornerShape(16.dp))
            .background(WelfareCardFill)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFFBF2F5))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (item.isLocal) Icons.Rounded.HomeWork else Icons.Rounded.AccountBalance,
                    contentDescription = null,
                    tint = Color(0xFF993556),
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = item.agencyName?.takeIf { it.isNotBlank() } ?: if (item.isLocal) "지자체" else "중앙부처",
                    style = AppTextStyles.label,
                    color = Color(0xFF993556)
                )
            }
            if (item.isLocal && !item.sggNm.isNullOrBlank()) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = item.sggNm, style = AppTextStyles.label, fontWeight = FontWeight.Normal, color = TextGray)
            }
        }
        Text(
            text = item.servNm,
            style = AppTextStyles.cardTitle,
            fontWeight = FontWeight.Bold,
            fontFamily = KongiFontFamily,
            color = TextDark
        )
        if (!item.servDgst.isNullOrBlank()) {
            Text(text = item.servDgst, style = AppTextStyles.caption, fontWeight = FontWeight.Normal, color = TextGray)
        }
    }
}

@Composable
private fun WelfareLoadingState() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(painter = painterResource(id = R.drawable.img_5), contentDescription = null, modifier = Modifier.size(140.dp))
            Spacer(modifier = Modifier.height(14.dp))
            AnimatedWelfareLoadingText()
        }
    }
}

/** "혜택 찾는 중" 뒤에 붙는 점(...)이 0~3개를 오가며 반복되는 대기 문구 */
@Composable
private fun AnimatedWelfareLoadingText() {
    var dotCount by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(450L)
            dotCount = (dotCount + 1) % 4
        }
    }
    Text(text = "혜택 찾는 중" + ".".repeat(dotCount) + "\n잠시만 기다려주세요", fontSize = 14.sp, color = TextGray, textAlign = TextAlign.Center)
}

@Composable
private fun WelfareDetailContent(item: WelfareListItem, onBack: () -> Unit) {
    val context = LocalContext.current
    var detail by remember { mutableStateOf<WelfareDetail?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var loadFailed by remember { mutableStateOf(false) }

    LaunchedEffect(item.servId) {
        isLoading = true
        WelfareRepository.getDetail(item.servId, item.isLocal)
            .onSuccess { detail = it }
            .onFailure { loadFailed = true }
        isLoading = false
    }

    Column(modifier = Modifier.fillMaxSize().background(Color.White).statusBarsPadding().navigationBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "뒤로가기", tint = TextDark)
            }
        }
        when {
            isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color(0xFF993556))
            }
            loadFailed || detail == null -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "상세 정보를 불러오지 못했어요", style = AppTextStyles.bodySmall, color = TextGray)
            }
            else -> {
                val d = detail!!
                // 중앙부처 항목은 신청방법(aplyMtdCn) 필드 자체가 안 오고, 대신 관련기관 목록으로 대체해서 온다
                val applyText = d.applyMethod
                    ?: d.relatedEntries.takeIf { it.isNotEmpty() }
                        ?.joinToString("\n") { (name, value) -> "${applyStepShortLabel(name)}: $value" }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(22.dp)
                ) {
                    WelfareDetailHeader(item = item, detail = d)

                    SectionsWithDividers(
                        buildList {
                            if (!d.servDgst.isNullOrBlank()) {
                                add { DetailSection(title = "한눈에 보기", content = d.servDgst) }
                            }
                            if (!d.targetContent.isNullOrBlank()) {
                                add { BulletDetailSection(title = "지원대상", icon = Icons.Rounded.Groups, content = d.targetContent) }
                            }
                            if (!d.selectionCriteria.isNullOrBlank() && d.selectionCriteria != d.targetContent) {
                                add { BulletDetailSection(title = "선정기준", icon = Icons.Rounded.FactCheck, content = d.selectionCriteria) }
                            }
                            if (!d.benefitContent.isNullOrBlank()) {
                                add { BenefitSection(title = "지원내용", content = d.benefitContent) }
                            }
                            if (!applyText.isNullOrBlank()) {
                                add { ApplyStepsSection(title = "신청방법", content = applyText) }
                            }
                            // "문의처" 섹션 타이틀 + 아이콘을 없앴다
                            add {
                                if (d.contactEntries.isNotEmpty()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        d.contactEntries.forEach { (name, value) -> ContactCard(name = name, value = value) }
                                    }
                                } else {
                                    Text(text = "홈페이지 확인 필요", style = AppTextStyles.bodySmall, color = TextSecondary)
                                }
                            }
                        }
                    )

                    if (!item.servDtlLink.isNullOrBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                // 진한 색으로 채워야 흰 글씨가 보인다
                                .background(Color(0xFF993556))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    try {
                                        context.startActivity(
                                            android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(item.servDtlLink))
                                        )
                                    } catch (e: Exception) {
                                        // 브라우저가 없는 등 극히 드문 경우 — 조용히 무시
                                    }
                                }
                                .padding(vertical = 14.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "복지로에서 자세히 보기",
                                style = AppTextStyles.body,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.OpenInNew,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun WelfareDetailHeader(item: WelfareListItem, detail: WelfareDetail?) {
    val regionLabel = remember(item, detail) {
        listOfNotNull(
            (detail?.ctpvNm?.takeIf { it.isNotBlank() } ?: item.ctpvNm?.takeIf { it.isNotBlank() }),
            (detail?.sggNm?.takeIf { it.isNotBlank() } ?: item.sggNm?.takeIf { it.isNotBlank() })
        ).joinToString(" ")
    }
    val badgeLabel = if (item.isLocal) regionLabel.ifBlank { "우리 지역" } else "중앙부처"

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (item.isLocal) {
                // 커스텀 위치핀 아이콘
                Icon(
                    painter = painterResource(id = R.drawable.ic_map_pin),
                    contentDescription = null,
                    tint = Color(0xFF993556),
                    modifier = Modifier.size(15.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.AccountBalance,
                    contentDescription = null,
                    tint = Color(0xFF993556),
                    modifier = Modifier.size(15.dp)
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = badgeLabel, style = AppTextStyles.label, fontWeight = FontWeight.Bold, color = Color(0xFF993556))
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = detail?.servNm?.ifBlank { item.servNm } ?: item.servNm,
            style = AppTextStyles.screenTitle,
            fontWeight = FontWeight.Bold,
            fontFamily = KongiFontFamily,
            lineHeight = 30.sp,
            color = TextDark
        )
        val agencyText = detail?.agencyName ?: item.agencyName
        if (!agencyText.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = agencyText, style = AppTextStyles.caption, lineHeight = 18.sp, color = TextSecondary)
        }
    }
}

/** 처리절차(관련기관) 항목명이 "신청기관연락처목록"처럼 API 내부 용어 그대로라, 앞의 짧은 단계명만 남긴다 */
private val STEP_LABEL_SUFFIXES = listOf("기관연락처목록", "연락처목록", "기관목록", "목록", "기관")
private fun applyStepShortLabel(name: String): String {
    for (suffix in STEP_LABEL_SUFFIXES) {
        if (name.length > suffix.length && name.endsWith(suffix)) return name.removeSuffix(suffix)
    }
    return name
}

/** 제목 + 본문 한 덩어리 — "한눈에 보기"처럼 요약 성격의 섹션용 */
@Composable
private fun DetailSection(title: String, content: String) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle(icon = Icons.Rounded.Summarize, title = title)
        Text(text = content, style = AppTextStyles.bodySmall, lineHeight = 21.sp, color = TextSecondary)
    }
}

/** 문단을 문장/줄 단위로 쪼개서 불릿 리스트로 보여준다 */
@Composable
private fun BulletDetailSection(title: String, icon: ImageVector, content: String) {
    val bullets = remember(content) {
        content.split(Regex("(?<=[.!?])\\s+|\\n|-\\s+"))
            .map { it.trim() }
            .filter { it.length > 2 }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle(icon = icon, title = title)
        if (bullets.size <= 1) {
            Text(text = content, style = AppTextStyles.bodySmall, lineHeight = 21.sp, color = TextSecondary)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                bullets.forEach { line ->
                    Row(verticalAlignment = Alignment.Top) {
                        Text(text = "•  ", style = AppTextStyles.caption, color = Color(0xFF993556))
                        Text(text = line, style = AppTextStyles.caption, lineHeight = 19.sp, color = TextSecondary, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

/** 있는 섹션들만 리스트로 받아서, 섹션과 섹션 "사이"에만 구분선을 자동으로 넣어준다 */
@Composable
private fun SectionsWithDividers(sections: List<@Composable () -> Unit>) {
    sections.forEachIndexed { index, section ->
        section()
        if (index != sections.lastIndex) {
            HorizontalDivider(color = NeutralBorder.copy(alpha = 0.5f), thickness = 1.dp)
        }
    }
}

/** "지원내용" 전용 */
@Composable
private fun BenefitSection(title: String, content: String) {
    val lines = remember(content) {
        mergeHeaderOnlyLines(content.split("\n").map { it.trim() }.filter { it.isNotEmpty() })
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle(icon = Icons.Rounded.CardGiftcard, title = title)
        if (lines.size <= 1) {
            Text(text = content, style = AppTextStyles.bodySmall, lineHeight = 21.sp, color = TextSecondary)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                lines.forEach { raw -> BenefitLineCard(parseBenefitLine(raw)) }
            }
        }
    }
}

/** 값 없이 필드명만 있는 줄을 찾아서 다음 줄과 "필드명: 다음줄내용" 형태로 합친다 */
private fun mergeHeaderOnlyLines(lines: List<String>): List<String> {
    val merged = mutableListOf<String>()
    var pendingHeader: String? = null
    for (line in lines) {
        val looksLikeBareHeader = !line.contains(':') && !line.contains('：') &&
                line.none { it.isDigit() } && line.length <= 12
        if (looksLikeBareHeader) {
            pendingHeader = line
            continue
        }
        merged += if (pendingHeader != null) "$pendingHeader: $line" else line
        pendingHeader = null
    }
    if (pendingHeader != null) merged += pendingHeader
    return merged
}

/** 카드 하나 = 항목 그룹(예: "검사항목") */
private data class BenefitLine(val header: String?, val rows: List<BenefitRow>)
private data class BenefitRow(val label: String?, val detail: String, val amount: String?)

private val BENEFIT_HEADER_REGEX = Regex("^([가-힣]{2,12})\\s*[:：]\\s*-\\s*(.+)$")
private val BENEFIT_LABEL_REGEX = Regex("^([가-힣A-Za-z0-9·/ ]{1,10}?)\\s*[:：]\\s*(.+)$")
private val BENEFIT_AMOUNT_REGEX = Regex("(.*?)[,\\s]*((?:최대\\s*)?[0-9][0-9,]*\\s*(?:만|천)?\\s*원)\\s*$")
private val BENEFIT_ROW_SPLIT_REGEX = Regex("(?<=\\S)\\s+-\\s+")

private fun parseBenefitRow(raw: String): BenefitRow {
    var rest = raw.trim()
    var label: String? = null
    BENEFIT_LABEL_REGEX.find(rest)?.let { m ->
        label = m.groupValues[1].trim()
        rest = m.groupValues[2].trim()
    }
    val amountMatch = BENEFIT_AMOUNT_REGEX.find(rest)
    return if (amountMatch != null) {
        BenefitRow(label, amountMatch.groupValues[1].trim(), amountMatch.groupValues[2].trim())
    } else {
        BenefitRow(label, rest, null)
    }
}

private fun parseBenefitLine(raw: String): BenefitLine {
    val headerMatch = BENEFIT_HEADER_REGEX.find(raw.trim())
    val header = headerMatch?.groupValues?.get(1)?.trim()
    val body = if (headerMatch != null) "- ${headerMatch.groupValues[2].trim()}" else raw.trim()

    val rowTexts = body.split(BENEFIT_ROW_SPLIT_REGEX)
        .map { it.trim().removePrefix("-").trim() }
        .filter { it.isNotBlank() }
    val rows = if (rowTexts.size > 1) {
        rowTexts.map { parseBenefitRow(it) }
    } else {
        listOf(parseBenefitRow(body.removePrefix("-").trim()))
    }
    return BenefitLine(header, rows)
}

@Composable
private fun BenefitLineCard(line: BenefitLine) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFFBF2F5))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (line.header != null) {
            Text(text = line.header, style = AppTextStyles.label, fontWeight = FontWeight.Bold, color = Color(0xFF993556))
        }
        line.rows.forEachIndexed { index, row ->
            if (index != 0) {
                HorizontalDivider(color = NeutralBorder.copy(alpha = 0.4f), thickness = 1.dp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    if (row.label != null) {
                        Text(text = row.label, style = AppTextStyles.body, fontWeight = FontWeight.Bold, color = TextDark)
                    }
                    if (row.detail.isNotBlank()) {
                        Text(text = row.detail, style = AppTextStyles.caption, lineHeight = 18.sp, color = TextSecondary)
                    }
                }
                if (row.amount != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = row.amount, style = AppTextStyles.body, fontWeight = FontWeight.Bold, color = Color(0xFF993556))
                }
            }
        }
    }
}

/** 신청방법을 "1.신청 2.조사 3.결정..." 번호 스텝 카드로 보여준다 */
private val APPLY_STEP_KEYWORDS = listOf("신청", "조사", "결정", "지급", "사후관리")

private fun parseApplySteps(raw: String): List<Pair<String, String>> {
    val multiLine = raw.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
    val chunks = if (multiLine.size > 1) {
        multiLine
    } else {
        val splitPoint = Regex("(?=(?:${APPLY_STEP_KEYWORDS.joinToString("|")})[^:]{0,12}:)")
        raw.split(splitPoint).map { it.trim() }.filter { it.isNotEmpty() }
    }
    return chunks.mapNotNull { chunk ->
        val idx = chunk.indexOf(':')
        if (idx == -1) return@mapNotNull null
        val label = chunk.substring(0, idx).trim()
        val value = chunk.substring(idx + 1).trim().trimEnd(':').ifBlank { "-" }
        label to value
    }
}

@Composable
private fun ApplyStepsSection(title: String, content: String) {
    val steps = remember(content) { parseApplySteps(content) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle(icon = Icons.Rounded.Description, title = title)
        if (steps.isEmpty()) {
            Text(text = content, style = AppTextStyles.bodySmall, lineHeight = 21.sp, color = TextSecondary)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                steps.forEachIndexed { index, (label, value) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFBF2F5))
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFF993556)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "${index + 1}", style = AppTextStyles.label, color = Color.White)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(text = label, style = AppTextStyles.caption, fontWeight = FontWeight.Bold, color = TextDark)
                            Text(text = value, style = AppTextStyles.caption, lineHeight = 18.sp, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

/** 문의처(보건복지상담센터 등) 카드 — 값이 전화번호처럼 보이면 눌러서 바로 전화 걸 수 있다 */
@Composable
private fun ContactCard(name: String, value: String) {
    val context = LocalContext.current
    val isPhoneNumber = remember(value) { value.isNotBlank() && value.all { it.isDigit() || it == '-' } }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFFBF2F5))
            .let {
                if (isPhoneNumber) {
                    it.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        try {
                            context.startActivity(android.content.Intent(android.content.Intent.ACTION_DIAL, android.net.Uri.parse("tel:$value")))
                        } catch (e: Exception) {
                            // 전화 앱이 없는 등 극히 드문 경우 — 조용히 무시
                        }
                    }
                } else it
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPhoneNumber) Icons.Rounded.Call else Icons.Rounded.AccountBalance,
                contentDescription = null,
                tint = Color(0xFF993556),
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = name, style = AppTextStyles.caption, color = TextSecondary)
            Text(text = value, style = AppTextStyles.body, fontWeight = FontWeight.Bold, color = TextDark)
        }
        if (isPhoneNumber) {
            Icon(imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextGray, modifier = Modifier.size(20.dp))
        }
    }
}