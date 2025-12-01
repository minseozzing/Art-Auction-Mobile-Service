package com.ssafy.ssafyfinalproject.makeCode.viewModel

import android.util.Log
import androidx.lifecycle.*
import com.ssafy.ssafyfinalproject.dto.AuthorRating
import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.firstActivity.dto.ArtistReview
import com.ssafy.ssafyfinalproject.secondActivity.repository.HomeRepository
import kotlinx.coroutines.launch

private const val TAG = "HomeViewModel_싸피"
class HomeViewModel(private val repo: HomeRepository) : ViewModel() {

    private val _authorRatings = MutableLiveData<List<AuthorRating>>()
    val authorRatings: LiveData<List<AuthorRating>> = _authorRatings

    private val _unreceivedItems = MutableLiveData<List<Item>>()
    val unreceivedItems: LiveData<List<Item>> = _unreceivedItems

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun loadAll(userId: String) {
        viewModelScope.launch {
            try {
                val authors: List<AuthorRating> = repo.fetchAuthorRatings()
                val items: List<Item> = repo.fetchUnreceivedItems(userId)
                Log.d(TAG, "loadAll: $items")
                _authorRatings.value = authors
                _unreceivedItems.value = items
                _error.value = null
            } catch (e: Exception) {
                e.printStackTrace()
                _error.value = e.message
            }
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
