package com.ssafy.ssafyfinalproject.makeCode.viewModel

import android.util.Log
import androidx.lifecycle.*

import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.firstActivity.dto.ArtistReview
import com.ssafy.ssafyfinalproject.secondActivity.repository.HomeRepository
import com.ssafy.ssafyfinalproject.util.ApiResult
import kotlinx.coroutines.launch

private const val TAG = "HomeViewModel_싸피"
class HomeViewModel(private val repo: HomeRepository) : ViewModel() {

    private val _authorRatings = MutableLiveData<List<ArtistReview>>()
    val authorRatings: LiveData<List<ArtistReview>> = _authorRatings

    private val _unreceivedItems = MutableLiveData<List<Item>>()
    val unreceivedItems: LiveData<List<Item>> = _unreceivedItems

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun loadAll(userId: String) {
        viewModelScope.launch {
            val authorsResult = repo.fetchAuthorRatings()
            val itemsResult = repo.fetchUnreceivedItems(userId)

            var errorMessage: String? = null

            when (authorsResult) {
                is ApiResult.Success -> _authorRatings.value = authorsResult.data
                is ApiResult.Error -> errorMessage = authorsResult.message
            }

            when (itemsResult) {
                is ApiResult.Success -> {
                    Log.d(TAG, "loadAll: ${itemsResult.data}")
                    _unreceivedItems.value = itemsResult.data
                }
                is ApiResult.Error -> if (errorMessage == null) {
                    errorMessage = itemsResult.message
                }
            }

            _error.value = errorMessage
        }
    }
}

// ViewModel Factory
class HomeViewModelFactory(private val repo: HomeRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(repo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
