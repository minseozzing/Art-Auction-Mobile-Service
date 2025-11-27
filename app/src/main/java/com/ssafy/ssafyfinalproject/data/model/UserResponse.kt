package com.ssafy.template.data.model

import com.google.gson.annotations.SerializedName
import com.ssafy.template.base.BaseResponse

//BaseResponse 상속
data class UserResponse(
    @SerializedName("result") val result: ArrayList<ResultUser>
) : BaseResponse()
