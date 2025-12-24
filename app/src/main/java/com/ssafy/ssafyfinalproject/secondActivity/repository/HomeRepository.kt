package com.ssafy.ssafyfinalproject.secondActivity.repository


import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.firstActivity.dto.ArtistReview
import com.ssafy.ssafyfinalproject.secondActivity.service.HomeService
import com.ssafy.ssafyfinalproject.util.ApiCall
import com.ssafy.ssafyfinalproject.util.ApiProvider
import com.ssafy.ssafyfinalproject.util.ApiResult

class HomeRepository {
    private val api: HomeService = ApiProvider.service()
    suspend fun fetchAuthorRatings(): ApiResult<List<ArtistReview>> =
        ApiCall.safeCall { api.getAuthorRatings() }

    suspend fun fetchUnreceivedItems(userId: String): ApiResult<List<Item>> =
        ApiCall.safeCall { api.getUnreceivedItems(userId) }
}
