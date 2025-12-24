package com.ssafy.ssafyfinalproject.dto

data class ItemReview(
    val itemId: Int,
    val userId: String,
    val starRating: Int,
    val review: String,
    val nickname: String? = null
)
