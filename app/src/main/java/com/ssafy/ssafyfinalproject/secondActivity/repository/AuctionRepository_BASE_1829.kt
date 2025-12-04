package com.ssafy.ssafyfinalproject.secondActivity.repository

import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.secondActivity.service.AuctionService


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
}