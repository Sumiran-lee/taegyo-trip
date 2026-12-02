package com.example.baby_trip_finall

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.baby_trip_finall.auth.AuthUiState
import com.example.baby_trip_finall.auth.AuthViewModel
import com.example.baby_trip_finall.ui.screen.auth.EmailLoginScreen
import com.example.baby_trip_finall.ui.screen.auth.LoginScreen
import com.example.baby_trip_finall.ui.screen.auth.SignUpScreen
import com.example.baby_trip_finall.ui.screen.auth.SplashScreen
import com.example.baby_trip_finall.ui.screen.home.MainScreen
import com.example.baby_trip_finall.ui.screen.onboarding.OnboardingFlow
import com.example.baby_trip_finall.ui.theme.BabyTripTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            BabyTripTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    BabyTripApp()
                }
            }
        }
    }
}

private object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val EMAIL_LOGIN = "email_login"
    const val SIGN_UP = "sign_up"
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val EDIT_PREGNANCY_INFO = "edit_pregnancy_info"
}

@Composable
fun BabyTripApp() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val authViewModel: AuthViewModel = viewModel()

    val startDestination = if (authViewModel.isLoggedIn) Routes.HOME else Routes.SPLASH

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.SPLASH) {
            SplashScreen(onStart = { navController.navigate(Routes.LOGIN) })
        }
        composable(Routes.LOGIN) {
            val uiState by authViewModel.uiState.collectAsState()

            LaunchedEffect(uiState) {
                if (uiState is AuthUiState.Success) {
                    authViewModel.loadPregnancyInfo(
                        onResult = { info ->
                            if (info == null) {
                                navController.navigate(Routes.ONBOARDING) {
                                    popUpTo(Routes.SPLASH) { inclusive = true }
                                }
                            } else {
                                navigateToHome(navController)
                            }
                            authViewModel.resetState()
                        },
                        onError = {
                            navigateToHome(navController)
                            authViewModel.resetState()
                        }
                    )
                }
            }

            LoginScreen(
                onEmailClick = { navController.navigate(Routes.EMAIL_LOGIN) },
                onSignUpClick = { navController.navigate(Routes.SIGN_UP) }
            )
        }
        composable(Routes.EMAIL_LOGIN) {
            val uiState by authViewModel.uiState.collectAsState()

            LaunchedEffect(uiState) {
                if (uiState is AuthUiState.Success) {
                    navigateToHome(navController)
                    authViewModel.resetState()
                }
            }

            EmailLoginScreen(
                onBack = {
                    authViewModel.resetState()
                    navController.popBackStack()
                },
                isLoading = uiState is AuthUiState.Loading,
                errorMessage = (uiState as? AuthUiState.Error)?.message,
                onLoginClick = { email, password -> authViewModel.signIn(email, password) }
            )
        }
        composable(Routes.SIGN_UP) {
            val uiState by authViewModel.uiState.collectAsState()

            LaunchedEffect(uiState) {
                if (uiState is AuthUiState.Success) {
                    // 가입 직후엔 홈이 아니라 온보딩으로 먼저 보낸다
                    navController.navigate(Routes.ONBOARDING) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                    authViewModel.resetState()
                }
            }

            SignUpScreen(
                onBack = {
                    authViewModel.resetState()
                    navController.popBackStack()
                },
                onLoginClick = {
                    authViewModel.resetState()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                isLoading = uiState is AuthUiState.Loading,
                errorMessage = (uiState as? AuthUiState.Error)?.message,
                onSignUpClick = { email, password -> authViewModel.signUp(email, password) }
            )
        }
        composable(Routes.ONBOARDING) {
            OnboardingFlow(
                onSaveInfo = { babyNames, dueDateMillis, guardianRole ->
                    authViewModel.savePregnancyInfo(babyNames, dueDateMillis, guardianRole) { error ->
                        Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                    }
                },
                // 주수 입력까지 마치면(또는 건너뛰면) 진짜 홈으로 보낸다
                onFinished = { navigateToHome(navController) }
            )
        }
        composable(Routes.HOME) {
            // 태아 정보(주차)를 화면에 들어올 때마다 새로 불러온다
            var pregnancyWeek by remember { mutableStateOf<Int?>(null) }
            var pregnancyDay by remember { mutableStateOf<Int?>(null) }
            var guardianRole by remember { mutableStateOf<String?>(null) }
            var babyName by remember { mutableStateOf<String?>(null) }
            var dueDateMillis by remember { mutableStateOf<Long?>(null) }
            var isPreparing by remember { mutableStateOf(false) }
            var isPregnancyInfoLoaded by remember { mutableStateOf(false) }
            val lifecycleOwner = LocalLifecycleOwner.current

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        authViewModel.loadPregnancyInfo(
                            onResult = { info ->
                                pregnancyWeek = info?.pregnancyWeek
                                pregnancyDay = info?.pregnancyDay
                                guardianRole = info?.guardianRole
                                babyName = info?.babyNames?.firstOrNull()
                                dueDateMillis = info?.dueDateMillis
                                isPreparing = info?.isPreparing ?: false
                                isPregnancyInfoLoaded = true
                            },
                            onError = { isPregnancyInfoLoaded = true }
                        )
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            MainScreen(
                userLabel = authViewModel.currentUserLabel ?: "회원",
                currentWeek = pregnancyWeek,
                pregnancyDay = pregnancyDay,
                babyName = babyName,
                guardianRole = guardianRole,
                dueDateMillis = dueDateMillis,
                isPreparing = isPreparing,
                isPregnancyInfoLoading = !isPregnancyInfoLoaded,
                onViewPregnancyInfo = { navController.navigate(Routes.EDIT_PREGNANCY_INFO) },
                onLogout = {
                    authViewModel.signOut()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.EDIT_PREGNANCY_INFO) {
            OnboardingFlow(
                skipWelcome = true,
                onSaveInfo = { babyNames, dueDateMillis, guardianRole ->
                    authViewModel.savePregnancyInfo(babyNames, dueDateMillis, guardianRole) { error ->
                        Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                    }
                },
                onFinished = {
                    // 온보딩 화면들과 태아 정보 화면을 지나쳐서 홈으로 바로 돌아간다
                    navController.popBackStack(Routes.HOME, inclusive = false)
                }
            )
        }
    }
}

/** 지금까지 쌓인 백스택을 전부 비우고 홈으로 이동한다 */
private fun navigateToHome(navController: NavHostController) {
    navController.navigate(Routes.HOME) {
        popUpTo(navController.graph.id) { inclusive = true }
    }
}

@Preview(showBackground = true)
@Composable
private fun BabyTripAppPreview() {
    BabyTripApp()
}
