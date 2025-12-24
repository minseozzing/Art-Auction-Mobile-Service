package com.ssafy.ssafyfinalproject.secondActivity.viewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ssafy.ssafyfinalproject.firstActivity.dto.ArtistReview
import com.ssafy.ssafyfinalproject.secondActivity.repository.ArtistReviewRepository
import com.ssafy.ssafyfinalproject.util.ApiResult
import com.ssafy.ssafyfinalproject.util.onError
import com.ssafy.ssafyfinalproject.util.onSuccess
import kotlinx.coroutines.launch

private const val TAG = "ArtistReviewViewModel_싸피"
class ArtistReviewViewModel : ViewModel() {

    private val repository: ArtistReviewRepository by lazy {
        ArtistReviewRepository()
    }

    private val _artistReviewList = MutableLiveData<ArtistReview>()
    val artistReviewList: LiveData<ArtistReview>
        get() = _artistReviewList

    fun getArtistList(artist: String) {
        viewModelScope.launch {
            repository.getArtistList(artist)
                .onSuccess { data, _ ->
                    _artistReviewList.value = data
                    Log.d(TAG, "getArtistList Success : $data")
                }
                .onError { error ->
                    Log.d(TAG, "getArtistList Error: ${error.message}")
                }
        }
    }
}
