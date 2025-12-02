package com.ssafy.ssafyfinalproject.dto

import java.util.Date

data class Item(
    val itemId: Int,
    val image: String,
    val title: String,
    val author: String,
    val startPrice: Long,
    val currentPrice: Long,
    val registerUserId: String,
    val context: String,
    val deadline: Date
)
