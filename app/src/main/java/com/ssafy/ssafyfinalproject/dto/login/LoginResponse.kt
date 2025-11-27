package com.ssafy.ssafyfinalproject.dto.login

import com.ssafy.ssafyfinalproject.dto.ArtistReview
import com.ssafy.ssafyfinalproject.dto.Item

data class LoginResponse(
    val nickName : String,
    val artistReviewList : List<ArtistReview>,
    val itemNotReceived: List<Item>
)
