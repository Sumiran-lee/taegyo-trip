package com.example.baby_trip_finall.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.baby_trip_finall.ui.theme.AccentGreen
import com.example.baby_trip_finall.ui.theme.AccentGreenDark
import com.example.baby_trip_finall.ui.theme.AccentGreenSoft
import com.example.baby_trip_finall.ui.theme.AccentPinkSoft
import com.example.baby_trip_finall.ui.theme.AppBackground
import com.example.baby_trip_finall.ui.theme.TextDark
import com.example.baby_trip_finall.ui.theme.TextGray

private const val MAX_WEEK = 40
private const val PLACEHOLDER_TEXT = "아직 준비되지 않은 정보예요. 곧 채워질 예정이에요!"
private val CardShadowColor = Color.Black.copy(alpha = 0.08f)

/** "이시기엔" 탭 콘텐츠. 카드들을 순서대로 세로로 쌓아서 스크롤만 내리면 전부 볼 수 있는 구조 */
@Composable
fun PregnancyWeekTrackerContent(
    currentWeek: Int?,
    guardianRole: String? = null,
    onRegisterClick: () -> Unit = {}
) {
    if (currentWeek == null) {
        EmptyWeekState(onRegisterClick = onRegisterClick)
        return
    }

    val week = currentWeek.coerceIn(1, MAX_WEEK)
    val weekInfo = findPregnancyWeekInfo(week)
    val showDadTipByDefault = guardianRole != "아빠" && guardianRole != "예비 아빠"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SummaryCard(week = week, weekInfo = weekInfo)

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MiniInfoCard(
                modifier = Modifier.weight(1f),
                icon = "🍑",
                label = "아기는 지금",
                value = weekInfo?.babySizeCompare?.takeIf { it.isNotBlank() } ?: "곧 알려드릴게요"
            )
            MiniInfoCard(
                modifier = Modifier.weight(1f),
                icon = "💗",
                label = "엄마 몸은",
                value = weekInfo?.momSymptomShort?.takeIf { it.isNotBlank() } ?: "곧 알려드릴게요"
            )
        }

        InfoCard(icon = "🧳", title = "이 시기 이런 여행 추천해요") {
            Text(
                text = weekInfo?.travelRecommendation?.takeIf { it.isNotBlank() } ?: PLACEHOLDER_TEXT,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                color = TextDark
            )
        }

        GuardianTipCard(weekInfo = weekInfo, showDadTipByDefault = showDadTipByDefault)
    }
}

/** 상단 요약 카드 — 진한 그린 배경에 D-day, 주차/시기명, 여행 요약, 조건 뱃지를 흰 글자로 보여준다 */
@Composable
private fun SummaryCard(week: Int, weekInfo: PregnancyWeekInfo?) {
    val dDay = ((MAX_WEEK - week) * 7).coerceAtLeast(0)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 8.dp, shape = RoundedCornerShape(24.dp), ambientColor = CardShadowColor, spotColor = CardShadowColor)
            .clip(RoundedCornerShape(24.dp))
            .background(AccentGreen)
            .padding(20.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = if (dDay == 0) "D-DAY" else "D-$dDay",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = AccentGreenDark
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        val stageName = weekInfo?.stageName?.takeIf { it.isNotBlank() }
        Text(
            text = if (stageName != null) "${week}주차, ${stageName}예요" else "${week}주차, 함께하고 있어요",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = weekInfo?.travelSummary?.takeIf { it.isNotBlank() } ?: PLACEHOLDER_TEXT,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = Color.White.copy(alpha = 0.92f)
        )

        val badges = weekInfo?.travelBadges.orEmpty()
        if (badges.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                badges.forEach { badge -> TravelBadge(text = badge) }
            }
        }
    }
}

/** 진한 그린 카드 위에서 또렷하게 보이도록 반투명 흰 배경을 쓴 여행 조건 뱃지 */
@Composable
private fun TravelBadge(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.22f))
            .padding(horizontal = 12.dp, vertical = 5.dp)
    ) {
        Text(text = text, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
    }
}

/** "아기는 지금" / "엄마 몸은" 처럼 아이콘 + 한 줄 요약만 보여주는 작은 카드. 2개가 나란히 놓인다 */
@Composable
private fun MiniInfoCard(modifier: Modifier = Modifier, icon: String, label: String, value: String) {
    Column(
        modifier = modifier
            .shadow(elevation = 3.dp, shape = RoundedCornerShape(18.dp), ambientColor = CardShadowColor, spotColor = CardShadowColor)
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .padding(start = 14.dp, end = 14.dp, top = 18.dp, bottom = 14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(AccentPinkSoft),
            contentAlignment = Alignment.Center
        ) {
            Text(text = icon, fontSize = 18.sp)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = label, fontSize = 12.sp, color = TextGray)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextDark)
    }
}

@Composable
private fun GuardianTipCard(weekInfo: PregnancyWeekInfo?, showDadTipByDefault: Boolean) {
    var showDadTip by remember(showDadTipByDefault) { mutableStateOf(showDadTipByDefault) }

    InfoCard(
        icon = if (showDadTip) "👨" else "🤱",
        title = if (showDadTip) "아빠는 이렇게 해주세요" else "엄마는 이렇게 해주세요",
        trailing = {
            Text(
                text = if (showDadTip) "엄마 할 일 보기" else "아빠 할 일 보기",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = AccentGreen,
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { showDadTip = !showDadTip }
            )
        }
    ) {
        val content = if (showDadTip) weekInfo?.dadToDo else weekInfo?.momToDo
        Text(
            text = content?.takeIf { it.isNotBlank() } ?: PLACEHOLDER_TEXT,
            fontSize = 14.sp,
            lineHeight = 21.sp,
            color = TextDark
        )
    }
}

/** 흰 배경의 둥근 카드. 은은한 그림자로 떠 있는 느낌을 주고, 제목 앞에 원형 이모지 배지를 단다 */
@Composable
private fun InfoCard(
    icon: String,
    title: String,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 3.dp, shape = RoundedCornerShape(20.dp), ambientColor = CardShadowColor, spotColor = CardShadowColor)
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .padding(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(AccentGreenSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = icon, fontSize = 15.sp)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
            }
            trailing?.invoke()
        }
        Spacer(modifier = Modifier.height(12.dp))
        content()
    }
}

@Composable
private fun EmptyWeekState(onRegisterClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Text(text = "🤰", fontSize = 40.sp)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "출산예정일을 등록하면\n임신 주차에 맞는 정보를 보여드려요",
                fontSize = 14.sp,
                color = TextGray,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "출산예정일 등록하러 가기",
                color = AccentGreen,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onRegisterClick
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PregnancyWeekTrackerContentPreview() {
    PregnancyWeekTrackerContent(currentWeek = 15, guardianRole = "엄마")
}
