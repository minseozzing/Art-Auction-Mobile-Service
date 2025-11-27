package com.ssafy.ssafyfinalproject.baseCode.data.remote

import com.ssafy.ssafyfinalproject.baseCode.base.ExampleApplicationClass
import com.ssafy.ssafyfinalproject.baseCode.data.model.ExamplePostSignUpRequest
import com.ssafy.ssafyfinalproject.baseCode.data.model.ExampleSignUpResponse
import com.ssafy.ssafyfinalproject.baseCode.data.model.ExampleUserResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

private const val TAG = "HomeService_싸피"
interface HomeService {
    @GET("api/user/users")
    suspend fun getUsers() : ExampleUserResponse

    @POST("api/user/login")
    suspend fun postSignUp(@Body params: ExamplePostSignUpRequest): ExampleSignUpResponse
}



object HomeApi {
    val homeRetrofitService : HomeService by lazy {
        ExampleApplicationClass.retrofit.create(HomeService::class.java)
    }
}
