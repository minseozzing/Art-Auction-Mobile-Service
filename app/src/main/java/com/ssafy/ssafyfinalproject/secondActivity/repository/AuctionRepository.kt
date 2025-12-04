package com.ssafy.ssafyfinalproject.secondActivity.repository

import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.secondActivity.service.AuctionService
import okhttp3.MultipartBody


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

    suspend fun uploadImage(filePart : MultipartBody.Part) : String{
        val resp = service.uploadImage(filePart)
        return resp["imagePath"]!!
    }
}