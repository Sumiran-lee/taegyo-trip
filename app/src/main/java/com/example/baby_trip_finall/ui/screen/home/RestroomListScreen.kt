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
import androidx.compose.foundation.lazy.items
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
import com.example.baby_trip_finall.data.tour.Restroom
import com.example.baby_trip_finall.data.tour.RestroomRepository
import com.example.baby_trip_finall.ui.theme.AccentGreen
import com.example.baby_trip_finall.ui.theme.AccentGreenDark
import com.example.baby_trip_finall.ui.theme.AccentGreenSoft
import com.example.baby_trip_finall.ui.theme.AppBackground
import com.example.baby_trip_finall.ui.theme.AppTextStyles
import com.example.baby_trip_finall.ui.theme.TextDark
import com.example.baby_trip_finall.ui.theme.TextGray

private val CardShadowColor = Color.Black.copy(alpha = 0.06f)

@Composable
fun RestroomListScreen(regionText: String, onBack: () -> Unit) {
    var isLoading by remember(regionText) { mutableStateOf(true) }
    var restrooms by remember(regionText) { mutableStateOf<List<Restroom>>(emptyList()) }
    var errorMessage by remember(regionText) { mutableStateOf<String?>(null) }

    LaunchedEffect(regionText) {
        isLoading = true
        errorMessage = null
        RestroomRepository.getRestrooms(regionText)
            .onSuccess { restrooms = it }
            .onFailure { errorMessage = "화장실 정보를 불러오지 못했어요" }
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
            Column {
                Text(text = "화장실 찾기", style = AppTextStyles.cardTitle, color = TextDark)
                Text(text = regionText, style = AppTextStyles.caption, color = TextGray)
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

                restrooms.isEmpty() -> Text(
                    text = "이 지역엔 등록된 화장실 정보가 없어요",
                    color = TextGray,
                    style = AppTextStyles.body,
                    modifier = Modifier.align(Alignment.Center)
                )

                else -> {
                    val alpha = remember(regionText) { Animatable(0f) }
                    LaunchedEffect(alpha) { alpha.animateTo(1f, animationSpec = tween(300)) }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { this.alpha = alpha.value },
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(restrooms, key = { it.name + it.address }) { restroom -> RestroomCard(restroom) }
                    }
                }
            }
        }
    }
}

@Composable
private fun RestroomCard(restroom: Restroom) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 3.dp, shape = RoundedCornerShape(18.dp), ambientColor = CardShadowColor, spotColor = CardShadowColor)
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .padding(16.dp)
    ) {
        Text(text = restroom.name, style = AppTextStyles.cardTitle, color = TextDark)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = restroom.address, style = AppTextStyles.caption, color = TextGray)

        if (restroom.openHours.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = "개방시간 ${restroom.openHours}", style = AppTextStyles.caption, color = AccentGreenDark, fontWeight = FontWeight.SemiBold)
        }

        val badges = buildList {
            if (restroom.hasDiaperChangingStation) add("기저귀교환대")
            if (restroom.hasAccessibleToilet) add("장애인화장실")
            if (restroom.hasEmergencyBell) add("비상벨")
        }
        if (badges.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                badges.forEach { label ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(AccentGreenSoft)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(text = label, style = AppTextStyles.label, color = AccentGreenDark)
                    }
                }
            }
        }
    }
}
