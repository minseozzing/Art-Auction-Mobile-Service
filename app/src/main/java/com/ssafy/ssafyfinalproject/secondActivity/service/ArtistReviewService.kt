package com.ssafy.ssafyfinalproject.secondActivity.service

import com.ssafy.ssafyfinalproject.firstActivity.dto.ArtistReview
import retrofit2.http.GET
import retrofit2.http.Path

interface ArtistReviewService {

    @GET("artistReview/{artist}")
    suspend fun getArtistReviewList(@Path("artist") artist: String):ArtistReview
}
