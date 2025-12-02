package com.ssafy.ssafyfinalproject.firstActivity.service

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

data class LoginRequest(
    val userId: String,
    val password: String
)

interface LoginService {
    @POST("/login")
    suspend fun login(@Body request: LoginRequest): Response<Unit>
}