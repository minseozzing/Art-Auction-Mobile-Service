package com.ssafy.ssafyfinalproject.dto.login

import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.firstActivity.dto.ArtistReview

data class LoginResponse(
    val nickName : String,
    val artistReviewList : List<ArtistReview>,
    val itemNotReceived: List<Item>
)
