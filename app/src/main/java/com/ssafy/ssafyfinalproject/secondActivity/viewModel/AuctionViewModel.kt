// app/src/main/java/com/ssafy/ssafyfinalproject/secondActivity/viewModel/AuctionViewModel.kt
package com.ssafy.ssafyfinalproject.secondActivity.viewModel

import android.util.Log
import androidx.lifecycle.*
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.secondActivity.repository.AuctionRepository
import com.ssafy.ssafyfinalproject.secondActivity.service.AuctionService
import kotlinx.coroutines.launch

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

    fun postItem(item: Item) {
        viewModelScope.launch {
            runCatching {
                repository.postItem(item)
            }.onSuccess { code ->
                _registerResult.value = code
                Log.d(TAG, "postItem code : $code")
            }.onFailure { e ->
                _registerResult.value = -1
                Log.d(TAG, "postItem error : ${e.message}")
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
}
