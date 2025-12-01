package com.ssafy.ssafyfinalproject.baseCode.ui.myPage

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.fragment.app.viewModels
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseFragment
import com.ssafy.ssafyfinalproject.databinding.ExampleFragmentMyPageBinding

private const val TAG = "MyPageFragment"
class ExampleMyPageFragment :
    BaseFragment<ExampleFragmentMyPageBinding>(ExampleFragmentMyPageBinding::bind, R.layout.example_fragment_my_page) {

    private val myPageViewModel: ExampleMyPageViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        registerObserver()

//        binding.buttonChangeCounterText.setOnClickListener {
//            myPageViewModel.increaseCount()
//        }
    }

    private fun registerObserver() {
        myPageViewModel.count.observe(viewLifecycleOwner) {
            Log.d(TAG, "registerObserver: $it")
//            binding.textViewCounter.text = resources.getString(R.string.my_page_tv_counter, it)
        }
    }
}
