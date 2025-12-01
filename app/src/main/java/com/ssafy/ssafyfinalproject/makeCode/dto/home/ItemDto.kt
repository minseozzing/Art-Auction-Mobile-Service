package com.ssafy.ssafyfinalproject.makeCode.dto.home

import java.util.Date

data class ItemDto(
    val itemId: Int,
    val registerUserId: String?,
    val image: String?,
    val title: String?,
    val startPrice: String?,
    val currentPrice: String?,
    val author: String?,
    val context: String?,
    val deadline: String?, // 서버에서 DATETIME 문자열로 받으면 String 처리 or ISO -> Date 변환 필요
    val highestBidde: String?
)