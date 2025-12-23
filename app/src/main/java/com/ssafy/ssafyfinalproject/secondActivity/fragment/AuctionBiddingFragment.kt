package com.ssafy.ssafyfinalproject.secondActivity.fragment

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseFragment
import com.ssafy.ssafyfinalproject.databinding.FragmentAuctionBiddingBinding
import com.ssafy.ssafyfinalproject.secondActivity.viewModel.AuctionViewModel
import com.ssafy.ssafyfinalproject.util.DateTime
import kotlinx.coroutines.launch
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

    private lateinit var userId : String;

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        itemId = arguments?.getInt(ARG_ITEM_ID) ?: -1
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sharedPref = requireActivity().getSharedPreferences("login_pref", Context.MODE_PRIVATE)
        userId = sharedPref.getString("userId", null)!!

        // 서버에서 item 불러오기
        auctionViewModel.getSelectedItem(itemId)

        // Firebase 실시간 가격 구독
        auctionViewModel.observeDetailCurrentPrice(itemId)


        binding.switchAlarm.setOnClickListener(null)

        // 서버에서 현재 알림 상태 가져오기
        auctionViewModel.fetchNotificationStateFromServer(itemId, userId)

        // 알림 상태 감지 → UI 반영
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                auctionViewModel.currentPriceNotificationMap.collect { map ->
                    val isOn = map[itemId] ?: false

                    // 무한 루프 방지: 리스너 잠시 제거
                    binding.switchAlarm.setOnCheckedChangeListener(null)
                    binding.switchAlarm.isChecked = isOn
                    binding.switchAlarm.setOnCheckedChangeListener { _, checked ->
                        auctionViewModel.currentPriceNotificationONOFF(itemId, userId, checked)
                    }
                }
            }
        }


        binding.switchAlarm.setOnCheckedChangeListener {_, isChecked ->
            auctionViewModel.currentPriceNotificationONOFF(itemId, userId, isChecked);
        }

        // UI 업데이트
        auctionViewModel.selectedItem.observe(viewLifecycleOwner) { item ->

            // 이미지
            val imageUrl = "${ApplicationClass.SERVER_URL}images/auction/${item.image}"

            Glide.with(requireContext())
                .load(imageUrl)               // 서버 이미지 URL
                .placeholder(R.drawable.placeholder)
                .error(R.drawable.placeholder)
                .into(binding.ivArtwork)

            // 오버레이 제목
            binding.tvImageTitleOverlay.text = item.title

            // 제일 처음 초기값만 사용
            binding.tvCurrentPrice.text =
                "\u20A9 ${String.format("%,d", item.currentPrice)}"

            // 제목 / 작가
            binding.tvTitle.text = item.title
            binding.tvAuthor.text = item.author

            // 마감 시간
            val dateFormat = SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.getDefault()).apply {
                timeZone = TimeZone.getDefault()      // 사용자가 설정한 시간대
            }

            val deadlineText: String = item.deadline?.let { dateFormat.format(it) } ?: "-"

            binding.tvPriceInfo.text = "입찰 최소 단위: 5,000  ·  마감: $deadlineText"

            // 설명
            binding.tvDescription.text = item.context

            val isOwner = item.registerUserId == userId
            binding.btnPlaceBid.isEnabled = !isOwner
        }

        // 실시간 가격 변동 반영
        auctionViewModel.detailCurrentPrice.observe(viewLifecycleOwner) { price ->
            binding.tvCurrentPrice.text =
                "\u20A9 ${String.format("%,d", price)}"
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

            val selectedItem = auctionViewModel.selectedItem.value
            if (selectedItem?.registerUserId == userId) {
                Toast.makeText(requireContext(), "경매 등록자는 입찰할 수 없습니다.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (bidAmount < 5000L || bidAmount % 1000L != 0L) {
                Toast.makeText(requireContext(), "입찰 금액은 5,000원 이상 1,000원 단위로만 입력 가능합니다.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auctionViewModel.placeBid(itemId, userId, bidAmount)
        }
        // 입찰 상태 코드 관찰
        auctionViewModel.bidStatusCode.observe(viewLifecycleOwner) { code ->
            val statusCode = code ?: return@observe
            when (statusCode) {
                201 -> {
                    Toast.makeText(requireContext(), "입찰 성공!", Toast.LENGTH_SHORT).show()
                    // 최신 Item 정보로 UI 갱신
                    auctionViewModel.selectedItem.value?.let { item ->
                        binding.tvCurrentPrice.text = "\u20A9 ${item.currentPrice}"
                    }
                }
                400 -> Toast.makeText(requireContext(), "cash보다 높은 금액은 입찰이 불가합니다.", Toast.LENGTH_SHORT).show()
                409 -> Toast.makeText(requireContext(), "입찰 금액이 너무 낮습니다.", Toast.LENGTH_SHORT).show()
                406 -> Toast.makeText(requireContext(), "최소 입찰단위 이하힙니다.", Toast.LENGTH_SHORT).show()
                410 -> Toast.makeText(requireContext(), "경매가 종료되었습니다.", Toast.LENGTH_SHORT).show()
                404 -> Toast.makeText(requireContext(), "아이템을 찾을 수 없습니다.", Toast.LENGTH_SHORT).show()
                -1  -> Toast.makeText(requireContext(), "네트워크 오류 발생", Toast.LENGTH_SHORT).show()
                else -> Toast.makeText(requireContext(), "알 수 없는 오류: $statusCode", Toast.LENGTH_SHORT).show()
            }
            auctionViewModel.clearBidStatusCode()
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
