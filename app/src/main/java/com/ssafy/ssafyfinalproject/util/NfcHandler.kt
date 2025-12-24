package com.ssafy.ssafyfinalproject.util

import android.nfc.Tag
import android.nfc.tech.Ndef
import android.util.Log

private const val TAG = "NfcHandler_싸피"

data class NfcPayload(val itemId: Int, val userId: String?)

class NfcHandler {
    fun parseTag(tag: Tag): NfcPayload? {
        return try {
            val ndef = Ndef.get(tag) ?: return null
            ndef.connect()
            val message = ndef.ndefMessage ?: return null
            var itemId: Int? = null
            var userId: String? = null

            for (record in message.records) {
                val payload = record.payload
                val langLen = if (payload.isNotEmpty()) payload[0].toInt() and 0x3F else 0
                val start = (1 + langLen).coerceAtMost(payload.size)
                val text = String(payload, start, payload.size - start, Charsets.UTF_8)
                    .replace("\u0000", "")
                    .trim()

                if (itemId == null) {
                    Regex("itemId=(\\d+)").find(text)
                        ?.groupValues?.get(1)
                        ?.toIntOrNull()
                        ?.let { itemId = it }
                }
                if (userId.isNullOrBlank()) {
                    Regex("userId=([^\\s,;]+)").find(text)
                        ?.groupValues?.get(1)
                        ?.trim()
                        ?.let { userId = it }
                }
            }

            val finalItemId = itemId ?: return null
            NfcPayload(finalItemId, userId)
        } catch (e: Exception) {
            Log.e(TAG, "NFC 처리 오류", e)
            null
        }
    }
}
