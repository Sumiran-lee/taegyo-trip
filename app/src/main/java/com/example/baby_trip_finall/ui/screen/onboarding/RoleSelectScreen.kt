package com.example.baby_trip_finall.ui.screen.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.baby_trip_finall.ui.theme.AppBackground
import com.example.baby_trip_finall.ui.theme.AppTextStyles
import com.example.baby_trip_finall.ui.theme.TextDark
import com.example.baby_trip_finall.ui.theme.TextGray

/** 태명·출산예정일과 함께 저장되는 보호자 역할 선택 옵션 */
private val ROLE_OPTIONS = listOf(
    Triple("엄마", "🤰🏻", "임신과 태교 여행 정보를 알려드려요"),
    Triple("아빠", "👨🏻", "아빠를 위한 여행 정보도 준비했어요")
)

/** 온보딩 — 역할 선택. Welcome 다음, 출산예정일 입력 전에 나온다 */
@Composable
fun RoleSelectScreen(
    onBack: () -> Unit,
    onSelect: (role: String) -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .safeDrawingPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.offset(x = 16.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "뒤로가기",
                    tint = TextDark
                )
            }
        }

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(300)) + slideInVertically(tween(300)) { it / 8 }
        ) {
        Column(modifier = Modifier.padding(horizontal = 28.dp)) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "누구신가요?",
                style = AppTextStyles.screenTitle,
                color = TextDark
            )
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "엄마인지 아빠인지 알려주시면\n딱 맞는 정보를 드릴게요",
                style = AppTextStyles.bodySmall,
                color = TextGray
            )

            Spacer(modifier = Modifier.height(32.dp))

            ROLE_OPTIONS.forEach { (label, emoji, subtitle) ->
                SelectionCard(
                    icon = { Text(text = emoji, fontSize = 22.sp) },
                    title = label,
                    subtitle = subtitle,
                    isSelected = false,
                    onClick = { onSelect(label) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RoleSelectScreenPreview() {
    RoleSelectScreen(onBack = {}, onSelect = {})
}
