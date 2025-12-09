package com.ssafy.ssafyfinalproject.firstActivity.dto

import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.dto.ItemReview

data class ArtistReview(
    val author: String,
    val avgStrRating: Float,
    val authorImage : String,
    val itemList: List<Item>,
    val itemReviewList: List<ItemReview>
)
