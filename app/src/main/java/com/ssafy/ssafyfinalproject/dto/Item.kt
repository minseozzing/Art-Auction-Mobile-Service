package com.ssafy.ssafyfinalproject.dto

import java.util.Date

data class Item(
    val itemId: Int = 0,
    val image: String = "",
    val title: String = "",
    val author: String = "",
    val startPrice: Long = 0L,
    val currentPrice: Long = 0L,
    val registerUserId: String = "",
    val context: String = "",
    val deadline: Date = Date()
)
