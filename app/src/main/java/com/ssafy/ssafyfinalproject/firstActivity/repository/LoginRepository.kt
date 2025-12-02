package com.ssafy.ssafyfinalproject.firstActivity.repository

import com.ssafy.ssafyfinalproject.firstActivity.service.LoginRequest
import com.ssafy.ssafyfinalproject.firstActivity.service.LoginService

private const val TAG = "LoginRepository_싸피"
class LoginRepository(private val service: LoginService) {
    suspend fun login(id: String, pwd: String): Boolean {
        val request = LoginRequest(id, pwd)
        val response = service.login(request)
        return response.isSuccessful  // 200이면 true, 401/404면 false
    }
}