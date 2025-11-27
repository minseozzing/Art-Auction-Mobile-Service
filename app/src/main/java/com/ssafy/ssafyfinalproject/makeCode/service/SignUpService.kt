package com.ssafy.ssafyfinalproject.makeCode.service

import com.ssafy.ssafyfinalproject.makeCode.dto.SignUp
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface SignUpService {
    @POST("/signUp")
    suspend fun requestSignIn(@Body signIn : SignUp) : Response<Unit>
}