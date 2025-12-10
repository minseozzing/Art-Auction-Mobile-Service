package com.ssafy.ssafyfinalproject.secondActivity.service


import com.ssafy.ssafyfinalproject.dto.MyInfoDto
import retrofit2.http.GET
import retrofit2.http.Query

interface MyInfoService {
    @GET("myInfo")
    suspend fun getMyInfo(
        @Query("userId") userId: String
    ): MyInfoDto
}
