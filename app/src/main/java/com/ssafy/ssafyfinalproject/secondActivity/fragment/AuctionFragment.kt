package com.ssafy.ssafyfinalproject.secondActivity.fragment


import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.room.Transaction
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseFragment
import com.ssafy.ssafyfinalproject.databinding.ActivityMainBinding
import com.ssafy.ssafyfinalproject.databinding.FragmentAuctionBinding
import com.ssafy.ssafyfinalproject.secondActivity.activity.MenuActivity
import com.ssafy.ssafyfinalproject.secondActivity.adapter.AuctionListAdapter
import com.ssafy.ssafyfinalproject.secondActivity.viewModel.AuctionViewModel

class AuctionFragment
    : BaseFragment<FragmentAuctionBinding>(FragmentAuctionBinding::bind, R.layout.fragment_auction) {

    private val auctionViewModel: AuctionViewModel by viewModels()
    private lateinit var menuActivity: MenuActivity

    private lateinit var auctionListAdapter: AuctionListAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        menuActivity = requireActivity() as MenuActivity

        // 1) 어댑터 생성 + 클릭 처리 람다 전달
        auctionListAdapter = AuctionListAdapter { item ->
            // TODO: 아이템 클릭 시 동작 (상세 화면 이동 등)
            // 예: Toast, Log, NavController 사용 등
            // Toast.makeText(menuActivity, item.title, Toast.LENGTH_SHORT).show()
            // itemId 전달해서 Fragment 이동
            val bundle = bundleOf("item_id" to item.itemId)
            findNavController().navigate(
                R.id.action_auctionFragment_to_auctionBiddingFragment,
                bundle
            )
        }

        // 2) 리사이클러뷰 세팅
        binding.auctionRecyclerView.apply {
            adapter = auctionListAdapter
            layoutManager = LinearLayoutManager(menuActivity)
            setHasFixedSize(true)
        }

        // 3) LiveData 관찰
        registerObserve()

        // 4) 서버에서 목록 요청
        auctionViewModel.getItemList()


        binding.fabAddAuction.setOnClickListener {
            findNavController().navigate(
                R.id.action_navigation_auction_to_auction_registration
            )
        }
    }

    private fun registerObserve() {
        auctionViewModel.itemList.observe(viewLifecycleOwner) { list ->
            auctionListAdapter.submitList(list)
        }
    }
}