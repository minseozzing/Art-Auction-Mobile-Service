package com.ssafy.ssafyfinalproject.secondActivity.service

import com.ssafy.ssafyfinalproject.dto.BidRequest
import com.ssafy.ssafyfinalproject.dto.CurrentPriceNotification
import com.ssafy.ssafyfinalproject.dto.Item
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface AuctionService {
    @GET("auctionList")
    suspend fun getItemList(): List<Item>

    @POST("auctionRegist")
    suspend fun postItem(@Body item: Item): Response<Unit>

    @GET("auctionList/{itemId}")
    suspend fun getSelectedItem(@Path("itemId") itemId: Int): Item


    // 이미지를
    /*
    {
        "imagePath": "/images/uuid.jpg"
    }

    {
        "error": "empty file"
    }

    이런 식으로 JSON 타입으로 받는다.
    */
    @Multipart
    @POST("auctionImage")
    suspend fun uploadImage(@Part file: MultipartBody.Part): Map<String, String>

    @POST("auctionBidding/{itemId}")
    suspend fun placeBid(@Path("itemId") itemId: Int, @Body bidRequest: BidRequest): Response<Item>

    @PUT("/notification/currentPrice")
    suspend fun updateCurrentPriceNotification(
        @Body currentPriceNotification: CurrentPriceNotification
    ): Response<Unit>

    @GET("notification/currentPrice")
    suspend fun getNotificationState(
        @Query("itemId") itemId: Int,
        @Query("userId") userId: String
    ): CurrentPriceNotification
}
