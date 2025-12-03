package com.ssafy.ssafyfinalproject.secondActivity.service

import com.ssafy.ssafyfinalproject.dto.Item
import retrofit2.Response
import retrofit2.http.GET
<<<<<<< HEAD
import retrofit2.http.POST
=======
import retrofit2.http.Path
>>>>>>> 06e212948e66bb691ae4434bd9d7e92a45028a3a


interface AuctionService {
    @GET("auctionList")
    suspend fun getItemList() : List<Item>

<<<<<<< HEAD
    @POST("auctionRegist")
    suspend fun postItem(item: Item) : Int
=======
    @GET("auctionList/{itemId}")
    suspend fun getSelectedItem(@Path("itemId") itemId: Int): Item
>>>>>>> 06e212948e66bb691ae4434bd9d7e92a45028a3a
}