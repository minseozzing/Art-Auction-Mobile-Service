package com.ssafy.ssafyfinalproject.secondActivity.service



import com.ssafy.ssafyfinalproject.dto.Cash
import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.dto.MyInfoDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import com.ssafy.ssafyfinalproject.dto.ItemReview
import okhttp3.MultipartBody
import retrofit2.Response
import okhttp3.RequestBody
import retrofit2.http.DELETE
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface MyInfoService {
    @GET("myInfo")
    suspend fun getMyInfo(
        @Query("userId") userId: String
    ): MyInfoDto

    @POST("auctionUpdate/{itemId}")
    suspend fun updateAuction(@Path("itemId") itemId: Int, @Body item: Item): Response<Unit>

    @PUT("deltaCash")
    suspend fun updateCash(@Body cash : Cash) : Long

    @Multipart
    @POST("myInfo/profile")
    suspend fun postUserProfile(
        @Part("userId") userId: RequestBody,
        @Part imagePart: MultipartBody.Part
    ): Response<Unit>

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
    ): Response<Unit>

    // DELETE /itemReview/{itemId}
    @DELETE("itemReview/{itemId}")
    suspend fun deleteReview(
        @Path("itemId") itemId: Int,
        @Query("userId") userId: String
    ): Response<Unit>

    @PUT("itemReceive")
    suspend fun confirmReceive(
        @Query("itemId") itemId: Int,
        @Query("userId") userId: String
    ): Response<Unit>
}
