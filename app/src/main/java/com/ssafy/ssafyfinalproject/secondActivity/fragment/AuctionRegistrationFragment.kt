package com.ssafy.ssafyfinalproject.secondActivity.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.View
import androidx.activity.addCallback
import androidx.navigation.fragment.findNavController
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseFragment
import com.ssafy.ssafyfinalproject.databinding.FragmentAuctionBiddingBinding
import com.ssafy.ssafyfinalproject.databinding.FragmentAuctionBiddingBinding.bind
import com.ssafy.ssafyfinalproject.databinding.FragmentAuctionBinding
import com.ssafy.ssafyfinalproject.databinding.FragmentAuctionRegistrationBinding
import com.ssafy.ssafyfinalproject.secondActivity.activity.MenuActivity


class AuctionRegistrationFragment : BaseFragment<FragmentAuctionRegistrationBinding>(
    FragmentAuctionRegistrationBinding::bind,R.layout.fragment_auction_registration) {

    private lateinit var menuActivity: MenuActivity

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        menuActivity = requireContext() as MenuActivity

        binding.btnAuctionRegister.setOnClickListener {
            val title =  binding.etAuctionTitle.text.toString()
            binding.ivAuctionImage
        }
    }
}