package com.ssafy.ssafyfinalproject.dto

import com.google.gson.annotations.SerializedName

data class Cash(val userId : String, @SerializedName("deltaCash") val cash : Long)
