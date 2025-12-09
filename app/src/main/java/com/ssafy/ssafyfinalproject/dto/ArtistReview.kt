package com.ssafy.ssafyfinalproject.firstActivity.dto

import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.dto.ItemReview

data class ArtistReview(
    val author: String,//이름
    val avgStrRating: Float,//별점
    val itemList: List<Item>,//작품내역
    val itemReviewList: List<ItemReview>//리뷰
)
