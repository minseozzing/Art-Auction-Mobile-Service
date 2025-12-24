package com.ssafy.ssafyfinalproject.secondActivity.repository

import android.util.Log
import com.ssafy.ssafyfinalproject.secondActivity.service.AiChatApiService
import com.ssafy.ssafyfinalproject.util.ApiCall
import com.ssafy.ssafyfinalproject.util.ApiProvider
import com.ssafy.ssafyfinalproject.util.ApiResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val TAG = "AiChatRepository_싸피"
class AiChatRepository {

    private val api: AiChatApiService = ApiProvider.service()

    suspend fun requestChat(prompt: String): ApiResult<String> =
        withContext(Dispatchers.IO) {
            ApiCall.safeCall {
                Log.d(TAG, "requestChat: ai service 보내기${mapOf("prompt" to prompt)}")
                val res = api.chat(mapOf("prompt" to prompt))
                res["message"] ?: "응답이 없습니다."
            }
        }
}
