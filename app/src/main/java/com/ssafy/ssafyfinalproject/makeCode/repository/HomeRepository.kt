package com.ssafy.ssafyfinalproject.makeCode.repository

import com.ssafy.ssafyfinalproject.makeCode.dto.home.AuthorRating
import com.ssafy.ssafyfinalproject.makeCode.dto.home.ItemDto
import com.ssafy.ssafyfinalproject.makeCode.service.HomeService

class HomeRepository(private val api: HomeService) {
    suspend fun fetchAuthorRatings(): List<AuthorRating> =
        api.getAuthorRatings()

    suspend fun fetchUnreceivedItems(userId: String): List<ItemDto> =
        api.getUnreceivedItems(userId)
}
