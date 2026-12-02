package com.example.baby_trip_finall.ui.screen.home

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.Image
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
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
import com.example.baby_trip_finall.data.tour.TourCategory
import com.example.baby_trip_finall.data.tour.TourPlace
import com.example.baby_trip_finall.data.tour.TourPlaceDetail
import com.example.baby_trip_finall.data.tour.TourRepository
import com.example.baby_trip_finall.data.tour.placeholderEmojiFor
import com.example.baby_trip_finall.ui.theme.AccentGreen
import com.example.baby_trip_finall.ui.theme.AccentGreenSoft
import com.example.baby_trip_finall.ui.theme.AppBackground
import com.example.baby_trip_finall.ui.theme.AppTextStyles
import com.example.baby_trip_finall.ui.theme.CardBackgroundGray
import com.example.baby_trip_finall.ui.theme.ErrorRed
import com.example.baby_trip_finall.ui.theme.TextDark
import com.example.baby_trip_finall.ui.theme.TextGray

@Composable
fun PlaceDetailScreen(contentId: String, contentTypeId: String, onBack: () -> Unit) {
    val context = LocalContext.current
    var isLoading by remember { mutableStateOf(true) }
    var detail by remember { mutableStateOf<TourPlaceDetail?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isFavorite by remember { mutableStateOf(FavoritesStore.isFavorite(context, contentId)) }

    LaunchedEffect(contentId, contentTypeId) {
        isLoading = true
        errorMessage = null
        TourRepository.getPlaceDetail(contentId, contentTypeId)
            .onSuccess { detail = it }
            .onFailure { errorMessage = "정보를 불러오지 못했어요" }
        isLoading = false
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
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "뒤로가기", tint = TextDark)
            }
            Text(
                text = detail?.title ?: "",
                style = AppTextStyles.cardTitle,
                fontWeight = FontWeight.Bold,
                color = TextDark,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = {
                    val current = detail
                    isFavorite = FavoritesStore.toggle(
                        context,
                        FavoritePlace(
                            id = contentId,
                            contentTypeId = contentTypeId,
                            title = current?.title.orEmpty(),
                            address = current?.address.orEmpty(),
                            imageUrl = current?.imageUrl,
                            latitude = current?.latitude,
                            longitude = current?.longitude,
                            sourceType = sourceTypeFromContentTypeId(contentTypeId)
                        )
                    )
                }
            ) {
                Image(
                    painter = painterResource(id = if (isFavorite) R.drawable.ic_fill_heart else R.drawable.ic_heart),
                    contentDescription = if (isFavorite) "저장됨" else "저장하기",
                    colorFilter = ColorFilter.tint(if (isFavorite) ErrorRed else TextDark),
                    modifier = Modifier.size(24.dp)
                )
            }
            val lat = detail?.latitude
            val lon = detail?.longitude
            IconButton(
                onClick = {
                    val place = detail ?: return@IconButton
                    val placeLat = lat ?: return@IconButton
                    val placeLon = lon ?: return@IconButton
                    openExternalNavigation(context, placeLat, placeLon, place.title)
                },
                enabled = lat != null && lon != null
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_route),
                    contentDescription = "길찾기",
                    colorFilter = ColorFilter.tint(if (lat != null && lon != null) TextDark else TextDark.copy(alpha = 0.35f)),
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Crossfade(targetState = Triple(isLoading, errorMessage, detail), label = "placeDetailContent") { (loading, error, current) ->
            when {
                loading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AccentGreen)
                }

                error != null || current == null -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = error ?: "정보를 불러오지 못했어요", color = TextGray, style = AppTextStyles.body)
                }

                else -> PlaceInfoTab(current)
            }
        }
    }
}

@Composable
private fun PlaceInfoTab(place: TourPlaceDetail) {
    // 대표사진 말고 그 장소의 다른 실제 사진들도 갤러리로 더 보여준다
    var galleryImages by remember(place.id) { mutableStateOf<List<String>>(emptyList()) }
    LaunchedEffect(place.id) {
        galleryImages = TourRepository.getPlaceImages(place.id)
            .getOrDefault(emptyList())
            .filterNot { it == place.imageUrl }
    }
    // 대표사진 + 갤러리 사진을 한 장씩 옆으로 넘겨보는 하나의 페이저로 합친다
    val allImages = remember(place.imageUrl, galleryImages) { listOfNotNull(place.imageUrl) + galleryImages }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        if (allImages.isNotEmpty()) {
            val pagerState = rememberPagerState(initialPage = 0) { allImages.size }
            Box(modifier = Modifier.fillMaxWidth()) {
                HorizontalPager(state = pagerState, modifier = Modifier.fillMaxWidth()) { page ->
                    AsyncImage(
                        model = allImages[page],
                        contentDescription = place.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f),
                        contentScale = ContentScale.Crop
                    )
                }
                if (allImages.size > 1) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        repeat(allImages.size) { index ->
                            val isActive = pagerState.currentPage == index
                            val dotSize by animateDpAsState(targetValue = if (isActive) 7.dp else 6.dp, animationSpec = tween(180), label = "pagerDotSize")
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .size(dotSize)
                                    .clip(CircleShape)
                                    .background(if (isActive) Color.White else Color.White.copy(alpha = 0.5f))
                            )
                        }
                    }
                }
            }
        } else {
            // TourAPI에 대표사진이 없는 곳들이 꽤 많아서, 빈 공간 대신 카테고리 아이콘을 보여준다
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .background(AccentGreenSoft),
                contentAlignment = Alignment.Center
            ) {
                Text(text = placeholderEmojiFor(place.contentTypeId), fontSize = 56.sp)
            }
        }

        Column(modifier = Modifier.padding(18.dp)) {
            val infoBadges = buildList {
                place.useTime?.let { add("이용시간" to it) }
                place.restDate?.let { add("휴무일" to it) }
                place.parking?.let { add("주차" to it) }
                place.babyCarriageAllowed?.takeIf { it.isNotBlank() }?.let { add("유모차 대여" to it) }
                if (place.hasKidsFacility == true) add("아이 동반" to "놀이시설 있음")
                place.tel?.let { add("전화" to it) }
            }

            if (infoBadges.isNotEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(text = "맞춤정보", style = AppTextStyles.body, fontWeight = FontWeight.Bold, color = TextDark)
                Spacer(modifier = Modifier.height(8.dp))
                InfoBadgeBox(infoBadges)
            }

            if (place.accessibilityBadges.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "무장애 정보", style = AppTextStyles.body, fontWeight = FontWeight.Bold, color = TextDark)
                Spacer(modifier = Modifier.height(8.dp))
                InfoBadgeBox(place.accessibilityBadges)
            }

            if (!place.overview.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(text = "소개", style = AppTextStyles.body, fontWeight = FontWeight.Bold, color = TextDark)
                Spacer(modifier = Modifier.height(8.dp))
                var overviewExpanded by remember(place.id) { mutableStateOf(false) }
                var overviewOverflows by remember(place.id) { mutableStateOf(false) }
                Text(
                    text = place.overview,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                    color = TextDark,
                    maxLines = if (overviewExpanded) Int.MAX_VALUE else 3,
                    overflow = TextOverflow.Ellipsis,
                    onTextLayout = { result -> if (!overviewExpanded) overviewOverflows = result.hasVisualOverflow },
                    modifier = Modifier.animateContentSize(animationSpec = tween(220))
                )
                if (overviewOverflows) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (overviewExpanded) "접기" else "더보기",
                        style = AppTextStyles.caption,
                        fontWeight = FontWeight.SemiBold,
                        color = AccentGreen,
                        modifier = Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { overviewExpanded = !overviewExpanded }
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text(text = "위치", style = AppTextStyles.body, fontWeight = FontWeight.Bold, color = TextDark)
            Spacer(modifier = Modifier.height(8.dp))
            if (place.latitude != null && place.longitude != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(14.dp))
                ) {
                    KakaoMapView(
                        latitude = place.latitude,
                        longitude = place.longitude,
                        modifier = Modifier.fillMaxSize(),
                        places = listOf(
                            TourPlace(
                                id = place.id,
                                contentTypeId = place.contentTypeId,
                                title = place.title,
                                address = place.address,
                                imageUrl = place.imageUrl,
                                tel = place.tel,
                                latitude = place.latitude,
                                longitude = place.longitude,
                                subCategory = null
                            )
                        ),
                        selectedMarkerId = place.id
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            Text(text = place.address, style = AppTextStyles.bodySmall, color = TextGray)

            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
private fun InfoBadgeBox(badges: List<Pair<String, String>>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardBackgroundGray)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        badges.forEach { (label, value) ->
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = label,
                    style = AppTextStyles.bodySmall,
                    color = TextGray,
                    modifier = Modifier.width(84.dp)
                )
                Text(
                    text = value,
                    style = AppTextStyles.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = TextDark,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/** contentTypeId만으로는 음식점(39)이 FOOD인지 CAFE인지 */
private fun sourceTypeFromContentTypeId(contentTypeId: String): String? = when (contentTypeId) {
    TourCategory.ATTRACTION.contentTypeId.toString() -> TourCategory.ATTRACTION.name
    TourCategory.STAY.contentTypeId.toString() -> TourCategory.STAY.name
    TourCategory.FOOD.contentTypeId.toString() -> TourCategory.FOOD.name
    // 문화시설(14)/쇼핑(38)은 다른 카테고리와 콘텐츠타입이 겹치지 않아 근사치가 아니라 정확하다
    TourCategory.CULTURE.contentTypeId.toString() -> TourCategory.CULTURE.name
    TourCategory.SHOPPING.contentTypeId.toString() -> TourCategory.SHOPPING.name
    else -> null
}

/** 길찾기를 연다 */
internal fun openExternalNavigation(context: android.content.Context, lat: Double, lon: Double, name: String) {
    try {
        val uri = Uri.parse("https://map.kakao.com/link/to/${Uri.encode(name)},$lat,$lon")
        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
    } catch (e: ActivityNotFoundException) {
        // 브라우저조차 전혀 없는 등 극히 드문 경우 — 조용히 무시
    }
}
