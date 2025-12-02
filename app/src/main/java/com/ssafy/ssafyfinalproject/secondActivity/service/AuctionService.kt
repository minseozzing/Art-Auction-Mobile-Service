package com.ssafy.ssafyfinalproject.secondActivity.service

import com.ssafy.ssafyfinalproject.dto.Item
import retrofit2.http.GET


interface AuctionService {
    @GET("auctionList")
    suspend fun getItemList() : List<Item>
}