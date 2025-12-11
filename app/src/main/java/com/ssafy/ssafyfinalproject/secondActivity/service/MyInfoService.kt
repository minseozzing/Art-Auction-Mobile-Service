package com.ssafy.ssafyfinalproject.secondActivity.service


import com.ssafy.ssafyfinalproject.dto.Cash
import com.ssafy.ssafyfinalproject.dto.MyInfoDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Query

interface MyInfoService {
    @GET("myInfo")
    suspend fun getMyInfo(
        @Query("userId") userId: String
    ): MyInfoDto

    @PUT("deltaCash")
    suspend fun updateCash(@Body cash : Cash) : Long
}
