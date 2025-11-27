package com.ssafy.ssafyfinalproject.baseCode.data.model

import com.google.gson.annotations.SerializedName

data class ExamplePostSignUpRequest(
    @SerializedName("userId") val userId: String,
    @SerializedName("pwd") val password: String
)
