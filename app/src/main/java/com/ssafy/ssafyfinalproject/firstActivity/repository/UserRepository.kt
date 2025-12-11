package com.ssafy.ssafyfinalproject.firstActivity.repository

import com.ssafy.ssafyfinalproject.dto.Login
import com.ssafy.ssafyfinalproject.dto.SignUp
import com.ssafy.ssafyfinalproject.firstActivity.service.UserService

class UserRepository(
    private val service: UserService
) {
    // 로그인: Login 객체만 받도록 변경
    suspend fun login(login: Login): Boolean {
        val response = service.login(login)
        return response.isSuccessful
    }

    suspend fun signUp(signUp: SignUp): Int {
        val response = service.signUp(signUp)
        return response.code()
    }
}
