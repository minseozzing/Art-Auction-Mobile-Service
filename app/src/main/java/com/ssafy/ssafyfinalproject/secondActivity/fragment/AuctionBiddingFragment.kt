package com.ssafy.ssafyfinalproject.secondActivity.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseFragment
import com.ssafy.ssafyfinalproject.databinding.FragmentAuctionBiddingBinding
import com.ssafy.ssafyfinalproject.secondActivity.viewModel.AuctionViewModel
import com.ssafy.ssafyfinalproject.util.DateTime
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone


class AuctionBiddingFragment :
    BaseFragment<FragmentAuctionBiddingBinding>(
        FragmentAuctionBiddingBinding::bind,
        R.layout.fragment_auction_bidding
    ) {

    private val auctionViewModel: AuctionViewModel by viewModels()

    private var itemId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        itemId = arguments?.getInt(ARG_ITEM_ID) ?: -1
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1) 서버에서 item 불러오기
        auctionViewModel.getSelectedItem(itemId)

        // 2) LiveData observe 로 UI 업데이트
        auctionViewModel.selectedItem.observe(viewLifecycleOwner) { item ->

            // =======================
            // ⬇ 1) 이미지
            // =======================
            val imageUrl = ApplicationClass.SERVER_URL+"images/items/"+item.image

            Glide.with(requireContext())
                .load(imageUrl)               // 서버 이미지 URL
                .placeholder(R.drawable.placeholder)
                .error(R.drawable.placeholder)
                .into(binding.ivArtwork)

            // 오버레이 제목
            binding.tvImageTitleOverlay.text = item.title


            // =======================
            // ⬇ 2) 제목 / 작가
            // =======================
            binding.tvTitle.text = item.title
            binding.tvAuthor.text = item.author


            // =======================
            // ⬇ 3) 현재 가격
            // =======================
            binding.tvCurrentPrice.text = "₩ ${String.format("%,d", item.currentPrice)}"


            // =======================
            // ⬇ 4) 마감 시간
            // 서버에서 "2025-12-03T12:40:00Z" 이런 형식이라 가정
            // =======================
            // deadline 포맷팅 (null 안전 처리)
            // 날짜 포맷터: "yyyy.MM.dd HH:mm", 단말 설정 시간대 사용
            val dateFormat = SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.getDefault()).apply {
                timeZone = TimeZone.getDefault()      // 사용자가 설정한 시간대
            }
            val deadlineText = item.deadline.let { date ->
                dateFormat.format(date)
            }
            binding.tvPriceInfo.text = "입찰 최소 단위: ₩5,000  ·  마감: $deadlineText"


            // =======================
            // ⬇ 5) 설명
            // =======================
            binding.tvDescription.text = item.context
        }
    }





    companion object {
        private const val ARG_ITEM_ID = "item_id"

        fun newInstance(itemId: Int): AuctionBiddingFragment {
            return AuctionBiddingFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_ITEM_ID, itemId)
                }
            }
        }
    }
}

