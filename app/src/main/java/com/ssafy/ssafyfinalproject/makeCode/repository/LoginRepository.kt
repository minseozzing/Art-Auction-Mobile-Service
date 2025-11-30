package com.ssafy.ssafyfinalproject.makeCode.repository

import android.util.Log
import com.ssafy.ssafyfinalproject.makeCode.dto.login.LoginRequest
import com.ssafy.ssafyfinalproject.makeCode.dto.login.LoginResponse
import com.ssafy.ssafyfinalproject.makeCode.service.LoginService

private const val TAG = "LoginRepository_싸피"
class LoginRepository(private val service: LoginService) {
    suspend fun login(request: LoginRequest): Boolean {
        val response = service.login(request)
        return response.isSuccessful  // 200이면 true, 401/404면 false
    }
}