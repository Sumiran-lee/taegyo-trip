package com.example.baby_trip_finall.ui.screen.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.baby_trip_finall.ui.theme.AccentGreen
import com.example.baby_trip_finall.ui.theme.AccentGreenDark
import com.example.baby_trip_finall.ui.theme.AppBackground
import com.example.baby_trip_finall.ui.theme.AppTextStyles
import com.example.baby_trip_finall.ui.theme.CardBackgroundGray
import com.example.baby_trip_finall.ui.theme.TextDark
import com.example.baby_trip_finall.ui.theme.TextGray
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 로그인 성공 후 도착하는 "MY" 탭 — 태아 정보를 별도 화면으로 안 빼고 여기서 바로 보여준다 */
@Composable
fun HomeScreen(
    userLabel: String,
    currentWeek: Int?,
    babyName: String?,
    guardianRole: String?,
    dueDateMillis: Long?,
    isPreparing: Boolean,
    onEditInfo: () -> Unit = {},
    onOpenWelfareBenefits: () -> Unit = {},
    onOpenDataSources: () -> Unit = {},
    onLogout: () -> Unit
) {
    val title = when {
        !babyName.isNullOrBlank() && !guardianRole.isNullOrBlank() -> "$babyName $guardianRole"
        !guardianRole.isNullOrBlank() -> guardianRole
        else -> userLabel
    }

    val editInteraction = remember { MutableInteractionSource() }
    val editPressed by editInteraction.collectIsPressedAsState()
    val editScale by animateFloatAsState(targetValue = if (editPressed) 0.97f else 1f, label = "editInfoScale")
    var showLogoutDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .safeDrawingPadding()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        ProfileHeader(title = title, userLabel = userLabel, onEditClick = onEditInfo)

        Spacer(modifier = Modifier.height(20.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            InfoCard(icon = Icons.Outlined.Info, label = "상태", value = if (isPreparing) "출산 준비중" else "임신중")
            InfoCard(icon = Icons.Outlined.Groups, label = "보호자", value = guardianRole ?: "-")
            if (!isPreparing) {
                val dateFormatter = remember { SimpleDateFormat("yyyy.MM.dd", Locale.KOREA) }
                InfoCard(
                    icon = Icons.Outlined.DateRange,
                    label = "출산예정일",
                    value = dueDateMillis?.let { dateFormatter.format(Date(it)) } ?: "-"
                )
                InfoCard(icon = Icons.Outlined.CalendarMonth, label = "주수", value = currentWeek?.let { "${it}주차" } ?: "-")
            }

            WelfareBenefitsLinkCard(onClick = onOpenWelfareBenefits)
            DataSourceLinkCard(onClick = onOpenDataSources)
        }

        Spacer(modifier = Modifier.height(10.dp))

        TextButton(
            onClick = { showLogoutDialog = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "로그아웃", style = AppTextStyles.bodyLarge, fontWeight = FontWeight.Medium, color = TextGray)
        }

        if (showLogoutDialog) {
            AlertDialog(
                onDismissRequest = { showLogoutDialog = false },
                title = { Text(text = "로그아웃", style = AppTextStyles.bodyLarge, fontWeight = FontWeight.Bold, color = TextDark) },
                text = { Text(text = "정말 로그아웃 하시겠어요?", style = AppTextStyles.body, color = TextGray) },
                confirmButton = {
                    TextButton(onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }) {
                        Text(text = "로그아웃", color = AccentGreenDark, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showLogoutDialog = false }) {
                        Text(text = "취소", color = TextGray)
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun ProfileHeader(title: String, userLabel: String, onEditClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(AccentGreen.copy(alpha = 0.10f))
            .padding(start = 20.dp, end = 8.dp, top = 20.dp, bottom = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(50))
                .background(AccentGreen),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = Icons.Outlined.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = AppTextStyles.screenTitle, fontWeight = FontWeight.Bold, color = TextDark)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = userLabel, style = AppTextStyles.bodySmall, color = TextGray)
        }
        IconButton(onClick = onEditClick) {
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = "정보 수정",
                tint = AccentGreenDark,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/** 정보 한 줄을 아이콘 + 라벨 + 값이 있는 카드로 보여준다 */
@Composable
private fun InfoCard(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardBackgroundGray)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = AccentGreenDark, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(text = label, style = AppTextStyles.body, color = TextGray, modifier = Modifier.weight(1f))
        Text(text = value, style = AppTextStyles.body, fontWeight = FontWeight.Bold, color = TextDark)
    }
}

/** "임신·출산 지원 혜택" 진입 카드 */
@Composable
private fun WelfareBenefitsLinkCard(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(AccentGreen.copy(alpha = 0.08f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = Icons.Outlined.CardGiftcard, contentDescription = null, tint = AccentGreenDark, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "임신·출산 지원 혜택",
            style = AppTextStyles.body,
            fontWeight = FontWeight.SemiBold,
            color = TextDark,
            modifier = Modifier.weight(1f)
        )
        Icon(imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextGray, modifier = Modifier.size(20.dp))
    }
}

/** "데이터 출처" 진입 카드 */
@Composable
private fun DataSourceLinkCard(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardBackgroundGray)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = Icons.Outlined.Info, contentDescription = null, tint = TextGray, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "데이터 출처",
            style = AppTextStyles.body,
            fontWeight = FontWeight.SemiBold,
            color = TextDark,
            modifier = Modifier.weight(1f)
        )
        Icon(imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextGray, modifier = Modifier.size(20.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    HomeScreen(
        userLabel = "test@baby.com",
        currentWeek = 20,
        babyName = "짱이",
        guardianRole = "엄마",
        dueDateMillis = System.currentTimeMillis(),
        isPreparing = false,
        onLogout = {}
    )
}