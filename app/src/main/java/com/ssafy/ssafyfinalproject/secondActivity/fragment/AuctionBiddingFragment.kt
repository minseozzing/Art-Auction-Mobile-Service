package com.ssafy.ssafyfinalproject.secondActivity.fragment

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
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
            val imageUrl = "${ApplicationClass.SERVER_URL}images/auction/${item.image}"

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
                if (date != null) {
                    dateFormat.format(date)
                }
            }
            binding.tvPriceInfo.text = "입찰 최소 단위: ₩5,000  ·  마감: $deadlineText"


            // =======================
            // ⬇ 5) 설명
            // =======================
            binding.tvDescription.text = item.context


        }

        binding.btnPlaceBid.setOnClickListener {
            val bidText = binding.etBidAmount.text.toString().trim()
            if (bidText.isEmpty()) {
                Toast.makeText(requireContext(), "입찰 금액을 입력해주세요", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val bidAmount = try {
                bidText.toLong()
            } catch (e: NumberFormatException) {
                Toast.makeText(requireContext(), "유효한 금액을 입력해주세요", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val itemId = auctionViewModel.selectedItem.value?.itemId ?: run {
                Toast.makeText(requireContext(), "아이템 정보를 불러오지 못했습니다", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val sharedPref = requireActivity().getSharedPreferences("login_pref", Context.MODE_PRIVATE)
            val savedUserId = sharedPref.getString("userId", null)
            val userId = savedUserId ?: run {
                Toast.makeText(requireContext(), "로그인 정보가 없습니다", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }


            auctionViewModel.placeBid(itemId, userId, bidAmount)
        }
        // 입찰 상태 코드 관찰
        auctionViewModel.bidStatusCode.observe(viewLifecycleOwner) { code ->
            when (code) {
                201 -> {
                    Toast.makeText(requireContext(), "입찰 성공!", Toast.LENGTH_SHORT).show()
                    // 최신 Item 정보로 UI 갱신
                    auctionViewModel.selectedItem.value?.let { item ->
                        binding.tvCurrentPrice.text = "₩ ${item.currentPrice}"
                    }
                }
                400 -> Toast.makeText(requireContext(), "cash보다 높은 금액은 입찰이 불가합니다.", Toast.LENGTH_SHORT).show()
                409 -> Toast.makeText(requireContext(), "입찰 금액이 너무 낮습니다.", Toast.LENGTH_SHORT).show()
                410 -> Toast.makeText(requireContext(), "경매가 종료되었습니다.", Toast.LENGTH_SHORT).show()
                404 -> Toast.makeText(requireContext(), "아이템을 찾을 수 없습니다.", Toast.LENGTH_SHORT).show()
                -1  -> Toast.makeText(requireContext(), "네트워크 오류 발생", Toast.LENGTH_SHORT).show()
                else -> Toast.makeText(requireContext(), "알 수 없는 오류: $code", Toast.LENGTH_SHORT).show()
            }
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

