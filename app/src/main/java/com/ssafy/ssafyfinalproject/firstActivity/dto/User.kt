package com.ssafy.ssafyfinalproject.firstActivity.dto

data class User(
    val userId: String,
    val password: String,
    val nickname: String,
    val cash: Long? = 0,
    val image: String? = null,
    val rank: Int? = 0,
    val successfulBidList: List<Item>? = null,
    val registItemList: List<Item>? = null
)
