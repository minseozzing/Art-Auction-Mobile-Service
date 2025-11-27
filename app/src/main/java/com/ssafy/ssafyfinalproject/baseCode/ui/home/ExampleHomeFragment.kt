package com.ssafy.ssafyfinalproject.baseCode.ui.home

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.fragment.app.viewModels
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseFragment
import com.ssafy.ssafyfinalproject.baseCode.data.model.ExamplePostSignUpRequest
import com.ssafy.ssafyfinalproject.databinding.ExampleFragmentHomeBinding

private const val TAG = "HomeFragment_싸피"
class ExampleHomeFragment : BaseFragment<ExampleFragmentHomeBinding>(ExampleFragmentHomeBinding::bind, R.layout.example_fragment_home) {

    private val homeViewModel: ExampleHomeViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        registerObserver()

        binding.homeButtonTryGet.setOnClickListener {
            showLoadingDialog()
            homeViewModel.getUserData()
        }

        binding.homeBtnTryPostHttpMethod.setOnClickListener {
            val userId = binding.homeEtId.text.toString()
            val password = binding.homeEtPw.text.toString()
            val postRequest = ExamplePostSignUpRequest(userId = userId, password = password)

            showLoadingDialog()
            homeViewModel.getSignUpUser(postRequest)
        }
    }

    private fun registerObserver(){
        homeViewModel.user.observe(viewLifecycleOwner){
            it?.let{
                Log.d(TAG, "registerObserver1: $it")
                binding.homeButtonTryGet.text = it.message
                Log.d(TAG, it.toString())
                showToast("${it.result}")
            } ?: run {
                showToast("오류...")
            }

            dismissLoadingDialog()
        }

        homeViewModel.signUpUser.observe(viewLifecycleOwner){
            it?.let{
                binding.homeBtnTryPostHttpMethod.text = it.message
                Log.d(TAG, it.toString())
                showToast("${it.result}")
            }?: run {
                showToast("오류...")
            }

            dismissLoadingDialog()
        }

    }
}
