package com.ssafy.ssafyfinalproject.makeCode.service

import com.ssafy.ssafyfinalproject.makeCode.dto.login.LoginRequest
import com.ssafy.ssafyfinalproject.makeCode.dto.login.LoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface LoginService {
    @POST("/login")
    suspend fun login(@Body idPwd: LoginRequest): Response<LoginResponse>
}