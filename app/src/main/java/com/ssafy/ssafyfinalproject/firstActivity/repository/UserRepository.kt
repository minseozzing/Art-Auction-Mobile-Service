package com.ssafy.ssafyfinalproject.firstActivity.repository

import com.ssafy.ssafyfinalproject.firstActivity.service.Login
import com.ssafy.ssafyfinalproject.firstActivity.service.SignUp
import com.ssafy.ssafyfinalproject.firstActivity.service.UserService

class UserRepository(
    private val service: UserService
) {
    // 로그인: Login 객체만 받도록 변경
    suspend fun login(login: Login): Boolean {
        val response = service.login(login)
        return response.isSuccessful
    }

    // 회원가입: 그대로 SignUp DTO 사용
    suspend fun signUp(signUp: SignUp): Int {
        val response = service.signUp(signUp)
        return response.code()
    }
}
