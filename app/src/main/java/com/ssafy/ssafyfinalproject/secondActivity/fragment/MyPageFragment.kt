package com.ssafy.ssafyfinalproject.secondActivity.fragment

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseFragment
import com.ssafy.ssafyfinalproject.databinding.FragmentMyPageBinding
import com.ssafy.ssafyfinalproject.secondActivity.activity.MenuActivity
import com.ssafy.ssafyfinalproject.secondActivity.adapter.RegistItemAdapter
import com.ssafy.ssafyfinalproject.secondActivity.adapter.SuccessfulBidAdapter
import com.ssafy.ssafyfinalproject.secondActivity.viewModel.MyPageViewModel

class MyPageFragment : BaseFragment<FragmentMyPageBinding>(FragmentMyPageBinding::bind, R.layout.fragment_my_page) {

    private lateinit var menuActivity: MenuActivity
    private lateinit var viewModel: MyPageViewModel

    private val successfulAdapter by lazy { SuccessfulBidAdapter(baseImageUrl = "${ApplicationClass.SERVER_URL}images/auction/") }
    private val registAdapter by lazy { RegistItemAdapter(baseImageUrl = "${ApplicationClass.SERVER_URL}images/auction/") }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        menuActivity = requireActivity() as MenuActivity

        viewModel = ViewModelProvider(this).get(MyPageViewModel::class.java)

        initRecyclerViews()
        observeViewModel()

        val sharedPref = requireActivity().getSharedPreferences("login_pref", Context.MODE_PRIVATE)
        val userId = sharedPref.getString("userId", null)

        // userId가 존재하면 요청 실행
        if (userId != null) {
            viewModel.fetchMyInfo(userId)
        } else {
            // 저장된 userId 없을 경우 — 필요하면 토스트나 로그
            Log.e("MyPageFragment", "userId not found in SharedPreferences")
        }
    }

    private fun initRecyclerViews() {
        // 낙찰내역 - 가로 스크롤
        binding.rvBidList.apply {
            adapter = successfulAdapter
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            setHasFixedSize(true)
        }

        // 출품내역 - 가로 스크롤
        binding.rvSellList.apply {
            adapter = registAdapter
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            setHasFixedSize(true)
        }

        // (옵션) 아이템 클릭 처리
        successfulAdapter.onItemClick = { item ->
            // 클릭 시 행동: 예) 상세 화면으로 이동
        }
        registAdapter.onItemClick = { item ->
            // 클릭 시 행동
        }
    }

    private fun observeViewModel() {
        viewModel.myInfo.observe(viewLifecycleOwner) { info ->
            if (info == null) return@observe
            binding.tvName.text = info.nickname ?: "-"
            binding.tvRank.text = "등급: ${info.rank ?: "-"}"
            binding.tvCash.text = "보유 캐시: ${info.cash?.let { String.format("%,d원", it) } ?: "0원"}"

            // 프로필 이미지
            val profileUrl = info.image?.let { "http://your.server/images/${it}" }
            if (!profileUrl.isNullOrBlank()) {
                Glide.with(binding.root).load(profileUrl).centerCrop().into(binding.ivProfile)
            } else {
                binding.ivProfile.setImageResource(R.drawable.error)
            }
        }

        viewModel.successfulList.observe(viewLifecycleOwner) { list ->
            successfulAdapter.submitList(list)
        }

        viewModel.registList.observe(viewLifecycleOwner) { list ->
            registAdapter.submitList(list)
        }

        viewModel.error.observe(viewLifecycleOwner) { err ->
            err?.let {
                showToast("내 정보 로드 실패: $it")
            }
        }
    }
}
