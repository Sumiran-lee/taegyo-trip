package com.example.baby_trip_finall.auth

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface AuthUiState {
    data object Idle : AuthUiState
    data object Loading : AuthUiState
    data class Success(val uid: String) : AuthUiState
    data class Error(val message: String) : AuthUiState
}

/** users/{uid} 문서에서 읽어온 태아 정보 */
data class PregnancyInfo(
    val babyNames: List<String>,
    val dueDateMillis: Long?,
    val guardianRole: String,
    val isPreparing: Boolean,
    val pregnancyWeek: Int?,
    /** 그 주차 안에서 며칠째인지(0~6) — "N주 N일차" 표시용 */
    val pregnancyDay: Int?
)

/** 이메일/비밀번호 로그인·회원가입을 FirebaseAuth로 처리한다 */
class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val sessionPrefs = application.getSharedPreferences("session", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val currentUid: String?
        get() = auth.currentUser?.uid

    /** 화면에 보여줄 사용자 표시명(이메일) */
    val currentUserLabel: String?
        get() = auth.currentUser?.email

    /** FirebaseAuth 세션이 기기에 저장되기 때문에, 앱을 껐다 켜도 로그아웃 전까진 true */
    val isLoggedIn: Boolean
        get() = currentUid != null

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }

    fun signIn(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("이메일과 비밀번호를 입력해주세요")
            return
        }
        _uiState.value = AuthUiState.Loading
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                _uiState.value = AuthUiState.Success(result.user?.uid.orEmpty())
            }
            .addOnFailureListener { e ->
                _uiState.value = AuthUiState.Error(mapAuthError(e))
            }
    }

    fun signUp(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.value = AuthUiState.Error("이메일과 비밀번호를 입력해주세요")
            return
        }
        if (password.length < 6) {
            _uiState.value = AuthUiState.Error("비밀번호는 6자 이상이어야 해요")
            return
        }
        _uiState.value = AuthUiState.Loading
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid.orEmpty()
                val profile = hashMapOf("email" to email)
                firestore.collection("users").document(uid)
                    .set(profile)
                    .addOnSuccessListener {
                        _uiState.value = AuthUiState.Success(uid)
                    }
                    .addOnFailureListener { e ->
                        _uiState.value = AuthUiState.Error(mapAuthError(e))
                    }
            }
            .addOnFailureListener { e ->
                _uiState.value = AuthUiState.Error(mapAuthError(e))
            }
    }

    fun signOut() {
        auth.signOut()
        sessionPrefs.edit().clear().apply()
    }

    /** 주수 입력 화면에서 넘어온 정보를 users/{uid} 문서에 병합 저장한다 */
    fun savePregnancyInfo(
        babyNames: List<String>,
        dueDateMillis: Long?,
        guardianRole: String,
        onError: (String) -> Unit = {}
    ) {
        val uid = currentUid
        if (uid == null) {
            onError("로그인 정보가 없어요")
            return
        }
        val data = hashMapOf<String, Any?>(
            "babyNames" to babyNames,
            "dueDate" to dueDateMillis,
            "pregnancyWeek" to dueDateMillis?.let { calculatePregnancyWeek(it) },
            "guardianRole" to guardianRole,
            "isPreparing" to (dueDateMillis == null)
        )
        firestore.collection("users").document(uid)
            .set(data, SetOptions.merge())
            .addOnFailureListener { e -> onError(mapAuthError(e)) }
    }

    /** users/{uid} 문서에 저장된 태아 정보를 읽어온다 */
    fun loadPregnancyInfo(onResult: (PregnancyInfo?) -> Unit, onError: (String) -> Unit = {}) {
        val uid = currentUid
        if (uid == null) {
            onResult(null)
            return
        }
        firestore.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                if (!doc.exists() || doc.get("guardianRole") == null) {
                    onResult(null)
                    return@addOnSuccessListener
                }
                @Suppress("UNCHECKED_CAST")
                val babyNames = (doc.get("babyNames") as? List<String>) ?: emptyList()
                val dueDateMillis = doc.getLong("dueDate")
                val progress = dueDateMillis?.let { calculatePregnancyProgress(it) }
                onResult(
                    PregnancyInfo(
                        babyNames = babyNames,
                        dueDateMillis = dueDateMillis,
                        guardianRole = doc.getString("guardianRole") ?: "선택 안함",
                        isPreparing = doc.getBoolean("isPreparing") ?: false,
                        pregnancyWeek = progress?.week ?: doc.getLong("pregnancyWeek")?.toInt(),
                        pregnancyDay = progress?.dayInWeek
                    )
                )
            }
            .addOnFailureListener { e -> onError(mapAuthError(e)) }
    }

    /** FirebaseAuth가 던지는 영문 에러를 사용자에게 보여줄 한글 메시지로 바꾼다 */
    private fun mapAuthError(e: Exception): String {
        if (e is FirebaseNetworkException) return "네트워크 연결을 확인해주세요"
        val code = (e as? FirebaseAuthException)?.errorCode
        return when (code) {
            "ERROR_INVALID_EMAIL" -> "이메일 형식이 올바르지 않아요"
            "ERROR_WRONG_PASSWORD" -> "비밀번호가 올바르지 않아요"
            "ERROR_USER_NOT_FOUND" -> "가입되지 않은 이메일이에요"
            "ERROR_INVALID_CREDENTIAL" -> "이메일 또는 비밀번호가 올바르지 않아요"
            "ERROR_USER_DISABLED" -> "사용이 정지된 계정이에요"
            "ERROR_TOO_MANY_REQUESTS" -> "시도가 너무 많아요. 잠시 후 다시 시도해주세요"
            "ERROR_EMAIL_ALREADY_IN_USE" -> "이미 가입된 이메일이에요"
            "ERROR_WEAK_PASSWORD" -> "비밀번호가 너무 약해요"
            "ERROR_NETWORK_REQUEST_FAILED" -> "네트워크 연결을 확인해주세요"
            "ERROR_OPERATION_NOT_ALLOWED" -> "현재 이메일 로그인이 비활성화되어 있어요"
            else -> "요청을 처리하지 못했어요. 잠시 후 다시 시도해주세요"
        }
    }

    /** 출산예정일(40주 기준) 기준으로 현재 몇 주차인지 대략적으로 계산한다 */
    private fun calculatePregnancyWeek(dueDateMillis: Long): Int = calculatePregnancyProgress(dueDateMillis).week

    /** 출산예정일 기준 현재 주차 + 그 주차 안에서 며칠째인지(0~6)를 함께 계산한다 */
    private fun calculatePregnancyProgress(dueDateMillis: Long): PregnancyProgress {
        val msPerDay = 24 * 60 * 60 * 1000L
        val daysUntilDue = (dueDateMillis - System.currentTimeMillis()) / msPerDay
        val daysPregnant = (280 - daysUntilDue).coerceIn(0, 293)
        return PregnancyProgress(
            week = (daysPregnant / 7).toInt().coerceIn(0, 42),
            dayInWeek = (daysPregnant % 7).toInt()
        )
    }

    private data class PregnancyProgress(val week: Int, val dayInWeek: Int)
}
