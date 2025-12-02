package com.ssafy.ssafyfinalproject.secondActivity.repository


import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.firstActivity.dto.ArtistReview
import com.ssafy.ssafyfinalproject.secondActivity.service.HomeService

class HomeRepository(private val api: HomeService) {
    suspend fun fetchAuthorRatings(): List<ArtistReview> =
        api.getAuthorRatings()

    suspend fun fetchUnreceivedItems(userId: String): List<Item> =
        api.getUnreceivedItems(userId)
}
