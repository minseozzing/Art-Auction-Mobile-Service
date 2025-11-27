package com.ssafy.ssafyfinalproject.makeCode.dto.login

import com.ssafy.ssafyfinalproject.makeCode.dto.ArtistReview
import com.ssafy.ssafyfinalproject.makeCode.dto.Item

data class LoginResponse(
    val nickName : String,
    val artistReviewList : List<ArtistReview>,
    val itemNotReceived: List<Item>
)
