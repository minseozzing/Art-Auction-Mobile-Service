package com.ssafy.ssafyfinalproject.secondActivity.viewModel

import android.util.Log
import androidx.lifecycle.*
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.secondActivity.repository.AuctionRepository
import com.ssafy.ssafyfinalproject.secondActivity.service.AuctionService
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import retrofit2.HttpException
import retrofit2.Response
import com.ssafy.ssafyfinalproject.secondActivity.repository.AuctionPriceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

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


                val fileName = repository.uploadImage(imagePart)

                val item = Item(
                    image = fileName,
                    title = title,
                    author = author,
                    startPrice = startPrice,
                    registerUserId = registerUserId,
                    context = context
                )

                repository.postItem(item)
            }.onSuccess { code ->
                // /auctionRegist 의 HTTP 코드
                _registerResult.value = code
                Log.d(TAG, "registerAuctionWithImage success, code : $code")
            }.onFailure { e ->
                Log.e(TAG, "registerAuctionWithImage error : ${e.message}", e)

                if (e is HttpException) {
                    _registerResult.value = e.code()
                } else {
                    // 네트워크 오류, 파싱 오류 등
                    _registerResult.value = -1
                }
            }
        }
    }

    // 새 함수: 입찰
    fun placeBid(itemId: Int, userId: String, biddingPrice: Long) {
        viewModelScope.launch {
            runCatching {
                repository.placeBid(itemId, userId, biddingPrice)
            }.onSuccess { response: Response<Item> ->
                // HTTP 상태 코드 저장
                _bidStatusCode.value = response.code()

                if (response.isSuccessful) {
                    // 성공(2xx) -> 바디에 Item이 있음 (서버는 201으로 보내도록 되어 있음)
                    response.body()?.let { item ->
                        _selectedItem.value = item
                    }
                } else {
                    // 실패(409, 410, 404, 500 등) -> 서버가 바디에 Item을 넣어준다면 그대로 파싱됨
                    response.errorBody()?.let {
                        // 필요 시 errorBody 처리 (JSON 파싱) — 생략 가능
                    }
                    // 서버가 실패 시에도 result body로 Item(부분 정보)을 보낸다면:
                    try {
                        val errorItem = response.body() // 보통 null, 서버가 보내면 채워짐
                        if (errorItem != null) _selectedItem.value = errorItem?:Item()
                    } catch (e: Exception) {
                        // ignore
                    }
                }
            }.onFailure { throwable ->
                // 네트워크/예외 발생
                _bidStatusCode.value = -1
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
                // itemId에 따른 price로 설정
                // key : itemId, value : price
                // 중요: 값이 들어오자마자 리스트의 해당 아이템 가격을 업데이트함
                updatePrice(itemId, price)
            }
    }

    // 상세 화면 전용 Firebase 현재가
    private val _detailCurrentPrice = MutableLiveData<Long>()
    val detailCurrentPrice: LiveData<Long> get() = _detailCurrentPrice

    //  상세 화면에서 사용하는 Firebase 실시간 가격 구독
    fun observeDetailCurrentPrice(itemId: Int) {
        AuctionPriceRepository
            .observePrice(itemId)
            .observeForever { price ->
                _detailCurrentPrice.value = price
            }
    }

    private val _currentPriceNotificationMap =
        MutableStateFlow<Map<Int, Boolean>>(emptyMap())

    val currentPriceNotificationMap: StateFlow<Map<Int, Boolean>> =
        _currentPriceNotificationMap


    // 서버에서 알림 상태 가져오기
    fun fetchNotificationStateFromServer(itemId: Int, userId: String) {
        viewModelScope.launch {
            runCatching {
                repository.getNotificationState(itemId, userId)
            }.onSuccess { dto ->
                _currentPriceNotificationMap.update { it + (dto.itemId to dto.enable) }
            }.onFailure {
                Log.e(TAG, "알림 상태 가져오기 실패: ${it.message}")
            }
        }
    }

    fun currentPriceNotificationONOFF(
        itemId: Int,
        userId: String,
        isOn: Boolean
    ) {
        // 현재 상태 가져오기
        val currentState = _currentPriceNotificationMap.value[itemId]

        // 상태가 같으면 아무 것도 하지 않음
        if (currentState == isOn) return

        // UI 반영
        _currentPriceNotificationMap.update { it + (itemId to isOn) }

        // 서버로 전송
        viewModelScope.launch {
            runCatching {
                repository.updateCurrentPriceNotification(itemId, userId, isOn)
            }.onFailure {
                // 실패 시 롤백
                _currentPriceNotificationMap.update {
                    it + (itemId to (currentState ?: !isOn))
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()

        // Firebase 리스너 전체 정리
        AuctionPriceRepository.clearAll()
    }
}
