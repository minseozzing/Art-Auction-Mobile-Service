package com.ssafy.ssafyfinalproject.secondActivity.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.ssafy.ssafyfinalproject.dto.ItemReview
import com.ssafy.ssafyfinalproject.firstActivity.dto.ArtistReview
import com.ssafy.ssafyfinalproject.secondActivity.service.ArtistReviewService

class ArtistReviewRepository(private val service: ArtistReviewService) {
    suspend fun getArtistList(artist: String): ArtistReview {
        return service.getArtistReviewList(artist)
    }
}
