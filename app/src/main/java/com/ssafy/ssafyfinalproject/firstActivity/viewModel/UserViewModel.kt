package com.ssafy.ssafyfinalproject.firstActivity.viewModel

import android.util.Log
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.firstActivity.repository.UserRepository
import com.ssafy.ssafyfinalproject.firstActivity.service.Login
import com.ssafy.ssafyfinalproject.firstActivity.service.SignUp
import com.ssafy.ssafyfinalproject.firstActivity.service.UserService
import com.ssafy.ssafyfinalproject.util.HttpStatus
import kotlinx.coroutines.launch

private const val TAG = "UserViewModel_싸피"

class UserViewModel : ViewModel() {

    private val repository: UserRepository by lazy {
        val service = ApplicationClass.retrofit.create(UserService::class.java)
        UserRepository(service)
    }

    private val _loginResult = MutableLiveData<Int>()
    val loginResult: LiveData<Int> get() = _loginResult

    private val _signUpResult = MutableLiveData<Int>()
    val signUpResult: LiveData<Int> get() = _signUpResult

    // 로그인 성공 시 저장할 userId
    var userId: String? = null
        private set


    fun login(login: Login) {
        viewModelScope.launch {
            runCatching {
                repository.login(login)
            }.onSuccess { isSuccess ->
                _loginResult.value = if(isSuccess) {
                    userId = login.userId  // 로그인 성공 시 ViewModel에 userId 저장
                    HttpStatus.OK
                } else HttpStatus.BAD_REQUEST
                Log.d(TAG, "login success = $isSuccess")
            }.onFailure { e ->
                _loginResult.value = HttpStatus.BAD_REQUEST
                Log.d(TAG, "login error = ${e.message}")
            }
        }
    }

    fun signUp(user: SignUp) {
        viewModelScope.launch {
            runCatching {
                repository.signUp(user)
            }.onSuccess { code ->
                _signUpResult.value = code
                Log.d(TAG, "signUp code = $code")
            }.onFailure { e ->
                _signUpResult.value = -1
                Log.d(TAG, "signUp error = ${e.message}")
            }
        }
    }
}
