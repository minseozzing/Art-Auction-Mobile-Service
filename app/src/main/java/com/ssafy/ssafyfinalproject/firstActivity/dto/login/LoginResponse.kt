package com.ssafy.ssafyfinalproject.firstActivity.dto.login

import com.ssafy.ssafyfinalproject.firstActivity.dto.ArtistReview
import com.ssafy.ssafyfinalproject.firstActivity.dto.Item

data class LoginResponse(
    val nickName : String,
    val artistReviewList : List<ArtistReview>,
    val itemNotReceived: List<Item>
)
