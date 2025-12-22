package com.ssafy.ssafyfinalproject.secondActivity.repository

import com.ssafy.ssafyfinalproject.dto.BidRequest
import com.ssafy.ssafyfinalproject.dto.CurrentPriceNotification
import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.secondActivity.service.AuctionService
import okhttp3.MultipartBody
import retrofit2.Response


class AuctionRepository(private val service : AuctionService) {

    suspend fun getItemList() : List<Item>{
        return service.getItemList()
    }

    suspend fun postItem(item : Item) :  Int {
        return service.postItem(item).code()
    }
    suspend fun getSelectedItem(itemId: Int) : Item{
        return service.getSelectedItem(itemId)
    }

    suspend fun uploadImage(filePart: MultipartBody.Part): String {
        val resp = service.uploadImage(filePart)
        return resp["fileName"]!!
    }

    // 추가: 서버 호출 결과(Response<Item>) 그대로 반환
    suspend fun placeBid(itemId: Int, userId: String, biddingPrice: Long): Response<Item> {
        val request = BidRequest(userId, biddingPrice)
        return service.placeBid(itemId, request)
    }

    suspend fun updateCurrentPriceNotification(itemId : Int, userId : String, isOn : Boolean) {
        service.updateCurrentPriceNotification(CurrentPriceNotification(itemId, userId, isOn))
    }

    suspend fun getNotificationState(itemId: Int, userId: String): CurrentPriceNotification  {
        return service.getNotificationState(itemId, userId)
    }
}