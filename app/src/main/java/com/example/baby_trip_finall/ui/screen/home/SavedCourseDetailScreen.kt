package com.example.baby_trip_finall.ui.screen.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.example.baby_trip_finall.data.hospital.HospitalMarker
import com.example.baby_trip_finall.data.tour.SavedCourse
import com.example.baby_trip_finall.data.tour.SavedCoursePlace
import com.example.baby_trip_finall.data.tour.SavedCourseStore
import com.example.baby_trip_finall.data.tour.TourCategory
import com.example.baby_trip_finall.data.tour.toTourPlace
import com.example.baby_trip_finall.ui.theme.AccentGreen
import com.example.baby_trip_finall.ui.theme.AccentGreenSoft
import com.example.baby_trip_finall.ui.theme.AppBackground
import com.example.baby_trip_finall.ui.theme.AppTextStyles
import com.example.baby_trip_finall.ui.theme.ErrorRed
import com.example.baby_trip_finall.ui.theme.TextDark
import com.example.baby_trip_finall.ui.theme.TextGray

@Composable
fun SavedCourseDetailScreen(courseId: String, onBack: () -> Unit, onViewOnMap: (String) -> Unit = {}) {
    val context = LocalContext.current
    var course by remember { mutableStateOf<SavedCourse?>(null) }
    var loaded by remember { mutableStateOf(false) }
    LaunchedEffect(courseId) {
        course = SavedCourseStore.get(context, courseId)
        loaded = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "뒤로가기", tint = TextDark)
            }
            Spacer(modifier = Modifier.weight(1f))
            val current = course
            if (current != null) {
                IconButton(onClick = { SavedCourseStore.remove(context, current.id); onBack() }) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_fill_heart),
                        contentDescription = "삭제",
                        colorFilter = ColorFilter.tint(ErrorRed),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        val current = course
        if (!loaded) {
            return@Column
        }
        if (current == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = "저장된 코스를 찾을 수 없어요", style = AppTextStyles.bodySmall, color = TextGray)
            }
            return@Column
        }

        val entranceProgress = remember(current.id) { Animatable(0f) }
        LaunchedEffect(current.id) { entranceProgress.animateTo(1f, animationSpec = tween(260)) }
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.graphicsLayer {
                alpha = entranceProgress.value
                translationY = (1f - entranceProgress.value) * 12f
            }
        ) {
            // 콩알이 아이콘 없이 코스 이름만 — KongiChatScreen 결과 화면 제목과 톤 맞춤
            item {
                Text(text = current.name, style = AppTextStyles.sectionTitle, fontWeight = FontWeight.Bold, color = TextDark)
            }
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.5f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(AccentGreenSoft)
                ) {
                    if (current.destination.imageUrl != null) {
                        AsyncImage(
                            model = current.destination.imageUrl,
                            contentDescription = current.destination.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        // 사진이 밝으면 흰 글씨가 안 보인다는 지적
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.1f),
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.75f)
                                        ),
                                        startY = 0f,
                                        endY = Float.POSITIVE_INFINITY
                                    )
                                )
                        )
                    }
                    Column(modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                        Text(text = current.destination.title, style = AppTextStyles.cardTitle, fontWeight = FontWeight.Bold, color = if (current.destination.imageUrl != null) Color.White else TextDark)
                        Text(text = current.destination.address, style = AppTextStyles.caption, color = if (current.destination.imageUrl != null) Color.White.copy(alpha = 0.9f) else TextGray)
                    }
                }
            }
            // "지도로 보기" — 알약 테두리 대신 아이콘+텍스트 링크 스타일
            item {
                Row(
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onViewOnMap(current.id) }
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
                    Text(text = "지도로 보기", style = AppTextStyles.label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = AccentGreen)
                }
            }
            if (current.moreAttractions.isNotEmpty()) {
                item { SavedSectionTitle("이 근처 갈만한 곳") }
                item { SavedPlaceRow(places = current.moreAttractions) }
            }
            val hasHospital = current.hospitalName != null
            val hasQuickInfo = current.restrooms.isNotEmpty() || current.convenienceStores.isNotEmpty()
            if (hasHospital || hasQuickInfo || current.dangerZoneNote != null) {
                item { SavedSectionTitle("빠른 정보") }
            }
            if (hasHospital) {
                item {
                    HospitalResultCard(
                        hospital = HospitalMarker(
                            id = "saved_hospital",
                            name = current.hospitalName.orEmpty(),
                            address = current.hospitalAddress.orEmpty(),
                            tel = current.hospitalTel,
                            latitude = current.hospitalLatitude ?: 0.0,
                            longitude = current.hospitalLongitude ?: 0.0,
                            distanceKm = null,
                            hours = null
                        ),
                        canDeliver = current.hospitalCanDeliver
                    )
                }
            }
            if (hasQuickInfo) {
                item {
                    val items = buildList {
                        if (current.restrooms.isNotEmpty()) {
                            add(QuickInfoItem(R.drawable.ic_restroom, "화장실 ${current.restrooms.size}곳", current.restrooms.first().name))
                        }
                        if (current.convenienceStores.isNotEmpty()) {
                            add(QuickInfoItem(R.drawable.ic_convenience, "근처 편의점·과일", current.convenienceStores.first().name))
                        }
                    }
                    QuickInfoGrid(items)
                }
            }
            if (current.dangerZoneNote != null) {
                item {
                    ResultInfoCard(
                        iconRes = R.drawable.ic_bike,
                        title = "주의구역",
                        subtitle = "근처에 자전거 사고 다발 구간 있어요\n보행 시 조심하세요!",
                        detail = current.dangerZoneNote,
                        borderColor = ErrorRed,
                        iconTint = ErrorRed,
                        iconBg = Color(0xFFFBEAE8)
                    )
                }
            }
            if (hasHospital || hasQuickInfo || current.dangerZoneNote != null) {
                item {
                    Text(text = "*빠른정보 위치는 지도에서 확인하실 수 있어요", style = AppTextStyles.caption, color = Color.Red)
                }
            }
            if (current.stays.isNotEmpty()) {
                item { SavedSectionTitle("근처 숙소") }
                item { SavedPlaceRow(places = current.stays) }
            }
            if (current.cafes.isNotEmpty()) {
                item { SavedSectionTitle("근처 카페") }
                item { SavedPlaceRow(places = current.cafes) }
            }
            if (current.food.isNotEmpty()) {
                item { SavedSectionTitle("근처 음식점") }
                item { SavedPlaceRow(places = current.food) }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun SavedSectionTitle(text: String) {
    Text(text = text, style = AppTextStyles.body, fontWeight = FontWeight.Bold, color = TextDark, modifier = Modifier.padding(horizontal = 4.dp))
}

/** "이 근처 갈만한 곳"/"근처 숙소"/"근처 카페"/"근처 음식점" 공용 가로 스크롤 줄 */
@Composable
private fun SavedPlaceRow(places: List<SavedCoursePlace>) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(places) { place ->
            NearbyPlaceCard(
                place = place.toTourPlace(),
                myLocation = null,
                category = TourCategory.ATTRACTION,
                onClick = {},
                showFavorite = false
            )
        }
    }
}