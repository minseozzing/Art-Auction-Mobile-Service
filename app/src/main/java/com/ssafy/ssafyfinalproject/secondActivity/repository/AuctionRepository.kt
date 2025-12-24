package com.ssafy.ssafyfinalproject.secondActivity.repository

import com.ssafy.ssafyfinalproject.dto.BidRequest
import com.ssafy.ssafyfinalproject.dto.CurrentPriceNotification
import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.secondActivity.service.AuctionService
import com.ssafy.ssafyfinalproject.util.ApiCall
import com.ssafy.ssafyfinalproject.util.ApiProvider
import com.ssafy.ssafyfinalproject.util.ApiResult
import okhttp3.MultipartBody


class AuctionRepository {

    private val service: AuctionService = ApiProvider.service()

    suspend fun getItemList(): ApiResult<List<Item>> =
        ApiCall.safeCall { service.getItemList() }

    suspend fun postItem(item: Item): ApiResult<Unit> =
        ApiCall.safeResponseCall { service.postItem(item) }

    suspend fun getSelectedItem(itemId: Int): ApiResult<Item> =
        ApiCall.safeCall { service.getSelectedItem(itemId) }

    suspend fun uploadImage(filePart: MultipartBody.Part): ApiResult<String> =
        ApiCall.safeCall {
            val resp = service.uploadImage(filePart)
            resp["fileName"] ?: throw IllegalStateException("fileName missing")
        }

    suspend fun placeBid(itemId: Int, userId: String, biddingPrice: Long): ApiResult<Item> {
        val request = BidRequest(userId, biddingPrice)
        return ApiCall.safeResponseCall { service.placeBid(itemId, request) }
    }

    suspend fun updateCurrentPriceNotification(
        itemId: Int,
        userId: String,
        isOn: Boolean
    ): ApiResult<Unit> =
        ApiCall.safeResponseCall {
            service.updateCurrentPriceNotification(CurrentPriceNotification(itemId, userId, isOn))
        }

    suspend fun getNotificationState(
        itemId: Int,
        userId: String
    ): ApiResult<CurrentPriceNotification> =
        ApiCall.safeCall { service.getNotificationState(itemId, userId) }
}
