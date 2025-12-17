package com.ssafy.ssafyfinalproject.dto

data class MyInfoDto(
    val image: String,
    val nickname: String,
    val imageVersion : Long,
    val rank: Long,
    val cash: Long,
    val successfulBidList: List<Item>,
    val registItemList: List<Item>
)
