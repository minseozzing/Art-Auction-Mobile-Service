package com.ssafy.ssafyfinalproject.service

import com.ssafy.ssafyfinalproject.dto.SignUp
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface SignUpService {
    @POST("/signin")
    suspend fun requestSignIn(@Body signIn : SignUp) : Response<Unit>
}