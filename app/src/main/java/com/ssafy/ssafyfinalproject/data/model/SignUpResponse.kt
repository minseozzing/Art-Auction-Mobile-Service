package com.ssafy.template.data.model

import com.google.gson.annotations.SerializedName
import com.ssafy.template.base.BaseResponse

data class SignUpResponse(
    @SerializedName("result") val result: ResultUser
) : BaseResponse()
