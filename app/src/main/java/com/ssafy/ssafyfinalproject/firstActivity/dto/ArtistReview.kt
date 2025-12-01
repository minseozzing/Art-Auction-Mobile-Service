package com.ssafy.ssafyfinalproject.firstActivity.dto

data class ArtistReview(
    val author: String,
    val avgStrRating: Float,
    val itemList: List<Item>,
    val itemReviewList: List<ItemReview>
)
