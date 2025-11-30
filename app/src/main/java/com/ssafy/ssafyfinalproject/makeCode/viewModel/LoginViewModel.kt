package com.ssafy.ssafyfinalproject.makeCode.viewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.makeCode.dto.login.LoginRequest
import com.ssafy.ssafyfinalproject.makeCode.dto.login.LoginResponse
import com.ssafy.ssafyfinalproject.makeCode.repository.LoginRepository
import com.ssafy.ssafyfinalproject.makeCode.service.LoginService
import kotlinx.coroutines.launch

private const val TAG = "LoginViewModel_싸피"
class LoginViewModel(
    private val repo: LoginRepository
) : ViewModel() {

    private val _loginResult = MutableLiveData<Boolean>()
    val loginResult: LiveData<Boolean> get() = _loginResult

    fun login(id: String, pwd: String) {
        viewModelScope.launch {
            val request = LoginRequest(id, pwd)
            val isSuccess = repo.login(request)
            _loginResult.value = isSuccess
        }
    }
}