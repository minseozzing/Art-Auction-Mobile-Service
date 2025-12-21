package com.ssafy.ssafyfinalproject.firstActivity.service

import com.ssafy.ssafyfinalproject.dto.Login
import com.ssafy.ssafyfinalproject.dto.SignUp
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

interface UserService {

    // 일반 로그인: 응답으로 accessToken이 포함된 Map을 받음
    @POST("/login")
    suspend fun login(@Body login: Login): Response<Map<String, String>>

    // 회원가입: 가입 성공 시에는 토큰을 주지 않기로 했으므로 Unit 유지
    @POST("/signUp")
    suspend fun signUp(@Body signUp: SignUp): Response<Unit>

    // 소셜 로그인 추가 (구글/카카오)
    // request body: { "token": "구글또는카카오토큰" }
    @POST("/auth/login/{type}")
    suspend fun socialLogin(
        @Path("type") type: String,
        @Body request: Map<String, String>
    ): Response<Map<String, String>>
}
