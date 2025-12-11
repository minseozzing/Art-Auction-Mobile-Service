package com.ssafy.ssafyfinalproject.firstActivity.service

import com.ssafy.ssafyfinalproject.dto.Login
import com.ssafy.ssafyfinalproject.dto.SignUp
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface UserService {

    @POST("/login")
    suspend fun login(@Body login: Login): Response<Unit>

    @POST("/signUp")
    suspend fun signUp(@Body signUp: SignUp): Response<Unit>
}
