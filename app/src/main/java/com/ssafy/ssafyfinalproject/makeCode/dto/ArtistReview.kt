package com.ssafy.ssafyfinalproject.makeCode.dto

data class ArtistReview(
    val author: String,
    val avgStrRating: Float,
    val itemList: List<Item>,
    val itemReviewList: List<ItemReview>
)
