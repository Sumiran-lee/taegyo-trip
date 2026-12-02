package com.example.baby_trip_finall.ui.screen.auth

import android.util.Patterns
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.baby_trip_finall.ui.theme.AccentGreen
import com.example.baby_trip_finall.ui.theme.AppBackground
import com.example.baby_trip_finall.ui.theme.AppTextStyles
import com.example.baby_trip_finall.ui.theme.ErrorRed
import com.example.baby_trip_finall.ui.theme.NeutralBorder
import com.example.baby_trip_finall.ui.theme.TextDark
import com.example.baby_trip_finall.ui.theme.TextGray
import com.example.baby_trip_finall.ui.theme.TextLightGray

private enum class FieldValidity { EMPTY, VALID, INVALID }

@Composable
fun SignUpScreen(
    onBack: () -> Unit,
    onLoginClick: () -> Unit = {},
    isLoading: Boolean = false,
    errorMessage: String? = null,
    onSignUpClick: (email: String, password: String) -> Unit = { _, _ -> }
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }

    val emailValidity = when {
        email.isBlank() -> FieldValidity.EMPTY
        Patterns.EMAIL_ADDRESS.matcher(email).matches() -> FieldValidity.VALID
        else -> FieldValidity.INVALID
    }
    val passwordValidity = when {
        password.isBlank() -> FieldValidity.EMPTY
        password.length >= 6 -> FieldValidity.VALID
        else -> FieldValidity.INVALID
    }
    val confirmValidity = when {
        confirmPassword.isBlank() -> FieldValidity.EMPTY
        passwordValidity == FieldValidity.VALID && confirmPassword == password -> FieldValidity.VALID
        else -> FieldValidity.INVALID
    }
    val isFormValid = emailValidity == FieldValidity.VALID &&
        passwordValidity == FieldValidity.VALID &&
        confirmValidity == FieldValidity.VALID

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val signUpInteraction = remember { MutableInteractionSource() }
    val signUpPressed by signUpInteraction.collectIsPressedAsState()
    val signUpScale by animateFloatAsState(targetValue = if (signUpPressed) 0.97f else 1f, label = "signUpScale")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .safeDrawingPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {
        // 뒤로가기 버튼은 본문 패딩 밖에 두고 왼쪽 끝에 바짝 붙인다
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.offset(x = (16).dp)
            ) {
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
                text = "회원가입",
                style = AppTextStyles.screenTitle,
                color = TextDark
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "태교트립에서 사용할 정보를 입력해주세요",
                style = AppTextStyles.bodySmall,
                color = TextGray
            )

            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("이메일") },
                singleLine = true,
                isError = emailValidity == FieldValidity.INVALID,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape = RoundedCornerShape(12.dp),
                colors = validatedFieldColors(emailValidity),
                modifier = Modifier.fillMaxWidth()
            )
            if (emailValidity == FieldValidity.INVALID) {
                HelperText("이메일 형식이 올바르지 않아요")
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("비밀번호") },
                singleLine = true,
                isError = passwordValidity == FieldValidity.INVALID,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                            contentDescription = if (passwordVisible) "비밀번호 숨기기" else "비밀번호 보기",
                            tint = TextLightGray
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = validatedFieldColors(passwordValidity),
                modifier = Modifier.fillMaxWidth()
            )
            if (passwordValidity == FieldValidity.INVALID) {
                HelperText("비밀번호는 6자 이상이어야 해요")
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = { Text("비밀번호 확인") },
                singleLine = true,
                isError = confirmValidity == FieldValidity.INVALID,
                visualTransformation = if (confirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    IconButton(onClick = { confirmVisible = !confirmVisible }) {
                        Icon(
                            imageVector = if (confirmVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                            contentDescription = if (confirmVisible) "비밀번호 숨기기" else "비밀번호 보기",
                            tint = TextLightGray
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = validatedFieldColors(confirmValidity),
                modifier = Modifier.fillMaxWidth()
            )
            if (confirmValidity == FieldValidity.INVALID) {
                HelperText("비밀번호가 일치하지 않아요")
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = errorMessage,
                    style = AppTextStyles.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = { onSignUpClick(email, password) },
                enabled = !isLoading && isFormValid,
                interactionSource = signUpInteraction,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentGreen,
                    disabledContainerColor = AccentGreen.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .scale(signUpScale)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = "가입하기",
                        style = AppTextStyles.button,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "이미 계정이 있으신가요?",
                    style = AppTextStyles.bodySmall,
                    color = TextGray
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "로그인",
                    style = AppTextStyles.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = AccentGreen,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onLoginClick() }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
        }
    }
}

@Composable
private fun HelperText(text: String) {
    Text(
        text = text,
        style = AppTextStyles.caption,
        color = ErrorRed,
        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
    )
}

/** 배경은 항상 투명 — 상태를 오직 테두리 색으로만 표현한다 */
@Composable
private fun validatedFieldColors(validity: FieldValidity): TextFieldColors {
    val targetColor = when (validity) {
        FieldValidity.EMPTY -> NeutralBorder
        FieldValidity.VALID -> AccentGreen
        FieldValidity.INVALID -> ErrorRed
    }
    val borderColor by animateColorAsState(targetValue = targetColor, animationSpec = tween(180), label = "fieldBorderColor")
    return TextFieldDefaults.colors(
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        errorContainerColor = Color.Transparent,
        focusedIndicatorColor = borderColor,
        unfocusedIndicatorColor = borderColor,
        errorIndicatorColor = ErrorRed,
        cursorColor = AccentGreen,
        errorCursorColor = ErrorRed
    )
}

@Preview(showBackground = true)
@Composable
private fun SignUpScreenPreview() {
    SignUpScreen(onBack = {})
}
