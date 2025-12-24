package com.ssafy.ssafyfinalproject.firstActivity.viewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.dto.Login
import com.ssafy.ssafyfinalproject.dto.SignUp
import com.ssafy.ssafyfinalproject.firstActivity.repository.UserRepository
import com.ssafy.ssafyfinalproject.util.ApiResult
import com.ssafy.ssafyfinalproject.util.HttpStatus
import kotlinx.coroutines.launch

private const val TAG = "UserViewModel_싸피"

class UserViewModel : ViewModel() {

    private val authManager = ApplicationClass.authManager // 전역 객체 참조

    private val repository: UserRepository by lazy {
        UserRepository()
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
            when (val result = repository.login(login)) {
                is ApiResult.Success -> {
                    val token = result.data["accessToken"]
                    if (token.isNullOrBlank()) {
                        _loginResult.value = HttpStatus.UNAUTHORIZED
                        return@launch
                    }
                    authManager.saveAccessToken(token)
                    this@UserViewModel.userId = login.userId
                    _loginResult.value = HttpStatus.OK
                }
                is ApiResult.Error -> {
                    _loginResult.value = result.code ?: HttpStatus.NETWORK_ERROR
                }
            }
        }
    }

    fun signUp(user: SignUp) {
        viewModelScope.launch {
            when (val result = repository.signUp(user)) {
                is ApiResult.Success -> {
                    _signUpResult.value = result.code
                    Log.d(TAG, "signUp code = ${result.code}")
                }
                is ApiResult.Error -> {
                    _signUpResult.value = result.code ?: HttpStatus.NETWORK_ERROR
                    Log.d(TAG, "signUp error = ${result.message}")
                }
            }
        }
    }

    //google소셜 로그인 함수
    fun socialLogin(type: String, firebaseIdToken: String) {
        viewModelScope.launch {
            when (
                val result = repository.socialLogin(
                    type,
                    mapOf("token" to firebaseIdToken)
                )
            ) {
                is ApiResult.Success -> {
                    val jwt = result.data["accessToken"]
                    Log.d(TAG, "socialLogin_JWT_token: ${jwt}")
                    if (jwt.isNullOrBlank()) {
                        _loginResult.value = HttpStatus.UNAUTHORIZED
                        return@launch
                    }
                    authManager.saveAccessToken(jwt)
                    this@UserViewModel.userId = authManager.getUserIdFromToken()
                    Log.d(TAG, "socialLogin: ${userId}")
                    _loginResult.value = HttpStatus.OK
                }
                is ApiResult.Error -> {
                    _loginResult.value = result.code ?: HttpStatus.NETWORK_ERROR
                }
            }
        }
    }
    // 결과 초기화용 함수
    fun clearSignUpResult() {
        _signUpResult.value = null
    }
}
