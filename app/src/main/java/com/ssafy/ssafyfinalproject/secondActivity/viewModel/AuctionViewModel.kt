// app/src/main/java/com/ssafy/ssafyfinalproject/secondActivity/viewModel/AuctionViewModel.kt
package com.ssafy.ssafyfinalproject.secondActivity.viewModel

import android.util.Log
import androidx.lifecycle.*
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.secondActivity.repository.AuctionRepository
import com.ssafy.ssafyfinalproject.secondActivity.service.AuctionService
import kotlinx.coroutines.launch
import okhttp3.MultipartBody

private const val TAG = "AuctionViewModel_싸피"

class AuctionViewModel : ViewModel() {

    private val repository: AuctionRepository by lazy {
        val service = ApplicationClass.retrofit.create(AuctionService::class.java)
        AuctionRepository(service)
    }

    private val _itemList = MutableLiveData<List<Item>>()
    val itemList: LiveData<List<Item>> get() = _itemList

    private val _registerResult = MutableLiveData<Int>()
    val registerResult: LiveData<Int> get() = _registerResult

    private val _selectedItem = MutableLiveData<Item>()
    val selectedItem: LiveData<Item> get() = _selectedItem

    fun getItemList() {
        viewModelScope.launch {
            runCatching {
                repository.getItemList()
            }.onSuccess {
                _itemList.value = it
                Log.d(TAG, "getItemList: $it")
            }.onFailure {
                _itemList.value = emptyList()
                Log.d(TAG, "getItemList error: ${it.message}")
            }
        }
    }

    fun getSelectedItem(itemId: Int) {
        viewModelScope.launch {
            runCatching {
                repository.getSelectedItem(itemId)
            }.onSuccess {
                _selectedItem.value = it
            }.onFailure {
                Log.d(TAG, "getSelectedItem error: ${it.message}")
            }
        }
    }
    fun postItem(
        imagePart: MultipartBody.Part,
        title: String,
        author: String,
        startPrice: Long,
        registerUserId: String,
        context: String
    ) {
        viewModelScope.launch {
            runCatching {
                // 1) 이미지 업로드해서 URL/경로 받기
                val imageUrl = repository.uploadImage(imagePart)

                // 2) Item 생성
                val item = Item(
                    image = imageUrl,
                    title = title,
                    author = author,
                    startPrice = startPrice,
                    registerUserId = registerUserId,
                    context = context
                )

                // 3) 서버에 Item 등록
                repository.postItem(item)
            }.onSuccess { code ->
                _registerResult.value = code
                Log.d(TAG, "registerAuctionWithImage success, code : $code")
            }.onFailure { e ->
                _registerResult.value = -1
                Log.e(TAG, "registerAuctionWithImage error : ${e.message}", e)
            }
        }
    }
}
