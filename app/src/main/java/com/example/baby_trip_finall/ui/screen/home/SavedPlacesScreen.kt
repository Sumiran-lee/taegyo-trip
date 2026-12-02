package com.example.baby_trip_finall.ui.screen.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.baby_trip_finall.R
import com.example.baby_trip_finall.data.tour.FavoritePlace
import com.example.baby_trip_finall.data.tour.FavoritesStore
import com.example.baby_trip_finall.data.tour.SavedCourse
import com.example.baby_trip_finall.data.tour.SavedCourseStore
import com.example.baby_trip_finall.ui.theme.AccentGreen
import com.example.baby_trip_finall.ui.theme.AccentGreenDark
import com.example.baby_trip_finall.ui.theme.AppBackground
import com.example.baby_trip_finall.ui.theme.AppTextStyles
import com.example.baby_trip_finall.ui.theme.ErrorRed
import com.example.baby_trip_finall.ui.theme.NeutralBorder
import com.example.baby_trip_finall.ui.theme.TextDark
import com.example.baby_trip_finall.ui.theme.TextGray
import kotlinx.coroutines.launch

private val CardShadow = Color.Black.copy(alpha = 0.08f)

/** "저장" 탭에 보여줄 큰 갈래 */
private enum class SavedSection(val label: String) {
    PLACES("장소"),
    COURSES("코스")
}

private enum class SavedCategory(val label: String) {
    ALL("전체"),
    EMERGENCY("응급실"),
    MART("마트"),
    ATTRACTION("관광명소"),
    FOOD("음식점"),
    CAFE("카페"),
    STAY("숙소"),
    CULTURE("문화시설"),
    SHOPPING("쇼핑"),
    PHARMACY("약국"),
    WELLNESS("웰니스")
}

private fun FavoritePlace.specificCategory(): SavedCategory? = when (sourceType) {
    "HOSPITAL" -> SavedCategory.EMERGENCY
    "MART" -> SavedCategory.MART
    "PHARMACY" -> SavedCategory.PHARMACY
    "FOOD" -> SavedCategory.FOOD
    "CAFE" -> SavedCategory.CAFE
    "STAY" -> SavedCategory.STAY
    "WELLNESS" -> SavedCategory.WELLNESS
    "CULTURE" -> SavedCategory.CULTURE
    "SHOPPING" -> SavedCategory.SHOPPING
    "ATTRACTION", "ACTIVITY" -> SavedCategory.ATTRACTION
    else -> when (contentTypeId) {
        "12" -> SavedCategory.ATTRACTION // TourCategory.ATTRACTION / WELLNESS 공용 코드
        "39" -> SavedCategory.FOOD       // TourCategory.FOOD / CAFE 공용 코드
        "32" -> SavedCategory.STAY
        "14" -> SavedCategory.CULTURE
        "38" -> SavedCategory.SHOPPING
        else -> null
    }
}

/** 사진 없을 때 보여줄 카테고리 아이콘+배경색 */
private fun SavedCategory?.placeholderStyle(): Pair<Int, Color> = when (this) {
    SavedCategory.EMERGENCY -> R.drawable.ic_hospital to HospitalMarkerRed
    SavedCategory.MART -> R.drawable.ic_mart to MartMarkerOrange
    SavedCategory.PHARMACY -> R.drawable.ic_pharmacy to PharmacyMarkerTeal
    SavedCategory.ATTRACTION, SavedCategory.WELLNESS -> R.drawable.ic_attraction to AttractionMarkerGreen
    SavedCategory.FOOD -> R.drawable.ic_restaurant to FoodMarkerOrange
    SavedCategory.CAFE -> R.drawable.coffee to FoodMarkerOrange
    SavedCategory.STAY -> R.drawable.ic_lodging to StayMarkerBlue
    SavedCategory.CULTURE -> R.drawable.ic_culture to CultureMarkerPurple
    SavedCategory.SHOPPING -> R.drawable.ic_shopping to ShoppingMarkerOrange
    SavedCategory.ALL, null -> R.drawable.ic_map_pin to AttractionMarkerGreen
}

/** 전체 도로명주소 대신 "시/도 + 시/군/구 + 읍/면/동"까지만 짧게 잘라서 보여준다 */
private fun shortLocation(address: String): String =
    address.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.take(3).joinToString(" ")

/** "저장" 탭 */
@Composable
fun SavedPlacesScreen(
    onPlaceClick: (FavoritePlace) -> Unit,
    onShowOnMap: (FavoritePlace) -> Unit,
    onCourseClick: (SavedCourse) -> Unit
) {
    val context = LocalContext.current
    // remember로 감싸지 않고 그대로 읽는다
    val places = FavoritesStore.getAll(context)
    val courses = SavedCourseStore.getAll(context)
    val pagerState = rememberPagerState(pageCount = { SavedSection.entries.size })
    val pagerScope = rememberCoroutineScope()
    val section = SavedSection.entries[pagerState.currentPage]
    var selectedCategory by rememberSaveable { mutableStateOf(SavedCategory.ALL) }

    val filteredPlaces = remember(places, selectedCategory) {
        if (selectedCategory == SavedCategory.ALL) places
        else places.filter { it.specificCategory() == selectedCategory }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
    ) {
        Text(
            text = "저장 모아보기",
            style = AppTextStyles.sectionTitle,
            fontWeight = FontWeight.Bold,
            color = TextDark,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 16.dp)
        )

        SavedSectionToggle(
            pagerState = pagerState,
            placeCount = places.size,
            courseCount = courses.size,
            onSelect = { index -> pagerScope.launch { pagerState.animateScrollToPage(index) } }
        )

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.Top
        ) { page ->
            when (SavedSection.entries[page]) {
                SavedSection.PLACES -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        SavedCategoryTabRow(
                            places = places,
                            selected = selectedCategory,
                            onSelect = { selectedCategory = it }
                        )
                        if (filteredPlaces.isEmpty()) {
                            EmptyState(
                                iconRes = R.drawable.hart,
                                message = if (places.isEmpty()) "마음에 드는 장소를 하트로 저장해보세요"
                                else "이 카테고리에 저장한 장소가 아직 없어요"
                            )
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                itemsIndexed(filteredPlaces, key = { _, place -> place.id }) { _, place ->
                                    // 응급실/마트/약국은 애초에 상세페이지 자체가 없어서 눌러도 갈 곳이 없다
                                    val hasDetailPage = place.specificCategory() !in listOf(
                                        SavedCategory.EMERGENCY, SavedCategory.MART, SavedCategory.PHARMACY
                                    )
                                    val placeLat = place.latitude
                                    val placeLon = place.longitude
                                    SavedPlaceRow(
                                        place = place,
                                        onClick = if (hasDetailPage) { { onPlaceClick(place) } } else null,
                                        onShowOnMap = if (placeLat != null && placeLon != null) {
                                            { onShowOnMap(place) }
                                        } else null,
                                        onNavigate = if (placeLat != null && placeLon != null) {
                                            { openExternalNavigation(context, placeLat, placeLon, place.title) }
                                        } else null,
                                        onRemove = { FavoritesStore.toggle(context, place) }
                                    )
                                }
                            }
                        }
                    }
                }
                SavedSection.COURSES -> {
                    if (courses.isEmpty()) {
                        EmptyState(iconRes = R.drawable.img_map, message = "콩알이 채팅에서 코스를 저장해보세요")
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            itemsIndexed(courses, key = { _, course -> course.id }) { _, course ->
                                SavedCourseRow(
                                    course = course,
                                    onClick = { onCourseClick(course) },
                                    onRemove = { SavedCourseStore.remove(context, course.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyState(iconRes: Int, message: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                modifier = Modifier.size(160.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(text = message, style = AppTextStyles.bodySmall, color = TextGray)
        }
    }
}

@Composable
private fun SavedSectionToggle(
    pagerState: androidx.compose.foundation.pager.PagerState,
    placeCount: Int,
    courseCount: Int,
    onSelect: (Int) -> Unit
) {
    androidx.compose.foundation.layout.BoxWithConstraints(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
    ) {
        val progress = pagerState.currentPage + pagerState.currentPageOffsetFraction
        val tabWidth = maxWidth / SavedSection.entries.size
        val indicatorWidth = 170.dp
        val indicatorOffset = tabWidth * progress + (tabWidth - indicatorWidth) / 2
        Column {
            Row(modifier = Modifier.fillMaxWidth()) {
                SavedSection.entries.forEachIndexed { index, entry ->
                    val closeness = (1f - kotlin.math.abs(progress - index)).coerceIn(0f, 1f)
                    val isSelected = index == pagerState.currentPage
                    val count = if (entry == SavedSection.PLACES) placeCount else courseCount
                    val textColor = androidx.compose.ui.graphics.lerp(TextGray, AccentGreenDark, closeness)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onSelect(index) }
                            )
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${entry.label} $count",
                            style = AppTextStyles.body,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = textColor
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(indicatorWidth)
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .background(AccentGreenDark)
            )
        }
    }
    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(NeutralBorder))
}

/** 카테고리 탭 줄 — 각 탭 옆에 저장된 개수를 붙인다 */
@Composable
private fun SavedCategoryTabRow(places: List<FavoritePlace>, selected: SavedCategory, onSelect: (SavedCategory) -> Unit) {
    val visibleCategories = remember(places) {
        SavedCategory.entries.filter { category ->
            category == SavedCategory.ALL || places.any { it.specificCategory() == category }
        }
    }
    val scrollState = rememberScrollState()
    val overflow = scrollState.maxValue > 0

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
                .padding(horizontal = 12.dp),
            horizontalArrangement = if (overflow) Arrangement.spacedBy(28.dp) else Arrangement.SpaceEvenly
        ) {
            visibleCategories.forEach { category ->
                val count = if (category == SavedCategory.ALL) places.size
                else places.count { it.specificCategory() == category }
                val isSelected = category == selected
                val labelColor = if (isSelected) TextDark else TextGray
                val countColor = if (isSelected) AccentGreen else TextGray
                Column(
                    modifier = Modifier
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onSelect(category) }
                        )
                        .padding(top = 12.dp, bottom = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = category.label,
                            style = AppTextStyles.bodyLarge,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = labelColor
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$count",
                            style = AppTextStyles.caption,
                            fontWeight = FontWeight.Medium,
                            color = countColor
                        )
                    }
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(NeutralBorder)
        )
    }
}

@Composable
private fun SavedPlaceRow(
    place: FavoritePlace,
    onClick: (() -> Unit)?,
    onShowOnMap: (() -> Unit)?,
    onNavigate: (() -> Unit)?,
    onRemove: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (isPressed && onClick != null) 0.97f else 1f, animationSpec = tween(120), label = "savedPlaceRowScale")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .shadow(elevation = 4.dp, shape = RoundedCornerShape(20.dp), ambientColor = CardShadow, spotColor = CardShadow)
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .let {
                if (onClick != null) {
                    it.clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
                } else it
            }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (place.imageUrl != null) {
            AsyncImage(
                model = place.imageUrl,
                contentDescription = place.title,
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
        } else {
            val (placeholderIconRes, placeholderTint) = place.specificCategory().placeholderStyle()
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(placeholderTint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = placeholderIconRes),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(placeholderTint),
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = place.title,
                style = AppTextStyles.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = TextDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.ic_location),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(TextGray),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = shortLocation(place.address),
                    style = AppTextStyles.caption,
                    color = TextGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(4.dp))

        // 하트/지도핀/다음맵 이동 — 지도 탭에서 쓰는 아이콘 세트와 똑같이 맞췄다
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
                Image(
                    painter = painterResource(id = R.drawable.ic_fill_heart),
                    contentDescription = "저장 취소",
                    colorFilter = ColorFilter.tint(ErrorRed),
                    modifier = Modifier.size(20.dp)
                )
            }
            if (onShowOnMap != null) {
                IconButton(onClick = onShowOnMap, modifier = Modifier.size(32.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_map_pin),
                        contentDescription = "지도에서 보기",
                        colorFilter = ColorFilter.tint(TextGray),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            if (onNavigate != null) {
                IconButton(onClick = onNavigate, modifier = Modifier.size(32.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_route),
                        contentDescription = "길찾기",
                        colorFilter = ColorFilter.tint(TextGray),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedCourseRow(course: SavedCourse, onClick: () -> Unit, onRemove: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.97f else 1f, animationSpec = tween(120), label = "savedCourseRowScale")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .shadow(elevation = 4.dp, shape = RoundedCornerShape(20.dp), ambientColor = CardShadow, spotColor = CardShadow)
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (course.destination.imageUrl != null) {
            AsyncImage(
                model = course.destination.imageUrl,
                contentDescription = course.destination.title,
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(AttractionMarkerGreen.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_attraction),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(AttractionMarkerGreen),
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = course.name,
                style = AppTextStyles.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = TextDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.ic_location),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(TextGray),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = shortLocation(course.destination.address),
                    style = AppTextStyles.caption,
                    color = TextGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(4.dp))

        IconButton(onClick = onRemove, modifier = Modifier.size(36.dp)) {
            Image(
                painter = painterResource(id = R.drawable.ic_fill_heart),
                contentDescription = "코스 삭제",
                colorFilter = ColorFilter.tint(ErrorRed),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
