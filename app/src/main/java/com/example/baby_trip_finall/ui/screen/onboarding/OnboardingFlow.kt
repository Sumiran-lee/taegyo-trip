package com.example.baby_trip_finall.ui.screen.onboarding

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavBackStackEntry
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

private object OnboardingRoutes {
    const val WELCOME = "welcome"
    const val ROLE_SELECT = "role_select"
    const val DUE_DATE = "due_date"
}

// 오른쪽 → 왼쪽 슬라이드 + 페이드. 뒤로가기(pop) 시엔 반대 방향으로 재생된다
private val enterFromRight: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    slideInHorizontally(initialOffsetX = { fullWidth -> fullWidth }) + fadeIn()
}
private val exitToLeft: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    slideOutHorizontally(targetOffsetX = { fullWidth -> -fullWidth }) + fadeOut()
}
private val popEnterFromLeft: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    slideInHorizontally(initialOffsetX = { fullWidth -> -fullWidth }) + fadeIn()
}
private val popExitToRight: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    slideOutHorizontally(targetOffsetX = { fullWidth -> fullWidth }) + fadeOut()
}

/** 온보딩 전체 흐름을 감싸는 컨테이너. 두 가지 방식으로 쓰인다 */
@Composable
fun OnboardingFlow(
    onSaveInfo: (babyNames: List<String>, dueDateMillis: Long?, guardianRole: String) -> Unit = { _, _, _ -> },
    skipWelcome: Boolean = false,
    onFinished: () -> Unit
) {
    val navController = rememberNavController()

    var guardianRole by remember { mutableStateOf("선택 안함") }
    var babyNames by remember { mutableStateOf(listOf("")) }
    var dueDateMillis by remember { mutableStateOf<Long?>(null) }

    val startDestination = if (skipWelcome) OnboardingRoutes.ROLE_SELECT else OnboardingRoutes.WELCOME

    fun finish() {
        onFinished()
    }

    NavHost(navController = navController, startDestination = startDestination) {
        if (!skipWelcome) {
            composable(OnboardingRoutes.WELCOME) {
                WelcomeScreen(
                    onStart = { navController.navigate(OnboardingRoutes.ROLE_SELECT) },
                    onSkip = { finish() }
                )
            }
        }

        composable(
            route = OnboardingRoutes.ROLE_SELECT,
            enterTransition = enterFromRight,
            exitTransition = exitToLeft,
            popEnterTransition = popEnterFromLeft,
            popExitTransition = popExitToRight
        ) {
            RoleSelectScreen(
                onBack = { if (!navController.popBackStack()) finish() },
                onSelect = { role ->
                    guardianRole = role
                    navController.navigate(OnboardingRoutes.DUE_DATE)
                }
            )
        }

        composable(
            route = OnboardingRoutes.DUE_DATE,
            enterTransition = enterFromRight,
            exitTransition = exitToLeft,
            popEnterTransition = popEnterFromLeft,
            popExitTransition = popExitToRight
        ) {
            DueDateInputScreen(
                dueDateMillis = dueDateMillis,
                babyNames = babyNames,
                onBack = { navController.popBackStack() },
                onDueDateSelected = { dueDateMillis = it },
                onBabyNameChange = { index, value ->
                    babyNames = babyNames.toMutableList().also { it[index] = value }
                },
                onAddBabyName = { babyNames = babyNames + "" },
                onRemoveBabyName = { index ->
                    if (index != 0 && index < babyNames.size) {
                        babyNames = babyNames.toMutableList().also { it.removeAt(index) }
                    }
                },
                onRegister = {
                    onSaveInfo(babyNames.map { it.trim() }, dueDateMillis, guardianRole)
                    finish()
                },
                onSkip = {
                    onSaveInfo(emptyList(), null, guardianRole)
                    finish()
                }
            )
        }

    }
}
