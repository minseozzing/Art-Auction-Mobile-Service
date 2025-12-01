package com.ssafy.ssafyfinalproject.firstActivity.service

import com.ssafy.ssafyfinalproject.firstActivity.dto.login.LoginRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface LoginService {
    @POST("/login")
    suspend fun login(@Body idPwd: LoginRequest): Response<Unit>
}