package com.ssafy.ssafyfinalproject.secondActivity.fragment

import com.ssafy.ssafyfinalproject.secondActivity.adapter.UnreceivedAdapter
import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseFragment
import com.ssafy.ssafyfinalproject.databinding.FragmentHomeBinding
import com.ssafy.ssafyfinalproject.firstActivity.fragment.LoginFragment
import com.ssafy.ssafyfinalproject.makeCode.viewModel.HomeViewModel
import com.ssafy.ssafyfinalproject.secondActivity.adapter.AuthorAdapter
import com.ssafy.ssafyfinalproject.secondActivity.repository.HomeRepository
import com.ssafy.ssafyfinalproject.secondActivity.service.HomeService
import com.ssafy.ssafyfinalproject.makeCode.viewModel.HomeViewModelFactory

private const val START_ID = "START_ID"
private const val ACTION_FLAG = "ACTION_FLAG"

class HomeFragment: BaseFragment<FragmentHomeBinding>(FragmentHomeBinding::bind, R.layout.fragment_home) {



    private val repo by lazy { HomeRepository(ApplicationClass.retrofit.create(HomeService::class.java)) }
    private val vmFactory by lazy { HomeViewModelFactory(repo) }
    private val viewModel: HomeViewModel by viewModels { vmFactory }

    private val authorAdapter by lazy { AuthorAdapter { /* 클릭 처리 */ } }
    private val unreceivedAdapter by lazy { UnreceivedAdapter { /* 클릭 처리 */ } }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // RecyclerView 설정
        binding.rvAuthors.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = authorAdapter
            setHasFixedSize(true)
        }
        binding.rvUnreceived.apply {
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = unreceivedAdapter
            setHasFixedSize(true)
        }

        // observe LiveData
        viewModel.authorRatings.observe(viewLifecycleOwner) { list ->
            authorAdapter.submitList(list)
        }
        viewModel.unreceivedItems.observe(viewLifecycleOwner) { list ->
            unreceivedAdapter.submitList(list)
        }
        viewModel.error.observe(viewLifecycleOwner) { err ->
            err?.let { /* 토스트/로그 등 처리 */ }
        }

        // 사용자 id(예: 현재 로그인된 사용자) - 실제론 ViewModel이나 SharedPref에서 가져오기
        val currentUserId = "user01"
        viewModel.loadAll(currentUserId)
    }
    companion object {
        @JvmStatic
        fun newInstance(id: Int = -1, actionFlag: Int = -1) =
            LoginFragment().apply {
                arguments = Bundle().apply {
                    putInt(START_ID, id)
                    putInt(ACTION_FLAG, actionFlag)
                }
            }
    }
}