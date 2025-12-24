package com.ssafy.ssafyfinalproject.firstActivity.repository

import com.ssafy.ssafyfinalproject.dto.Login
import com.ssafy.ssafyfinalproject.dto.SignUp
import com.ssafy.ssafyfinalproject.firstActivity.service.UserService
import com.ssafy.ssafyfinalproject.util.ApiCall
import com.ssafy.ssafyfinalproject.util.ApiProvider
import com.ssafy.ssafyfinalproject.util.ApiResult

class UserRepository {

    private val service: UserService = ApiProvider.service()

    suspend fun login(login: Login): ApiResult<Map<String, String>> =
        ApiCall.safeResponseCall { service.login(login) }

    suspend fun socialLogin(
        type: String,
        request: Map<String, String>
    ): ApiResult<Map<String, String>> =
        ApiCall.safeResponseCall { service.socialLogin(type, request) }

    suspend fun signUp(signUp: SignUp): ApiResult<Unit> =
        ApiCall.safeResponseCall { service.signUp(signUp) }
}
