package com.ssafy.ssafyfinalproject.secondActivity.service

import com.ssafy.ssafyfinalproject.dto.Item
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST


interface AuctionService {
    @GET("auctionList")
    suspend fun getItemList() : List<Item>

    @POST("auctionRegist")
    suspend fun postItem(item: Item) : Int
}