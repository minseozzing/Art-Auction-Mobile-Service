package com.ssafy.ssafyfinalproject.secondActivity.repository

import android.util.Log
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.secondActivity.service.AiChatApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val TAG = "AiChatRepository_싸피"
class AiChatRepository {

    private val api =
        ApplicationClass.retrofit.create(AiChatApiService::class.java)

    suspend fun requestChat(prompt: String): String =
        withContext(Dispatchers.IO) {
            Log.d(TAG, "requestChat: ai service 보내기${mapOf("prompt" to prompt)}")
            val res = api.chat(mapOf("prompt" to prompt))
            res["message"] ?: "응답이 없습니다."
        }
}