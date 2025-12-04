package com.ssafy.ssafyfinalproject.secondActivity.repository

import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.secondActivity.service.AuctionService
import com.ssafy.ssafyfinalproject.secondActivity.service.BidRequest
import retrofit2.Response


class AuctionRepository(private val service : AuctionService) {

    suspend fun getItemList() : List<Item>{
        return service.getItemList()
    }

    suspend fun postItem(item : Item) : Int {
        return service.postItem(item)
    }
    suspend fun getSelectedItem(itemId: Int) : Item{
        return service.getSelectedItem(itemId)
    }
    // 추가: 서버 호출 결과(Response<Item>) 그대로 반환
    suspend fun placeBid(itemId: Int, userId: String, biddingPrice: Long): Response<Item> {
        val request = BidRequest(userId, biddingPrice)
        return service.placeBid(itemId, request)
    }
}