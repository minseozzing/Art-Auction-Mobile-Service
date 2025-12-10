package com.ssafy.ssafyfinalproject.secondActivity.fragment

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseFragment
import com.ssafy.ssafyfinalproject.databinding.FragmentHomeBinding
import com.ssafy.ssafyfinalproject.firstActivity.fragment.LoginFragment
import com.ssafy.ssafyfinalproject.makeCode.viewModel.HomeViewModel
import com.ssafy.ssafyfinalproject.makeCode.viewModel.HomeViewModelFactory
import com.ssafy.ssafyfinalproject.secondActivity.adapter.ArtistAdapter
import com.ssafy.ssafyfinalproject.secondActivity.adapter.UnreceivedAdapter
import com.ssafy.ssafyfinalproject.secondActivity.repository.HomeRepository
import com.ssafy.ssafyfinalproject.secondActivity.service.HomeService

private const val START_ID = "START_ID"
private const val ACTION_FLAG = "ACTION_FLAG"

class HomeFragment :
    BaseFragment<FragmentHomeBinding>(FragmentHomeBinding::bind, R.layout.fragment_home) {

    private val repo by lazy {
        HomeRepository(ApplicationClass.retrofit.create(HomeService::class.java))
    }
    private val vmFactory by lazy { HomeViewModelFactory(repo) }
    private val viewModel: HomeViewModel by viewModels { vmFactory }

    // by lazy 대신 lateinit
    private lateinit var authorAdapter: ArtistAdapter
    private lateinit var unreceivedAdapter: UnreceivedAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 어댑터 생성 + 클릭 시 다른 Fragment 로 이동
        authorAdapter = ArtistAdapter { artistReview ->
            // artistReview 안에 있는 id 필드 이름에 맞게 수정 (예: authorId)
            val bundle = Bundle().apply {
                putString("authorId", artistReview.author)
            }
            findNavController().navigate(
                R.id.action_navigation_home_to_authorReviewFragment,
                bundle
            )
        }

        unreceivedAdapter = UnreceivedAdapter { item ->
            // 필요하면 여기서도 이동 처리
        }

        // RecyclerView 설정
        binding.rvAuthors.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = authorAdapter
            setHasFixedSize(true)
        }

        binding.rvUnreceived.apply {
            layoutManager =
                LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = unreceivedAdapter
            setHasFixedSize(true)
        }

        // LiveData observe
        viewModel.authorRatings.observe(viewLifecycleOwner) { list ->
            authorAdapter.submitList(list)
        }
        viewModel.unreceivedItems.observe(viewLifecycleOwner) { list ->
            unreceivedAdapter.submitList(list)
        }
        viewModel.error.observe(viewLifecycleOwner) { err ->
            err?.let {
                // 에러 처리 (토스트, 로그 등)
            }
        }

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
