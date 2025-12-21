package com.ssafy.ssafyfinalproject.firstActivity.repository

import com.ssafy.ssafyfinalproject.dto.Login
import com.ssafy.ssafyfinalproject.dto.SignUp
import com.ssafy.ssafyfinalproject.firstActivity.service.UserService
import retrofit2.Response

class UserRepository(private val service: UserService) {

    // 1. 일반 로그인: 토큰을 포함한 Response 객체 반환
    suspend fun login(login: Login): Response<Map<String, String>> {
        return service.login(login)
    }

    // 2. 소셜 로그인 추가
    suspend fun socialLogin(type: String, request: Map<String, String>): Response<Map<String, String>> {
        return service.socialLogin(type, request)
    }

    // 3. 회원가입: 상태 코드 반환
    suspend fun signUp(signUp: SignUp): Int {
        val response = service.signUp(signUp)
        return response.code()
    }
}