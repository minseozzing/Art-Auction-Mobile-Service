package com.ssafy.ssafyfinalproject.secondActivity.viewModel

import android.util.Log
import androidx.lifecycle.*
import com.ssafy.ssafyfinalproject.dto.Cash
import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.dto.ItemReview
import com.ssafy.ssafyfinalproject.dto.MyInfoDto
import com.ssafy.ssafyfinalproject.secondActivity.repository.AuctionPriceRepository
import com.ssafy.ssafyfinalproject.secondActivity.repository.MyPageRepository
import com.ssafy.ssafyfinalproject.util.ApiResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody

private const val TAG = "MyPageViewModel_싸피"

class MyPageViewModel : ViewModel() {

    private val repository: MyPageRepository by lazy {
        MyPageRepository()
    }

    // 중복 구독 방지
    private val observedRegistItemIds = mutableSetOf<Int>()

    private val _myInfo = MutableLiveData<MyInfoDto?>()
    val myInfo: LiveData<MyInfoDto?> = _myInfo

    private val _successfulList = MutableLiveData<List<Item>>()
    val successfulList: LiveData<List<Item>> = _successfulList

    private val _registList = MutableLiveData<List<Item>>()
    val registList: LiveData<List<Item>> = _registList

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error


    private val _currentCash = MutableLiveData<Long>()

    val currentCash : LiveData<Long>
        get() = _currentCash

    /**
     * 서버에서 내 정보와 리스트들 불러오기
     */
    fun fetchMyInfo(userId: String) {
        viewModelScope.launch {
            when (val result = repository.getMyInfo(userId)) {
                is ApiResult.Success -> {
                    val response = result.data
                    _myInfo.value = response
                    _successfulList.value = response.successfulBidList.map { dto ->
                        val old = _registList.value?.find { it.itemId == dto.itemId }
                        Item(
                            itemId = dto.itemId,
                            registerUserId = dto.registerUserId ?: "",
                            image = dto.image,
                            title = dto.title,
                            startPrice = dto.startPrice,
                            currentPrice = old?.currentPrice ?: dto.currentPrice,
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

                    _registList.value?.forEach { item ->
                        observeRegistItemPrice(item.itemId!!)
                    }

                    _error.value = null
                    Log.d(TAG, "fetchMyInfo success: $response")
                }
                is ApiResult.Error -> {
                    _myInfo.value = null
                    _successfulList.value = emptyList()
                    _registList.value = emptyList()
                    _error.value = result.message
                    Log.e(TAG, "fetchMyInfo error: ${result.message}", result.throwable)
                }
            }
        }
    }

    /**
     * 등록한 경매 아이템의 currentPrice만 실시간 반영
     */
    fun observeRegistItemPrice(itemId: Int) {

        // 🔥 이미 구독 중이면 다시 붙이지 않음
        if (observedRegistItemIds.contains(itemId)) return
        observedRegistItemIds.add(itemId)

        // itemId에 따른 FireBase RealTime을 통한 실시간 가격 변동 사항을 가져온다.
        AuctionPriceRepository
            .observePrice(itemId)
            .observeForever { price ->

                // 본인이 등록한 경매 물품 가져오기
                val currentList = _registList.value ?: return@observeForever

                // 거기서 해당 아이템의 가격만 변경
                val updatedList = currentList.map { item ->
                    if (item.itemId == itemId) {
                        item.copy(currentPrice = price)
                    } else {
                        item
                    }
                }

                _registList.postValue(updatedList)
            }
    }

    fun updateItemInfo(itemId: Int, title: String, author: String, context: String) {
        viewModelScope.launch {
            val ok = when (
                repository.updateAuction(
                    itemId,
                    Item(
                        title = title,
                        author = author,
                        context = context
                    )
                )
            ) {
                is ApiResult.Success -> true
                is ApiResult.Error -> false
            }

            if (ok) {
                _registList.value = _registList.value?.map { item ->
                    if (item.itemId == itemId) {
                        item.copy(
                            title = title,
                            author = author,
                            context = context
                        )
                    } else {
                        item
                    }
                }
            }
            _operationResult.value = ok
        }
    }



    fun updateCash(cash: Cash)
    {
        Log.d(TAG, "updateCash DTO: ${cash}")
        viewModelScope.launch {
            when (val result = repository.updateCash(cash)) {
                is ApiResult.Success -> {
                    _currentCash.value = result.data
                    Log.d(TAG, "updateCash success : ${result.data}")
                }
                is ApiResult.Error -> {
                    Log.d(TAG, "updateCash error : ${result.message}")
                }
            }
        }
    }

    private val _profileImageVersion = MutableLiveData<Long>(0L)
    val profileImageVersion: LiveData<Long> = _profileImageVersion

    fun postUserProfile(userId: String, imagePart: MultipartBody.Part) {
        viewModelScope.launch {
            when (val result = repository.postUserProfile(userId, imagePart)) {
                is ApiResult.Success -> {
                    Log.d(TAG, "postUserProfile Success: ${result.code}")
                    _profileImageVersion.value = System.currentTimeMillis()
                    fetchMyInfo(userId)
                }
                is ApiResult.Error -> {
                    Log.d(TAG, "postUserProfile Error : ${result.message}")
                }
            }
        }
    }

    // 조회한 리뷰 (null = 없음)
    private val _fetchedReview = MutableLiveData<ItemReview?>()
    val fetchedReview: LiveData<ItemReview?> = _fetchedReview

    // 마지막 작업 성공 여부 (create/update/delete)
    private val _operationResult = MutableLiveData<Boolean>()
    val operationResult: LiveData<Boolean> = _operationResult


    // 1) 특정 itemId, userId로 review 조회 (있으면 첫번째 반환, 없으면 null)
    fun loadReviewByItemAndUser(itemId: Int, userId: String) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                repository.getReviewbyItemAndUser(itemId, userId)
            }
            when (result) {
                is ApiResult.Success -> {
                    Log.d(TAG, "loadReviewByItemAndUser: ${result.data}")
                    _fetchedReview.value = result.data
                }
                is ApiResult.Error -> {
                    Log.d(TAG, "loadReviewByItemAndUser error: ${result.message}")
                    _fetchedReview.value = null
                }
            }
        }
    }

    // 2) 생성
    fun createReview(itemId: Int, dto: ItemReview) {
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) {
                when (repository.createReview(itemId, dto)) {
                    is ApiResult.Success -> true
                    is ApiResult.Error -> false
                }
            }
            _operationResult.value = ok
            _fetchedReview.value = dto
        }
    }

    // 3) 수정
    fun updateReview(itemId: Int, dto: ItemReview) {
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) {
                when (repository.updateReview(itemId, dto)) {
                    is ApiResult.Success -> true
                    is ApiResult.Error -> false
                }
            }
            _operationResult.value = ok
            _fetchedReview.value = dto
        }
    }

    // 4) 삭제
    fun deleteReview(itemId: Int, userId: String) {
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) {
                when (repository.deleteReview(itemId, userId)) {
                    is ApiResult.Success -> true
                    is ApiResult.Error -> false
                }
            }
            _operationResult.value = ok
            _fetchedReview.value = null
        }
    }

    private val _receiveStateCode = MutableLiveData<Int>()
    val receiveStatusCode: LiveData<Int> = _receiveStateCode


    fun confirmReceive(itemId: Int, userId: String)
    {
        viewModelScope.launch {
            when (val result = repository.confirmReceive(itemId, userId)) {
                is ApiResult.Success -> {
                    _receiveStateCode.value = result.code
                }
                is ApiResult.Error -> {
                    _receiveStateCode.value = result.code ?: -1
                }
            }
        }
    }

    // ===== 미수령 목록 갱신 이벤트 =====
    private val _unreceivedChanged = MutableLiveData<Unit>()
    val unreceivedChanged: LiveData<Unit> get() = _unreceivedChanged

    fun notifyUnreceivedChanged() {
        _unreceivedChanged.value = Unit
    }

    fun clearReview() {
        _fetchedReview.value = null
        _operationResult.value = false // 결과값도 초기화
    }

    override fun onCleared() {
        super.onCleared()

        observedRegistItemIds.clear()
        AuctionPriceRepository.clearAll()
    }
}
