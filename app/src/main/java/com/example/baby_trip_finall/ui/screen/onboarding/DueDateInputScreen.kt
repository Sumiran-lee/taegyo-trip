package com.example.baby_trip_finall.ui.screen.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.baby_trip_finall.ui.theme.AccentGreen
import com.example.baby_trip_finall.ui.theme.AppBackground
import com.example.baby_trip_finall.ui.theme.AppTextStyles
import com.example.baby_trip_finall.ui.theme.NeutralBorder
import com.example.baby_trip_finall.ui.theme.TextDark
import com.example.baby_trip_finall.ui.theme.TextGray
import com.example.baby_trip_finall.ui.theme.TextLightGray
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 온보딩 4단계 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DueDateInputScreen(
    dueDateMillis: Long?,
    babyNames: List<String>,
    onBack: () -> Unit,
    onDueDateSelected: (Long) -> Unit,
    onBabyNameChange: (index: Int, value: String) -> Unit,
    onAddBabyName: () -> Unit,
    onRemoveBabyName: (index: Int) -> Unit,
    onRegister: () -> Unit,
    onSkip: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val dateFormatter = remember { SimpleDateFormat("yyyy.MM.dd", Locale.KOREA) }
    val dueDateText = dueDateMillis?.let { dateFormatter.format(Date(it)) }

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val registerInteraction = remember { MutableInteractionSource() }
    val registerPressed by registerInteraction.collectIsPressedAsState()
    val registerScale by animateFloatAsState(targetValue = if (registerPressed) 0.97f else 1f, label = "registerScale")

    val fieldColors = TextFieldDefaults.colors(
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        focusedIndicatorColor = AccentGreen,
        unfocusedIndicatorColor = NeutralBorder,
        cursorColor = AccentGreen
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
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
                text = "출산 예정일과 태명을\n입력해 주세요.",
                style = AppTextStyles.screenTitle,
                color = TextDark
            )

            Spacer(modifier = Modifier.height(28.dp))

            DueDateField(
                value = dueDateText,
                onClick = { showDatePicker = true }
            )

            Spacer(modifier = Modifier.height(20.dp))

            babyNames.forEachIndexed { index, name ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { onBabyNameChange(index, it) },
                        placeholder = { Text("태명을 입력해주세요") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = fieldColors,
                        modifier = Modifier.weight(1f)
                    )
                    if (index != 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        RemoveTwinButton(onClick = { onRemoveBabyName(index) })
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            AddTwinButton(onClick = onAddBabyName)

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onRegister,
                enabled = dueDateMillis != null,
                interactionSource = registerInteraction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentGreen,
                    disabledContainerColor = AccentGreen.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .scale(registerScale)
            ) {
                Text(text = "등록하기", style = AppTextStyles.button, color = Color.White)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "나중에 할게요",
                style = AppTextStyles.bodySmall,
                color = TextGray,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onSkip() }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = dueDateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { onDueDateSelected(it) }
                    showDatePicker = false
                }) {
                    Text(text = "확인", color = AccentGreen, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(text = "취소", color = TextGray)
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                title = null,
                headline = null,
                showModeToggle = false
            )
        }
    }
}

/** 출산예정일 입력 필드처럼 보이지만 실제로는 통째로 클릭 가능한 카드 */
@Composable
private fun DueDateField(value: String?, onClick: () -> Unit) {
    val borderColor by animateColorAsState(
        targetValue = if (value != null) AccentGreen else NeutralBorder,
        animationSpec = tween(180),
        label = "dueDateBorderColor"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() }
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = value ?: "YYYY.MM.DD",
            style = AppTextStyles.bodyLarge,
            color = if (value != null) TextDark else TextGray,
            modifier = Modifier.weight(1f)
        )
        Icon(imageVector = Icons.Filled.DateRange, contentDescription = null, tint = AccentGreen)
    }
}

/** 왼쪽 정렬된 "쌍둥이 추가" 버튼 — 초록 동그라미 안에 흰색 +, 글자는 앱 기본 텍스트색 */
@Composable
private fun AddTwinButton(onClick: () -> Unit) {
}

/** 회색 동그라미 안에 흰색 - 아이콘으로 된 태명 삭제 버튼 */
@Composable
private fun RemoveTwinButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(TextLightGray)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Remove,
            contentDescription = "태명 삭제",
            tint = Color.White,
            modifier = Modifier.size(15.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DueDateInputScreenPreview() {
    DueDateInputScreen(
        dueDateMillis = null,
        babyNames = listOf(""),
        onBack = {},
        onDueDateSelected = {},
        onBabyNameChange = { _, _ -> },
        onAddBabyName = {},
        onRemoveBabyName = {},
        onRegister = {},
        onSkip = {}
    )
}
