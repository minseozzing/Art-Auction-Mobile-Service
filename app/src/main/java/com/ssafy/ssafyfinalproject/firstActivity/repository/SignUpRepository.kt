package com.ssafy.ssafyfinalproject.firstActivity.repository

import com.ssafy.ssafyfinalproject.firstActivity.dto.SignUp
import com.ssafy.ssafyfinalproject.firstActivity.service.SignUpService
import retrofit2.Response

class SignUpRepository(private val api : SignUpService){
    suspend fun singUp(user : SignUp) : Response<Unit>{
        return api.requestSignIn(user)
    }
}