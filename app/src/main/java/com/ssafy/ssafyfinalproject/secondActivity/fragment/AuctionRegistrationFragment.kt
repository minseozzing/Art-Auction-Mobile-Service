package com.ssafy.ssafyfinalproject.secondActivity.fragment

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.View
import androidx.activity.addCallback
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseFragment
import com.ssafy.ssafyfinalproject.databinding.FragmentAuctionBiddingBinding
import com.ssafy.ssafyfinalproject.databinding.FragmentAuctionBiddingBinding.bind
import com.ssafy.ssafyfinalproject.databinding.FragmentAuctionBinding
import com.ssafy.ssafyfinalproject.databinding.FragmentAuctionRegistrationBinding
import com.ssafy.ssafyfinalproject.dto.Item
import com.ssafy.ssafyfinalproject.secondActivity.activity.MenuActivity
import com.ssafy.ssafyfinalproject.secondActivity.viewModel.AuctionViewModel
import kotlin.getValue


private const val TAG = "AuctionRegistrationFrag_싸피ㅅ"
class AuctionRegistrationFragment : BaseFragment<FragmentAuctionRegistrationBinding>(
    FragmentAuctionRegistrationBinding::bind,R.layout.fragment_auction_registration) {

    private lateinit var menuActivity: MenuActivity

    private val auctionViewModel: AuctionViewModel by viewModels()
//    private var selectedImageUri: Uri? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        menuActivity = requireContext() as MenuActivity

        binding.btnAuctionRegister.setOnClickListener {

//            TODO:: 등록 버튼을 누를 경우 갤러리에 대한 접근 권한 요청을 한다.
//            TODO:: ContentProvider로 갤러리에서 이미지 가져올 수 있도록 지정한다.
            val image = "item01.png"

            val title =  binding.etAuctionTitle.text.toString()
            val author = binding.etAuctionAuthor.text.toString()
            val startPrice = binding.etAuctionStartPrice.text.toString().toLong()
            val context = binding.etAuctionDescription.text.toString()

            val item = Item(image = image, title = title, author = author, startPrice = startPrice, context = context)

            Log.d(TAG, "AuctionRegistration item : ${item}")

            auctionViewModel.postItem(item)
        }
    }
}