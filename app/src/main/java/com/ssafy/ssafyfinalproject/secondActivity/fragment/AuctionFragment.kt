package com.ssafy.ssafyfinalproject.secondActivity.fragment


import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseFragment
import com.ssafy.ssafyfinalproject.databinding.FragmentAuctionBinding

class AuctionFragment : BaseFragment<FragmentAuctionBinding>(FragmentAuctionBinding::bind, R.layout.fragment_auction)
{
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

    }

//    companion object{
//        @JvmStatic
//        fun newInstance(id : Int = -1, actionFlag : Int = -1)
//        {
//            AuctionFragment().apply {
//                arguments = Bundle().apply {
//                    putInt(START_ID, id)
//
//                }
//            }
//        }
//    }
}