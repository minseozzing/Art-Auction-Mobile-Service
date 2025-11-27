package com.ssafy.ssafyfinalproject.repository

import com.ssafy.ssafyfinalproject.dto.SignUp
import com.ssafy.ssafyfinalproject.dto.User
import com.ssafy.ssafyfinalproject.service.SignUpService
import retrofit2.Response

class SignUpRepository(private val api : SignUpService){
    suspend fun singUp(user : SignUp) : Response<Unit>{
        return api.requestSignIn(user)
    }
}