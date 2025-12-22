package com.ssafy.ssafyfinalproject.firstActivity.viewModel

import android.util.Log
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.dto.Login
import com.ssafy.ssafyfinalproject.dto.SignUp
import com.ssafy.ssafyfinalproject.firstActivity.repository.UserRepository
import com.ssafy.ssafyfinalproject.firstActivity.service.UserService
import com.ssafy.ssafyfinalproject.util.AuthManager
import com.ssafy.ssafyfinalproject.util.HttpStatus
import kotlinx.coroutines.launch

private const val TAG = "UserViewModel_싸피"

class UserViewModel : ViewModel() {

    private val authManager = ApplicationClass.authManager // 전역 객체 참조

    private val repository: UserRepository by lazy {
        val service = ApplicationClass.retrofit.create(UserService::class.java)
        UserRepository(service)
    }

    private val _loginResult = MutableLiveData<Int>()
    val loginResult: LiveData<Int> get() = _loginResult

    // 로그인 성공 시 저장할 userId
    var userId: String? = null
        private set

    private val _signUpResult = MutableLiveData<Int?>()
    val signUpResult: LiveData<Int?> get() = _signUpResult


    // 일반 로그인
    // UserViewModel.kt 내 로그인 로직 예시
    fun login(login: Login) {
        viewModelScope.launch {
            runCatching {
                repository.login(login)
            }.onSuccess { response ->
                if (response.isSuccessful) {
                    // 서버 응답 body에서 "accessToken" 키값 추출
                    val token = response.body()?.get("accessToken")
                    token?.let {
                        // 기기에 토큰 저장 (이 시점부터 Interceptor가 동작함)
                        authManager.saveAccessToken(it)
                        this@UserViewModel.userId = login.userId // 여기서 입력한 ID를 저장!
                        _loginResult.value = HttpStatus.OK
                    }
                } else {
                    _loginResult.value = HttpStatus.UNAUTHORIZED
                }
            }.onFailure {
                _loginResult.value = HttpStatus.NETWORK_ERROR
            }
        }
    }

    fun signUp(user: SignUp) {
        viewModelScope.launch {
            runCatching {
                repository.signUp(user)
            }.onSuccess { statusCode ->
                _signUpResult.value = statusCode
                Log.d(TAG, "signUp code = $statusCode")
            }.onFailure { e ->
                _signUpResult.value = HttpStatus.NETWORK_ERROR
                Log.d(TAG, "signUp error = ${e.message}")
            }
        }
    }

    //google소셜 로그인 함수
    fun socialLogin(type: String, firebaseIdToken: String) {
        viewModelScope.launch {
            runCatching {
                repository.socialLogin(
                        type,
                        mapOf("token" to firebaseIdToken)
                )
            }.onSuccess { response ->
                if (response.isSuccessful) {
                    val jwt = response.body()?.get("accessToken")
                    Log.d(TAG, "socialLogin_JWT_token: ${jwt}")
                    jwt?.let {

                        authManager.saveAccessToken(it)
                        // 🔥 JWT에서 userId(sub) 추출
                        this@UserViewModel.userId =
                            authManager.getUserIdFromToken()
                        Log.d(TAG, "socialLogin: ${userId}")

                        _loginResult.value = HttpStatus.OK
                    }
                } else {
                    _loginResult.value = HttpStatus.UNAUTHORIZED
                }
            }.onFailure {
                _loginResult.value = HttpStatus.NETWORK_ERROR
            }
        }
    }
    // 결과 초기화용 함수
    fun clearSignUpResult() {
        _signUpResult.value = null
    }
}
