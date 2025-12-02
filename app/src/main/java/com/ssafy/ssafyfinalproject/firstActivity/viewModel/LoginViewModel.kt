package com.ssafy.ssafyfinalproject.firstActivity.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ssafy.ssafyfinalproject.firstActivity.repository.LoginRepository
import kotlinx.coroutines.launch

private const val TAG = "LoginViewModel_싸피"
class LoginViewModel(
    private val repo: LoginRepository
) : ViewModel() {

    private val _loginResult = MutableLiveData<Boolean>()
    val loginResult: LiveData<Boolean> get() = _loginResult

    fun login(id: String, pwd: String) {
        viewModelScope.launch {
            val isSuccess = repo.login(id, pwd)
            _loginResult.value = isSuccess
        }
    }
}