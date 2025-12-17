package com.ssafy.ssafyfinalproject.secondActivity.fragment


import android.Manifest
import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseFragment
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

        // 어댑터 생성
        auctionListAdapter = AuctionListAdapter { item ->

            val bundle = bundleOf("item_id" to item.itemId)
            findNavController().navigate(
                R.id.action_auctionFragment_to_auctionBiddingFragment,
                bundle
            )
        }

        // 리사이클러뷰 세팅
        binding.auctionRecyclerView.apply {
            adapter = auctionListAdapter
            layoutManager = LinearLayoutManager(menuActivity)
            setHasFixedSize(true)
        }

        // LiveData 관찰
        registerObserve()

        // 서버에서 목록 요청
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