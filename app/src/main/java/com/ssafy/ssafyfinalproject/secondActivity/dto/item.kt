package com.ssafy.ssafyfinalproject.secondActivity.dto

import java.util.Date

data class item(val itemId : Int, val image : String, val title : String, val author : String, val startPrice : Long, val currentPrice : Long, val registerUserId : String, val context: String, val deadLine : Date) {
}