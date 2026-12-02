package com.example.baby_trip_finall.ui.screen.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.baby_trip_finall.R
import com.example.baby_trip_finall.ui.theme.AccentGreen
import com.example.baby_trip_finall.ui.theme.AppBackground
import com.example.baby_trip_finall.ui.theme.AppTextStyles
import com.example.baby_trip_finall.ui.theme.TextGray

/** 로그인 선택 화면 — 이메일로 로그인하거나, 계정이 없으면 하단 텍스트로 회원가입 화면으로 넘어간다 */
@Composable
fun LoginScreen(
    onEmailClick: () -> Unit,
    onSignUpClick: () -> Unit = {}
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val emailInteraction = remember { MutableInteractionSource() }
    val emailPressed by emailInteraction.collectIsPressedAsState()
    val emailScale by animateFloatAsState(targetValue = if (emailPressed) 0.97f else 1f, label = "emailScale")

    val signUpInteraction = remember { MutableInteractionSource() }
    val signUpPressed by signUpInteraction.collectIsPressedAsState()
    val signUpScale by animateFloatAsState(targetValue = if (signUpPressed) 0.96f else 1f, label = "signUpScale")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .safeDrawingPadding()
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(300)) + slideInVertically(tween(300)) { it / 8 }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.weight(1f))

                Image(
                    painter = painterResource(id = R.drawable.img_splash),
                    contentDescription = "태교트립 로고",
                    modifier = Modifier.height(100.dp)
                )

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = onEmailClick,
                    interactionSource = emailInteraction,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentGreen),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .scale(emailScale)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Email,
                        contentDescription = null,
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "이메일로 로그인",
                        style = AppTextStyles.button,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "아직 회원이 아니신가요?",
                        style = AppTextStyles.bodySmall,
                        color = TextGray
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "회원가입",
                        style = AppTextStyles.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = AccentGreen,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier
                            .scale(signUpScale)
                            .clickable(
                                interactionSource = signUpInteraction,
                                indication = null
                            ) { onSignUpClick() }
                    )
                }

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LoginScreenPreview() {
    LoginScreen(onEmailClick = {})
}
