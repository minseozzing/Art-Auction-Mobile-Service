package com.ssafy.ssafyfinalproject.dto

import java.util.Date

data class Item(
    val itemId: Int? = null,
    val image: String = "",
    val title: String = "",
    val author: String = "",
    val startPrice: Long = 0L,
    val currentPrice: Long = 0L,
    val registerUserId: String = "",
    val context: String = "",
    val deadline: Date? = null
) {

    constructor(
        image: String,
        title: String,
        author: String,
        startPrice: Long,
        currentPrice: Long,
        registerUserId: String,
        context: String
    ) : this(
        itemId = null,
        image = image,
        title = title,
        author = author,
        startPrice = startPrice,
        currentPrice = currentPrice,
        registerUserId = registerUserId,
        context = context,
        deadline = null
    )
}