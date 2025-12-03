package com.ssafy.ssafyfinalproject.secondActivity.service

import com.ssafy.ssafyfinalproject.dto.Item
import retrofit2.http.GET
import retrofit2.http.Path


interface AuctionService {
    @GET("auctionList")
    suspend fun getItemList() : List<Item>

    @GET("auctionList/{itemId}")
    suspend fun getSelectedItem(@Path("itemId") itemId: Int): Item
}