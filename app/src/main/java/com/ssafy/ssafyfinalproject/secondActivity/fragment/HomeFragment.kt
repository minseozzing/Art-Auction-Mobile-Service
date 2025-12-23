package com.ssafy.ssafyfinalproject.secondActivity.fragment

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.fragment.app.activityViewModels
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
import com.ssafy.ssafyfinalproject.secondActivity.activity.MenuActivity
import com.ssafy.ssafyfinalproject.secondActivity.adapter.ArtistAdapter
import com.ssafy.ssafyfinalproject.secondActivity.adapter.UnreceivedAdapter
import com.ssafy.ssafyfinalproject.secondActivity.repository.HomeRepository
import com.ssafy.ssafyfinalproject.secondActivity.service.HomeService
import com.ssafy.ssafyfinalproject.secondActivity.viewModel.MyPageViewModel

private const val START_ID = "START_ID"
private const val ACTION_FLAG = "ACTION_FLAG"
private const val TAG = "HomeFragment_싸피"

class HomeFragment :
    BaseFragment<FragmentHomeBinding>(
        FragmentHomeBinding::bind,
        R.layout.fragment_home
    ) {

    private val repo by lazy {
        HomeRepository(ApplicationClass.retrofit.create(HomeService::class.java))
    }
    private val vmFactory by lazy { HomeViewModelFactory(repo) }
    private val viewModel: HomeViewModel by viewModels { vmFactory }

    // Activity scope (방법 3)
    private val myPageViewModel: MyPageViewModel by activityViewModels()

    private lateinit var authorAdapter: ArtistAdapter
    private lateinit var unreceivedAdapter: UnreceivedAdapter

    private lateinit var menuActivity: MenuActivity


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        menuActivity = requireActivity() as MenuActivity

        setupAdapters()
        setupRecyclerViews()
        registerObserve()
        registerUnreceivedRefreshObserve()

        val userId = getUserId() ?: return
        viewModel.loadAll(userId)
    }

    /* =========================
     * Setup
     * ========================= */

    private fun setupAdapters() {
        authorAdapter = ArtistAdapter { artistReview ->
            val bundle = Bundle().apply {
                putString("authorId", artistReview.author)
            }
            findNavController().navigate(
                R.id.action_navigation_home_to_authorReviewFragment,
                bundle
            )
        }

        unreceivedAdapter = UnreceivedAdapter { item ->
            // 필요 시 클릭 처리
        }
    }

    private fun setupRecyclerViews() {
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
    }

    /* =========================
     * Observe
     * ========================= */

    private fun registerObserve() {
        viewModel.authorRatings.observe(viewLifecycleOwner) { list ->
            authorAdapter.submitList(list)
        }

        viewModel.unreceivedItems.observe(viewLifecycleOwner) { list ->
            unreceivedAdapter.submitList(list)
        }

        viewModel.error.observe(viewLifecycleOwner) { err ->
            err?.let {
                // 에러 처리 (토스트/로그 등 필요 시 추가)
            }
        }
    }

    private fun registerUnreceivedRefreshObserve() {
        myPageViewModel.unreceivedChanged.observe(viewLifecycleOwner) {
            val userId = getUserId() ?: return@observe
            Log.d(TAG, "수령 완료 이벤트 수신 → 미수령 목록 갱신")
            viewModel.loadAll(userId)
        }
    }

    /* =========================
     * Util
     * ========================= */


    private fun getUserId(): String? {
        return requireActivity()
            .getSharedPreferences("login_pref", Context.MODE_PRIVATE)
            .getString("userId", null)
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
