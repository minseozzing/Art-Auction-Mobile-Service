package com.ssafy.ssafyfinalproject.firstActivity.service

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

data class Login(
    val userId: String,
    val password: String
)

data class SignUp(
    val userId: String,
    val password: String,
    val nickname: String
)

interface UserService {

    @POST("/login")
    suspend fun login(@Body login: Login): Response<Unit>

    @POST("/signUp")
    suspend fun signUp(@Body signUp: SignUp): Response<Unit>
}
