package com.ssafy.ssafyfinalproject.secondActivity.service

import com.ssafy.ssafyfinalproject.dto.AuthorRating
import com.ssafy.ssafyfinalproject.dto.Item
import retrofit2.http.GET
import retrofit2.http.Path

interface HomeService {
    @GET("api/artists/ratings")
    suspend fun getAuthorRatings(): List<AuthorRating>

    @GET("api/notifications/unreceived/{userId}")
    suspend fun getUnreceivedItems(@Path("userId") userId: String): List<Item>
}
