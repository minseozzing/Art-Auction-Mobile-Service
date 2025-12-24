package com.ssafy.ssafyfinalproject.secondActivity.viewModel


import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ssafy.ssafyfinalproject.dto.AiChatMessage
import com.ssafy.ssafyfinalproject.dto.AiMessageType
import com.ssafy.ssafyfinalproject.secondActivity.repository.AiChatRepository
import com.ssafy.ssafyfinalproject.util.ApiResult
import kotlinx.coroutines.launch
class AiChatViewModel : ViewModel() {

    // ViewModel 내부에서 Repository 생성
    private val repository = AiChatRepository()

    private val _messages = MutableLiveData<List<AiChatMessage>>(emptyList())
    val messages: LiveData<List<AiChatMessage>> = _messages

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    fun sendMessage(text: String) {
        val current = _messages.value!!.toMutableList()

        // 1. 내 메시지 추가
        current.add(AiChatMessage(text, AiMessageType.USER))
        // 2. 로딩 메시지 추가
        current.add(AiChatMessage("", AiMessageType.LOADING))
        _messages.value = current

        _loading.value = true

        viewModelScope.launch {
            when (val result = repository.requestChat(text)) {
                is ApiResult.Success -> {
                    val updated = _messages.value!!.toMutableList()
                    updated.removeLast()
                    updated.add(AiChatMessage(result.data, AiMessageType.AI))
                    _messages.value = updated
                }
                is ApiResult.Error -> {
                    val updated = _messages.value!!.toMutableList()
                    if (updated.isNotEmpty() && updated.last().type == AiMessageType.LOADING) {
                        updated.removeLast()
                    }
                    updated.add(
                        AiChatMessage(
                            message = "❗ GPT 응답에 실패했습니다.\n네트워크 상태를 확인해주세요.",
                            type = AiMessageType.AI
                        )
                    )
                    _messages.value = updated
                    _error.value = "응답에 실패했습니다."
                }
            }
            _loading.value = false
        }
    }
}
