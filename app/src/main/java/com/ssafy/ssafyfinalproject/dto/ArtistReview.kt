package com.ssafy.ssafyfinalproject.firstActivity.dto

import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.dto.ItemReview
import com.google.gson.annotations.SerializedName

data class ArtistReview(
    val author: String,
    val avgStrRating: Float,
    val authorImage : String,
    @SerializedName(value = "authorImageVersion", alternate = ["imageVersion"])
    val authorImageVersion: Long? = null,
    val itemList: List<Item>,
    val itemReviewList: List<ItemReview>
)
