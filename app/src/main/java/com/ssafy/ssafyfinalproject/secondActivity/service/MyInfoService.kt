package com.ssafy.ssafyfinalproject.secondActivity.service


import com.ssafy.ssafyfinalproject.dto.ItemReview
import com.ssafy.ssafyfinalproject.dto.MyInfoDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface MyInfoService {
    @GET("myInfo")
    suspend fun getMyInfo(
        @Query("userId") userId: String
    ): MyInfoDto

    @GET("itemReview/{itemId}")
    suspend fun getReviewsByItem(
        @Path("itemId") itemId: Int,
        @Query("userId") userId: String
    ): Response<List<ItemReview>>

    // POST /itemReview/{itemId}
    @POST("itemReview/{itemId}")
    suspend fun createReview(
        @Path("itemId") itemId: Int,
        @Body req: ItemReview
    ): Response<ItemReview>

    // PUT /itemReview/{itemId}
    @PUT("itemReview/{itemId}")
    suspend fun updateReview(
        @Path("itemId") itemId: Int,
        @Body req: ItemReview
    ): Response<Void>

    // DELETE /itemReview/{itemId}
    @DELETE("itemReview/{itemId}")
    suspend fun deleteReview(
        @Path("itemId") itemId: Int,
        @Query("userId") userId: String
    ): Response<Void>
}
