package com.ssafy.ssafyfinalproject.secondActivity.repository

import com.ssafy.ssafyfinalproject.dto.AuthorRating
import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.secondActivity.service.HomeService

class HomeRepository(private val api: HomeService) {
    suspend fun fetchAuthorRatings(): List<AuthorRating> =
        api.getAuthorRatings()

    suspend fun fetchUnreceivedItems(userId: String): List<Item> =
        api.getUnreceivedItems(userId)
}
