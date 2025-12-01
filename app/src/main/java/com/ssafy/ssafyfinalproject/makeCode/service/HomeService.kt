package com.ssafy.ssafyfinalproject.makeCode.service

import com.ssafy.ssafyfinalproject.makeCode.dto.home.AuthorRating
import com.ssafy.ssafyfinalproject.makeCode.dto.home.ItemDto
import retrofit2.http.GET
import retrofit2.http.Path

interface HomeService {
    @GET("api/artists/ratings")
    suspend fun getAuthorRatings(): List<AuthorRating>

    @GET("api/notifications/unreceived/{userId}")
    suspend fun getUnreceivedItems(@Path("userId") userId: String): List<ItemDto>
}