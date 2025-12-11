package com.ssafy.ssafyfinalproject.secondActivity.viewModel

import android.util.Log
import androidx.lifecycle.*
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.dto.Cash
import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.dto.MyInfoDto
import com.ssafy.ssafyfinalproject.secondActivity.repository.MyPageRepository
import com.ssafy.ssafyfinalproject.secondActivity.service.MyInfoService
import kotlinx.coroutines.launch

private const val TAG = "MyPageViewModel_싸피"

class MyPageViewModel : ViewModel() {

    private val repository: MyPageRepository by lazy {
        val service = ApplicationClass.retrofit.create(MyInfoService::class.java)
        MyPageRepository(service)
    }

    private val _myInfo = MutableLiveData<MyInfoDto?>()
    val myInfo: LiveData<MyInfoDto?> = _myInfo

    private val _successfulList = MutableLiveData<List<Item>>()
    val successfulList: LiveData<List<Item>> = _successfulList

    private val _registList = MutableLiveData<List<Item>>()
    val registList: LiveData<List<Item>> = _registList

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error


    private val _currentCash = MutableLiveData<Long>();

    val currentCash : LiveData<Long>
        get() = _currentCash

    /**
     * 서버에서 내 정보와 리스트들 불러오기
     */
    fun fetchMyInfo(userId: String) {
        viewModelScope.launch {
            runCatching {
                repository.getMyInfo(userId)
            }.onSuccess { response ->
                _myInfo.value = response
                // DTO -> Adapter용 모델 매핑
                _successfulList.value = response.successfulBidList.map { dto ->
                   Item(
                        itemId = dto.itemId,
                        registerUserId = dto.registerUserId ?: "",
                        image = dto.image,
                        title = dto.title,
                        startPrice = dto.startPrice,
                        currentPrice = dto.currentPrice,
                        author = dto.author,
                        context = dto.context,
                        deadline = dto.deadline,
                        buyUserId = dto.buyUserId
                    )
                }
                _registList.value = response.registItemList.map { dto ->
                    Item(
                        itemId = dto.itemId,
                        registerUserId = dto.registerUserId ?: "",
                        image = dto.image,
                        title = dto.title,
                        startPrice = dto.startPrice,
                        currentPrice = dto.currentPrice,
                        author = dto.author,
                        context = dto.context,
                        deadline = dto.deadline,
                        buyUserId = dto.buyUserId
                    )
                }
                _error.value = null
                Log.d(TAG, "fetchMyInfo success: $response")
            }.onFailure { t ->
                _myInfo.value = null
                _successfulList.value = emptyList()
                _registList.value = emptyList()
                _error.value = t.message
                Log.e(TAG, "fetchMyInfo error: ${t.message}", t)
            }
        }
    }



    fun updateCash(cash: Cash)
    {
        viewModelScope.launch {
            runCatching {
                repository.updateCash(cash)
            }.onSuccess {
                _currentCash.value = it

                Log.d(TAG, "updateCash success : ${it}")
            }.onFailure {
                Log.d(TAG, "updateCash error : ${it.message}")
            }
        }
    }
}
