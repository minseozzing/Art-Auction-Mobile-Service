package com.ssafy.ssafyfinalproject.makeCode.repository

import com.ssafy.ssafyfinalproject.makeCode.dto.SignUp
import com.ssafy.ssafyfinalproject.makeCode.dto.User
import com.ssafy.ssafyfinalproject.makeCode.service.SignUpService
import retrofit2.Response

class SignUpRepository(private val api : SignUpService){
    suspend fun singUp(user : SignUp) : Response<Unit>{
        return api.requestSignIn(user)
    }
}