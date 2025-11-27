package com.ssafy.ssafyfinalproject.makeCode.viewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.makeCode.dto.SignUp
import com.ssafy.ssafyfinalproject.makeCode.dto.User
import com.ssafy.ssafyfinalproject.makeCode.repository.SignUpRepository
import com.ssafy.ssafyfinalproject.makeCode.service.SignUpService
import kotlinx.coroutines.launch
import okhttp3.Response
import kotlin.math.log

private const val TAG = "SiginUpViewModel_싸피"
class SiginUpViewModel : ViewModel() {

    private val repository: SignUpRepository by lazy {
        val service = ApplicationClass.retrofit.create(SignUpService::class.java)
        SignUpRepository(service)
    }

    private val _signUpResult = MutableLiveData<Int>()
    val signUpResult : LiveData<Int>
        get() = _signUpResult

    fun signUp(user : SignUp)
    {
        Log.d(TAG, "signUp: 확인1")
        viewModelScope.launch {
            runCatching {
                repository.singUp(user)
            }.onSuccess {
                _signUpResult.value = it.code()
                Log.d(TAG, "signUp: 확인")
            }.onFailure {
                _signUpResult.value = -1
                Log.d(TAG, "signUp: error ${it.message}")
                // 서버가 값을 response로 오류를 줄 경우 어떻게 할 것인가 상의 해야함
            }
        }
    }
}