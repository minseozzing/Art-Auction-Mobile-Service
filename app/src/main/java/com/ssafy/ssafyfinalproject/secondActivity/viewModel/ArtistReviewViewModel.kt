package com.ssafy.ssafyfinalproject.secondActivity.viewModel

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.firstActivity.dto.ArtistReview
import com.ssafy.ssafyfinalproject.secondActivity.repository.ArtistReviewRepository
import com.ssafy.ssafyfinalproject.secondActivity.service.ArtistReviewService
import kotlinx.coroutines.launch

private const val TAG = "ArtistReviewViewModel_싸피"
class ArtistReviewViewModel : ViewModel() {

    private val repository: ArtistReviewRepository by lazy {
        val service = ApplicationClass.retrofit.create(ArtistReviewService::class.java)
        ArtistReviewRepository(service)
    }

    private val _artistReviewList = MutableLiveData<ArtistReview>()
    val artistReviewList: LiveData<ArtistReview>
        get() = _artistReviewList

    fun getArtistList(artist: String) {
        viewModelScope.launch {
            runCatching {
                repository.getArtistList(artist)   // 여기서 이미 ArtistReview 하나만 반환
            }.onSuccess {
                _artistReviewList.value = it
                Log.d(TAG, "getArtistList Success : $it")
            }.onFailure {
                Log.d(TAG, "getArtistList Error: ${it.message}")
            }
        }
    }
}
