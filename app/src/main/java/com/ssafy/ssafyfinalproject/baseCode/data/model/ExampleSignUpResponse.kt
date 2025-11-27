package com.ssafy.ssafyfinalproject.baseCode.data.model

import com.google.gson.annotations.SerializedName
import com.ssafy.ssafyfinalproject.baseCode.base.BaseResponse

data class ExampleSignUpResponse(
    @SerializedName("result") val result: ExampleResultUser
) : BaseResponse()
