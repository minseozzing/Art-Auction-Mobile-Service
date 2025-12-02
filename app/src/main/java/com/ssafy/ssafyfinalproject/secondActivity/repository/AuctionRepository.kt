package com.ssafy.ssafyfinalproject.secondActivity.repository

import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.secondActivity.service.AuctionService

class AuctionRepository(private val service : AuctionService) {

    suspend fun getItemList() : List<Item>{
        return service.getItemList()
    }
}