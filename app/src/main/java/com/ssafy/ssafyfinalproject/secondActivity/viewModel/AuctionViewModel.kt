package com.ssafy.ssafyfinalproject.secondActivity.viewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.secondActivity.repository.AuctionPriceRepository
import com.ssafy.ssafyfinalproject.secondActivity.repository.AuctionRepository
import com.ssafy.ssafyfinalproject.util.ApiResult
import com.ssafy.ssafyfinalproject.util.onError
import com.ssafy.ssafyfinalproject.util.onSuccess
import kotlinx.coroutines.launch
import okhttp3.MultipartBody

private const val TAG = "AuctionViewModel_싸피"

class AuctionViewModel : ViewModel() {

    private val repository: AuctionRepository by lazy {
        AuctionRepository()
    }

    private val _itemList = MutableLiveData<List<Item>>()
    val itemList: LiveData<List<Item>> get() = _itemList

    private val _registerResult = MutableLiveData<Int>()
    val registerResult: LiveData<Int> get() = _registerResult

    // NFC 기반 사용자가 작성한 리뷰 가져오기
    private val _selectedItem = MutableLiveData<Item>()
    val selectedItem: LiveData<Item> get() = _selectedItem

    // 입찰 결과 상태 코드 (e.g., 201, 409, 410, 404, 500)
    private val _bidStatusCode = MutableLiveData<Int?>()
    val bidStatusCode: LiveData<Int?> get() = _bidStatusCode

    fun clearBidStatusCode() {
        _bidStatusCode.value = null
    }

    fun getItemList() {
        viewModelScope.launch {
            repository.getItemList()
                .onSuccess { data, _ ->
                    _itemList.value = data
                    Log.d(TAG, "getItemList: $data")
                }
                .onError { error ->
                    _itemList.value = emptyList()
                    Log.d(TAG, "getItemList error: ${error.message}")
                }
        }
    }

    // 2. 리스트 업데이트 함수 (ListAdapter가 인식하도록 새 리스트 생성)
    fun updatePrice(itemId: Int, price: Long) {
        val currentList = _itemList.value ?: return

        // 해당 아이템을 찾아 가격이 다를 때만 copy 수행
        val updatedList = currentList.map { item ->
            if (item.itemId == itemId) {
                // 반드시 .copy()를 써야 ListAdapter의 DiffUtil이 변경을 감지함
                item.copy(currentPrice = price)
            } else {
                item
            }
        }

        // 데이터가 실제로 변경되었을 때만 postValue (무한 루프 방지)
        _itemList.value = updatedList
    }

    fun getSelectedItem(itemId: Int) {
        viewModelScope.launch {
            repository.getSelectedItem(itemId)
                .onSuccess { data, _ ->
                    _selectedItem.value = data
                }
                .onError { error ->
                    Log.d(TAG, "getSelectedItem error: ${error.message}")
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
            when (val uploadResult = repository.uploadImage(imagePart)) {
                is ApiResult.Success -> {
                    val item = Item(
                        image = uploadResult.data,
                        title = title,
                        author = author,
                        startPrice = startPrice,
                        registerUserId = registerUserId,
                        context = context
                    )
                    when (val postResult = repository.postItem(item)) {
                        is ApiResult.Success -> {
                            _registerResult.value = postResult.code
                            Log.d(
                                TAG,
                                "registerAuctionWithImage success, code : ${postResult.code}"
                            )
                        }
                        is ApiResult.Error -> {
                            _registerResult.value = postResult.code ?: -1
                            Log.e(
                                TAG,
                                "registerAuctionWithImage error : ${postResult.message}"
                            )
                        }
                    }
                }
                is ApiResult.Error -> {
                    _registerResult.value = uploadResult.code ?: -1
                    Log.e(TAG, "uploadImage error : ${uploadResult.message}")
                }
            }
        }
    }

    // 입찰
    fun placeBid(itemId: Int, userId: String, biddingPrice: Long) {
        viewModelScope.launch {
            when (val result = repository.placeBid(itemId, userId, biddingPrice)) {
                is ApiResult.Success -> {
                    _bidStatusCode.value = result.code
                    if (result.code == 201) {
                        _selectedItem.value = result.data
                    }
                }
                is ApiResult.Error -> {
                    _bidStatusCode.value = result.code ?: -1
                }
            }
        }
    }

    // 중복 구독 방지
    private val observingItemIds = mutableSetOf<Int>()

    // FireBase로 관리 되게 한
    // 경매 물품 조회에서 사용
    // itemId에 대한 가격
    private val _currentPrice = MutableLiveData<Pair<Int, Long>>()

    // LiveData를 읽기 전용 LiveData로 변환
    val currentPrice: LiveData<Pair<Int, Long>>
        get() = _currentPrice

    // FireBase를 이용한 실시간 가격 구독 설정
    fun observeCurrentPrice(itemId: Int) {

        if (observingItemIds.contains(itemId)) return
        observingItemIds.add(itemId)

        AuctionPriceRepository
            .observePrice(itemId)
            .observeForever { price ->
                // 중요: 값이 들어오자마자 리스트의 해당 아이템 가격을 업데이트함
                updatePrice(itemId, price)
            }
    }

    // 상세 화면 전용 Firebase 현재가
    private val _detailCurrentPrice = MutableLiveData<Long>()
    val detailCurrentPrice: LiveData<Long> get() = _detailCurrentPrice

    // 상세 화면에서 사용하는 Firebase 실시간 가격 구독
    fun observeDetailCurrentPrice(itemId: Int) {
        AuctionPriceRepository
            .observePrice(itemId)
            .observeForever { price ->
                _detailCurrentPrice.value = price
            }
    }

    private val _currentPriceNotificationMap =
        MutableLiveData<Map<Int, Boolean>>(emptyMap())

    val currentPriceNotificationMap: LiveData<Map<Int, Boolean>> =
        _currentPriceNotificationMap

    // 서버에서 알림 상태 가져오기
    fun fetchNotificationStateFromServer(itemId: Int, userId: String) {
        viewModelScope.launch {
            when (val result = repository.getNotificationState(itemId, userId)) {
                is ApiResult.Success -> {
                    updateNotificationMap { it + (result.data.itemId to result.data.enable) }
                }
                is ApiResult.Error -> {
                    Log.e(TAG, "알림 상태 가져오기 실패: ${result.message}")
                }
            }
        }
    }

    fun currentPriceNotificationONOFF(
        itemId: Int,
        userId: String,
        isOn: Boolean
    ) {
        // 현재 상태 가져오기
        val currentState = _currentPriceNotificationMap.value?.get(itemId)

        // 상태가 같으면 아무 것도 하지 않음
        if (currentState == isOn) return

        // UI 반영
        updateNotificationMap { it + (itemId to isOn) }

        // 서버로 전송
        viewModelScope.launch {
            when (val result = repository.updateCurrentPriceNotification(itemId, userId, isOn)) {
                is ApiResult.Success -> Unit
                is ApiResult.Error -> {
                    updateNotificationMap { it + (itemId to (currentState ?: !isOn)) }
                }
            }
        }
    }

    private fun updateNotificationMap(update: (Map<Int, Boolean>) -> Map<Int, Boolean>) {
        val current = _currentPriceNotificationMap.value ?: emptyMap()
        _currentPriceNotificationMap.value = update(current)
    }

    override fun onCleared() {
        super.onCleared()
        // Firebase 리스너 전체 정리
        AuctionPriceRepository.clearAll()
    }
}
