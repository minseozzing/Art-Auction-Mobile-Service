package com.ssafy.ssafyfinalproject.secondActivity.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.View
import androidx.activity.addCallback
import androidx.navigation.fragment.findNavController
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.secondActivity.activity.MenuActivity


class AuctionRegistrationFragment : Fragment(R.layout.fragment_auction_registration) {

    private lateinit var menuActivity: MenuActivity

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        menuActivity = requireContext() as MenuActivity

        // 이 Fragment에서만 뒤로 버튼 동작 커스텀
        menuActivity.onBackPressedDispatcher.addCallback(
            viewLifecycleOwner
        ) {
            findNavController().popBackStack()
        }
    }
}