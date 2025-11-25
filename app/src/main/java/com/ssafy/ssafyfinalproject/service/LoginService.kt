package com.ssafy.ssafyfinalproject.service

import com.ssafy.ssafyfinalproject.LoginFragment
import com.ssafy.ssafyfinalproject.dto.User
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface LoginService {
    @POST("/lgoin")
    suspend fun login(@Body idPwd: LoginFragment.LoginBody) : Response<Unit>


}