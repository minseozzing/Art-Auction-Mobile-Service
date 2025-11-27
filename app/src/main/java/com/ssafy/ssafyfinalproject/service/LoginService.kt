package com.ssafy.ssafyfinalproject.service

import com.ssafy.ssafyfinalproject.dto.login.LoginRequest
import com.ssafy.ssafyfinalproject.dto.login.LoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface LoginService {
    @POST("/lgoin")
    suspend fun login(@Body idPwd: LoginRequest): Response<LoginResponse>

}