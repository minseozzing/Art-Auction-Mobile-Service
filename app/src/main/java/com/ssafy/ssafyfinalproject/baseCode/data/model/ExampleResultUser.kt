package com.ssafy.ssafyfinalproject.baseCode.data.model

import com.google.gson.annotations.SerializedName

data class ExampleResultUser(
    @SerializedName("userId") val userId: String,
    @SerializedName("name") val name: String
)
