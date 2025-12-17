// app/src/main/java/com/ssafy/ssafyfinalproject/dto/Item.kt
package com.ssafy.ssafyfinalproject.dto

import java.util.Date

data class Item(
    val itemId: Int? = null,
    val image: String = "",
    val title: String = "",
    val author: String = "",
    val startPrice: Long = 0L,
    val currentPrice: Long? = null,
    val registerUserId: String = "",
    val context: String = "",
    val deadline: Date? = null,
    val buyUserId: String? = null

) {
    // 편의 생성자: itemId, currentPrice, deadline 빼고 받기
    constructor(
        image: String,
        title: String,
        author: String,
        startPrice: Long,
        registerUserId: String,
        context: String
    ) : this(
        itemId = null,
        image = image,
        title = title,
        author = author,
        startPrice = startPrice,
        currentPrice = null,
        registerUserId = registerUserId,
        context = context,
        deadline = null,
        buyUserId = ""
    )
}
