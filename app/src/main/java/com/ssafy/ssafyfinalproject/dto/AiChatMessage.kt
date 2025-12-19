package com.ssafy.ssafyfinalproject.dto

enum class AiMessageType {
    USER,      // 내 말풍선
    AI,        // GPT 말풍선
    LOADING    // 응답 대기 중
}

data class AiChatMessage(
    val message: String,
    val type: AiMessageType,
    val time: Long = System.currentTimeMillis()
)

