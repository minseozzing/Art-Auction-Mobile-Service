package com.ssafy.ssafyfinalproject.secondActivity.fragment


import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseFragment
import com.ssafy.ssafyfinalproject.databinding.ActivityMainBinding
import com.ssafy.ssafyfinalproject.databinding.FragmentAuctionBinding
import com.ssafy.ssafyfinalproject.secondActivity.activity.MenuActivity
import com.ssafy.ssafyfinalproject.secondActivity.adapter.AuctionListAdapter
import com.ssafy.ssafyfinalproject.secondActivity.viewModel.AuctionViewModel

class AuctionFragment : BaseFragment<FragmentAuctionBinding>(FragmentAuctionBinding::bind, R.layout.fragment_auction)
{
    private val auctionViewModel: AuctionViewModel by viewModels()
    private lateinit var menuActivity: MenuActivity

    private lateinit var auctionListAdapter: AuctionListAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        menuActivity = requireContext() as MenuActivity

        binding.auctionRecyclerView.apply {
            adapter = auctionListAdapter
            layoutManager = LinearLayoutManager(menuActivity)
            setHasFixedSize(true)
        }

        registerObserve()

        auctionViewModel.getItemList()
    }

    fun registerObserve(){
        auctionViewModel.itemList.observe(viewLifecycleOwner){
            auctionListAdapter.submitList(it)
        }
    }
}