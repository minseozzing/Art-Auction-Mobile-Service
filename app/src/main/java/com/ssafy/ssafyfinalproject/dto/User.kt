package com.ssafy.ssafyfinalproject.dto

data class User(    val userId: String,
                    val password: String,
                    val nickname: String,
                    val cash: Long,
                    val image: String,
                    val rank: Int,
                    val successfulBidList: List<Item>,
                    val registItemList: List<Item>
)
