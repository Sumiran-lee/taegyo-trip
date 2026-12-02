package com.example.baby_trip_finall.ui.screen.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.baby_trip_finall.data.tour.DurunubiRepository
import com.example.baby_trip_finall.data.tour.WalkingCourse
import com.example.baby_trip_finall.data.tour.formatDurationMinutes
import com.example.baby_trip_finall.data.tour.walkingCourseLevelLabel
import com.example.baby_trip_finall.ui.theme.AccentGreen
import com.example.baby_trip_finall.ui.theme.AccentGreenDark
import com.example.baby_trip_finall.ui.theme.AccentGreenSoft
import com.example.baby_trip_finall.ui.theme.AppBackground
import com.example.baby_trip_finall.ui.theme.AppTextStyles
import com.example.baby_trip_finall.ui.theme.ErrorRed
import com.example.baby_trip_finall.ui.theme.TextDark
import com.example.baby_trip_finall.ui.theme.TextGray
import kotlinx.coroutines.delay

private val CardShadowColor = Color.Black.copy(alpha = 0.06f)

@Composable
fun WalkingCourseListScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val regionPrefs = remember { context.getSharedPreferences(REGION_PREFS_NAME, android.content.Context.MODE_PRIVATE) }
    val region = regionPrefs.getString(REGION_PREFS_KEY, null)
        ?: REGION_GROUPS.first().let { "${it.province} ${it.cities.first()}" }

    var isLoading by remember { mutableStateOf(true) }
    var courses by remember { mutableStateOf<List<WalkingCourse>>(emptyList()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(region) {
        isLoading = true
        errorMessage = null
        DurunubiRepository.getWalkingCourses(region)
            .onSuccess { courses = it }
            .onFailure { errorMessage = "코스 정보를 불러오지 못했어요" }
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
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "뒤로가기(홈으로)", tint = TextDark)
            }
            Column {
                Text(text = "내 주변 산책 코스", style = AppTextStyles.cardTitle, fontWeight = FontWeight.Bold, color = TextDark)
                Text(text = region, style = AppTextStyles.caption, color = TextGray)
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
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

                courses.isEmpty() -> Text(
                    text = "이 지역엔 등록된 걷기 코스가 없어요",
                    color = TextGray,
                    style = AppTextStyles.body,
                    modifier = Modifier.align(Alignment.Center)
                )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(courses, key = { _, course -> course.id }) { index, course ->
                        val progress = remember(course.id) { Animatable(0f) }
                        LaunchedEffect(course.id) {
                            delay(minOf(index * 30, 240).toLong())
                            progress.animateTo(1f, animationSpec = tween(220))
                        }
                        Box(
                            modifier = Modifier.graphicsLayer {
                                alpha = progress.value
                                translationY = (1f - progress.value) * 16f
                            }
                        ) {
                            WalkingCourseCard(course)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WalkingCourseCard(course: WalkingCourse) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 3.dp, shape = RoundedCornerShape(18.dp), ambientColor = CardShadowColor, spotColor = CardShadowColor)
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = course.title,
                style = AppTextStyles.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = TextDark,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            LevelBadge(level = course.level)
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(text = course.regionLabel, style = AppTextStyles.caption, color = TextGray)

        val infoLine = listOfNotNull(
            course.distanceKm?.let { "총 ${it}km" },
            formatDurationMinutes(course.durationMinutes)?.let { "약 $it" }
        ).joinToString(" · ")

        if (infoLine.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = infoLine, style = AppTextStyles.bodySmall, fontWeight = FontWeight.SemiBold, color = AccentGreenDark)
        }

        if (course.summary.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = course.summary,
                style = AppTextStyles.bodySmall,
                lineHeight = 19.sp,
                color = TextDark
            )
        }
    }
}

@Composable
private fun LevelBadge(level: Int?) {
    val color = when (level) {
        1 -> AccentGreenDark
        3 -> ErrorRed
        else -> TextGray
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(AccentGreenSoft)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text = walkingCourseLevelLabel(level), style = AppTextStyles.label, fontWeight = FontWeight.SemiBold, color = color)
    }
}
