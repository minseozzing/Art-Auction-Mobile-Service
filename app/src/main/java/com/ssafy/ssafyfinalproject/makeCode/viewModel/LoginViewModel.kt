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

    fun login(id: String, pw: String) {
        val service = ApplicationClass.retrofit.create(LoginService::class.java)

        if (id.isBlank() || pw.isBlank()) {
            Log.d(TAG, "login: 아이디/비밀번호를 입력하세요.")
            return
        }
        viewModelScope.launch {
            try {
                val resp = repo.login(LoginRequest(id,pw))
                if (resp != null) {
                    //성공
                } else {
                    //실패
                }
            } catch (e: Exception) {
                //예외
            }
        }
    }
}