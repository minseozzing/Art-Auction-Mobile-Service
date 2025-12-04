package com.ssafy.ssafyfinalproject.secondActivity.service

import com.ssafy.ssafyfinalproject.dto.Item
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path


interface AuctionService {
    @GET("auctionList")
    suspend fun getItemList() : List<Item>

    @POST("auctionRegist")
    suspend fun postItem(@Body item: Item) : Int
    @GET("auctionList/{itemId}")
    suspend fun getSelectedItem(@Path("itemId") itemId: Int): Item

    @POST("auctionBidding/{itemId}/{userId}/{biddingPrice}")
    suspend fun placeBid(
        @Path("itemId") itemId: Int,
        @Path("userId") userId: String,
        @Path("biddingPrice") biddingPrice: Long
    ): Response<Item>
}