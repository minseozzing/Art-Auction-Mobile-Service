package com.ssafy.ssafyfinalproject.firstActivity.dto

data class ItemReview(
    val itemId: Int,
    val userId: String,
    val author: String,
    val starRating: Int,
    val review: String
)
