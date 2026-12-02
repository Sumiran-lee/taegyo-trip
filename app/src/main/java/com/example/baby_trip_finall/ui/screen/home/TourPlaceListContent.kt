package com.example.baby_trip_finall.ui.screen.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.baby_trip_finall.R
import com.example.baby_trip_finall.data.tour.AccessibilityFilter
import com.example.baby_trip_finall.data.tour.BarrierFreeItem
import com.example.baby_trip_finall.data.tour.DraftCourseHolder
import com.example.baby_trip_finall.data.tour.FavoritePlace
import com.example.baby_trip_finall.data.tour.FavoritesStore
import com.example.baby_trip_finall.data.tour.addPlace
import com.example.baby_trip_finall.data.tour.contains
import com.example.baby_trip_finall.data.tour.TourCategory
import com.example.baby_trip_finall.data.tour.TourPlace
import com.example.baby_trip_finall.data.tour.TourRepository
import com.example.baby_trip_finall.data.tour.placeholderEmojiFor
import com.example.baby_trip_finall.ui.theme.AccentGreen
import com.example.baby_trip_finall.ui.theme.AccentGreenDark
import com.example.baby_trip_finall.ui.theme.AccentGreenSoft
import com.example.baby_trip_finall.ui.theme.AppBackground
import com.example.baby_trip_finall.ui.theme.AppTextStyles
import com.example.baby_trip_finall.ui.theme.CardBackgroundGray
import com.example.baby_trip_finall.ui.theme.ErrorRed
import com.example.baby_trip_finall.ui.theme.TextDark
import com.example.baby_trip_finall.ui.theme.TextGray
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private val CardShadowColor = Color.Black.copy(alpha = 0.06f)

@Composable
fun TourPlaceListContent(
    region: String,
    category: TourCategory,
    searchQuery: String = "",
    activeFilters: Set<AccessibilityFilter> = emptySet(),
    onPlaceClick: (TourPlace) -> Unit = {},
    addToTripMode: Boolean = false
) {
    val context = LocalContext.current
    var isLoading by remember(region, category) { mutableStateOf(true) }
    var places by remember(region, category) { mutableStateOf<List<TourPlace>>(emptyList()) }
    var errorMessage by remember(region, category) { mutableStateOf<String?>(null) }
    var myLatitude by remember { mutableStateOf<Double?>(null) }
    var myLongitude by remember { mutableStateOf<Double?>(null) }

    // 조건 필터를 하나라도 켜면, 지금 보이는 장소들의 무장애 정보를 병렬로 받아와서 캐시해둔다
    var accessibilityCache by remember(region, category) { mutableStateOf<Map<String, BarrierFreeItem?>>(emptyMap()) }
    var generalParkingCache by remember(region, category) { mutableStateOf<Map<String, String?>>(emptyMap()) }
    var isLoadingFilters by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        fetchCurrentLocation(context)?.let {
            myLatitude = it.latitude
            myLongitude = it.longitude
        }
    }

    LaunchedEffect(region, category) {
        isLoading = true
        errorMessage = null
        // 웰니스(요가원·스파 등)는 TourAPI 지역 코드 체계가 아니라 별도 서비스라 다른 함수로 받는다
        val result = if (category == TourCategory.WELLNESS) {
            TourRepository.getWellnessPlaces(region)
        } else {
            TourRepository.getPlaces(region, category)
        }
        result
            .onSuccess { places = it }
            .onFailure { errorMessage = "정보를 불러오지 못했어요" }
        isLoading = false
    }

    LaunchedEffect(places, activeFilters) {
        if (activeFilters.isEmpty()) return@LaunchedEffect
        isLoadingFilters = true
        coroutineScope {
            val missingIds = places.map { it.id }.filter { it !in accessibilityCache }
            if (missingIds.isNotEmpty()) {
                val fetched = missingIds.map { id -> async { id to TourRepository.getAccessibilityInfo(id) } }.awaitAll()
                accessibilityCache = accessibilityCache + fetched.toMap()
            }

            if (AccessibilityFilter.PARKING in activeFilters) {
                val missingParking = places.filter { it.id !in generalParkingCache }
                if (missingParking.isNotEmpty()) {
                    val fetched = missingParking
                        .map { place -> async { place.id to TourRepository.getGeneralParkingInfo(place.id, place.contentTypeId) } }
                        .awaitAll()
                    generalParkingCache = generalParkingCache + fetched.toMap()
                }
            }
        }
        isLoadingFilters = false
    }

    val visiblePlaces = remember(places, searchQuery, activeFilters, accessibilityCache, generalParkingCache) {
        places
            .filter { searchQuery.isBlank() || it.title.contains(searchQuery, ignoreCase = true) }
            .filter { place ->
                if (activeFilters.isEmpty()) return@filter true
                val info = accessibilityCache[place.id]
                activeFilters.all { filter ->
                    val hasBarrierFreeInfo = info != null && filter.field(info).isNotBlank()
                    if (filter == AccessibilityFilter.PARKING) {
                        val general = generalParkingCache[place.id]
                        hasBarrierFreeInfo || (general != null && general.contains("가능") && !general.contains("불가능"))
                    } else {
                        hasBarrierFreeInfo
                    }
                }
            }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        when {
            isLoading -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = AccentGreen
            )

            errorMessage != null -> Text(
                text = errorMessage.orEmpty(),
                color = TextGray,
                style = AppTextStyles.body,
                modifier = Modifier.align(Alignment.Center)
            )

            places.isEmpty() -> Text(
                text = "이 지역에는 아직 등록된 정보가 없어요",
                color = TextGray,
                style = AppTextStyles.body,
                modifier = Modifier.align(Alignment.Center)
            )

            isLoadingFilters && visiblePlaces.isEmpty() -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = AccentGreen
            )

            visiblePlaces.isEmpty() -> Text(
                text = if (activeFilters.isNotEmpty()) "조건에 맞는 곳이 없어요" else "\"$searchQuery\"에 대한 검색 결과가 없어요",
                color = TextGray,
                style = AppTextStyles.body,
                modifier = Modifier.align(Alignment.Center)
            )

            else -> LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 130.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(visiblePlaces, key = { _, place -> place.id }) { index, place ->
                    val progress = remember(place.id) { Animatable(0f) }
                    LaunchedEffect(place.id) {
                        delay(minOf(index * 25, 200).toLong())
                        progress.animateTo(1f, animationSpec = tween(220))
                    }
                    Box(
                        modifier = Modifier.graphicsLayer {
                            alpha = progress.value
                            translationY = (1f - progress.value) * 14f
                        }
                    ) {
                        TourPlaceCard(
                            place = place,
                            category = category,
                            distanceText = distanceLabel(myLatitude, myLongitude, place),
                            onClick = { onPlaceClick(place) },
                            addToTripMode = addToTripMode
                        )
                    }
                }
            }
        }
    }
}

/** 내 현위치가 있으면 "12.3km", 없으면 주소를 대신 보여준다 */
private fun distanceLabel(myLat: Double?, myLon: Double?, place: TourPlace): String {
    val lat = place.latitude
    val lon = place.longitude
    if (myLat != null && myLon != null && lat != null && lon != null) {
        val km = com.example.baby_trip_finall.data.tour.distanceKm(myLat, myLon, lat, lon)
        val rounded = (km * 10).roundToInt() / 10.0
        return "${rounded}km"
    }
    return place.address.ifBlank { "주소 정보 없음" }
}

@Composable
private fun TourPlaceCard(place: TourPlace, category: TourCategory, distanceText: String, onClick: () -> Unit, addToTripMode: Boolean = false) {
    val context = LocalContext.current
    var isFavorite by remember(place.id) { mutableStateOf(FavoritesStore.isFavorite(context, place.id)) }
    var addedToTrip by remember(place.id) { mutableStateOf(DraftCourseHolder.contains(place.id)) }
    val cardInteractionSource = remember { MutableInteractionSource() }
    val isCardPressed by cardInteractionSource.collectIsPressedAsState()
    val cardScale by animateFloatAsState(targetValue = if (isCardPressed) 0.97f else 1f, animationSpec = tween(120), label = "tourPlaceCardScale")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .scale(cardScale)
            .shadow(elevation = 3.dp, shape = RoundedCornerShape(16.dp), ambientColor = CardShadowColor, spotColor = CardShadowColor)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .clickable(
                interactionSource = cardInteractionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .background(if (place.imageUrl != null) CardBackgroundGray else AccentGreenSoft)
        ) {
            if (place.imageUrl != null) {
                AsyncImage(
                    model = place.imageUrl,
                    contentDescription = place.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Text(
                    text = placeholderEmojiFor(place.contentTypeId),
                    fontSize = 34.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.9f))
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
                                sourceType = category.name
                            )
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = if (isFavorite) R.drawable.ic_fill_heart else R.drawable.ic_heart),
                    contentDescription = if (isFavorite) "저장됨" else "저장하기",
                    colorFilter = ColorFilter.tint(if (isFavorite) ErrorRed else TextGray),
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = place.title,
                style = AppTextStyles.caption,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = distanceText,
                style = AppTextStyles.label,
                fontWeight = FontWeight.Normal,
                color = TextGray
            )
            if (addToTripMode) {
                Spacer(modifier = Modifier.height(6.dp))
                val chipColor by animateColorAsState(
                    targetValue = if (addedToTrip) AccentGreenSoft else AccentGreen,
                    animationSpec = tween(180),
                    label = "addToTripChipColor"
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(chipColor)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            enabled = !addedToTrip
                        ) {
                            DraftCourseHolder.addPlace(place, category)
                            addedToTrip = true
                        }
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (addedToTrip) "추가됨 ✓" else "+ 이 여행에 추가",
                        style = AppTextStyles.label,
                        fontWeight = FontWeight.Bold,
                        color = if (addedToTrip) AccentGreenDark else Color.White
                    )
                }
            }
        }
    }
}
