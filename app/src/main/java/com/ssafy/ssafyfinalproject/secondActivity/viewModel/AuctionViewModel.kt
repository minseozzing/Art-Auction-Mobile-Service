package com.ssafy.ssafyfinalproject.secondActivity.viewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.firstActivity.repository.SignUpRepository
import com.ssafy.ssafyfinalproject.firstActivity.service.SignUpService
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

    val itemList : LiveData<List<Item>> = _itemList

    fun getItemList(){
        viewModelScope.launch {
            runCatching {
                repository.getItemList()
            }.onSuccess {
                _itemList.value = it
                Log.d(TAG, "getItemList: 확인 ${it}")
            }.onFailure {
                _itemList.value = listOf()
                Log.d(TAG, "getItemList: error ${it.message}")
            }
        }
    }
}