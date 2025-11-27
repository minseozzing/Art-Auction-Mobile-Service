package com.ssafy.ssafyfinalproject.baseCode.data.model

import com.google.gson.annotations.SerializedName
import com.ssafy.ssafyfinalproject.baseCode.base.BaseResponse

//BaseResponse 상속
data class ExampleUserResponse(
    @SerializedName("result") val result: ArrayList<ExampleResultUser>
) : BaseResponse()
