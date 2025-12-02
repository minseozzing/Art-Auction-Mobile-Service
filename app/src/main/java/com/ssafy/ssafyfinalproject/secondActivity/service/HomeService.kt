package com.ssafy.ssafyfinalproject.secondActivity.service

import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.firstActivity.dto.ArtistReview
import retrofit2.http.GET
import retrofit2.http.Path

interface HomeService {
    @GET("artists/ratings")
    suspend fun getAuthorRatings(): List<ArtistReview>

    @GET("notifications/unreceived/{userId}")
    suspend fun getUnreceivedItems(@Path("userId") userId: String): List<Item>
}
