package com.ssafy.ssafyfinalproject.baseCode.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ssafy.ssafyfinalproject.baseCode.data.model.ExamplePostSignUpRequest
import com.ssafy.ssafyfinalproject.baseCode.data.model.ExampleSignUpResponse
import com.ssafy.ssafyfinalproject.baseCode.data.model.ExampleUserResponse
import com.ssafy.ssafyfinalproject.baseCode.data.remote.HomeApi
import kotlinx.coroutines.launch

class ExampleHomeViewModel: ViewModel() {
    private val _user = MutableLiveData<ExampleUserResponse?>()
    val user:LiveData<ExampleUserResponse?>
        get() = _user

    private val _signUpUser = MutableLiveData<ExampleSignUpResponse?>()
    val signUpUser:LiveData<ExampleSignUpResponse?>
        get() = _signUpUser

    fun getUserData(){
        viewModelScope.launch {
            try {
                _user.value = HomeApi.homeRetrofitService.getUsers()
            } catch (e: Exception) {
                _user.value = null
            }
        }
    }

    fun getSignUpUser(postSignUpRequest: ExamplePostSignUpRequest){
        viewModelScope.launch {
            try {
                _signUpUser.value = HomeApi.homeRetrofitService.postSignUp(postSignUpRequest)
            } catch (e: Exception) {
                _user.value =  null
            }
        }
    }
}
