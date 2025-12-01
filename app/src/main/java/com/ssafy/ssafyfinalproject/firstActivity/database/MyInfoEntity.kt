package com.ssafy.ssafyfinalproject.firstActivity.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "my_info")
data class MyInfoEntity(
    @PrimaryKey val userId: String,
    val nickname: String,
    val image: String,
    val rank: Int,
    val cash: Long
)