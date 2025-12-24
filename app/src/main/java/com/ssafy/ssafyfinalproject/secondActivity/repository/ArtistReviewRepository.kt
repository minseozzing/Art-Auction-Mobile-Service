package com.ssafy.ssafyfinalproject.secondActivity.repository

import com.ssafy.ssafyfinalproject.firstActivity.dto.ArtistReview
import com.ssafy.ssafyfinalproject.secondActivity.service.ArtistReviewService
import com.ssafy.ssafyfinalproject.util.ApiCall
import com.ssafy.ssafyfinalproject.util.ApiProvider
import com.ssafy.ssafyfinalproject.util.ApiResult

class ArtistReviewRepository {
    private val service: ArtistReviewService = ApiProvider.service()
    suspend fun getArtistList(artist: String): ApiResult<ArtistReview> =
        ApiCall.safeCall { service.getArtistReviewList(artist) }
}
