package com.ssafy.ssafyfinalproject.secondActivity.service


import retrofit2.http.Body
import retrofit2.http.POST

interface AiChatApiService {

    @POST("api/ai/chat")
    suspend fun chat(
        @Body body: Map<String, String>
    ): Map<String, String>
}