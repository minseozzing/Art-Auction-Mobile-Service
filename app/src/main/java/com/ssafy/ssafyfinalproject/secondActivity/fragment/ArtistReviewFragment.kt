package com.ssafy.ssafyfinalproject.secondActivity.fragment

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseFragment
import com.ssafy.ssafyfinalproject.databinding.FragmentArtistReviewBinding
import com.ssafy.ssafyfinalproject.firstActivity.dto.ArtistReview
import com.ssafy.ssafyfinalproject.secondActivity.adapter.ArtistReviewAdapter
import com.ssafy.ssafyfinalproject.secondActivity.adapter.ArtistReviewWorkAdapter
import com.ssafy.ssafyfinalproject.secondActivity.viewModel.ArtistReviewViewModel

class ArtistReviewFragment :
    BaseFragment<FragmentArtistReviewBinding>(
        FragmentArtistReviewBinding::bind,
        R.layout.fragment_artist_review
    ) {

    private lateinit var workAdapter: ArtistReviewWorkAdapter
    private lateinit var reviewAdapter: ArtistReviewAdapter

    private val viewModel: ArtistReviewViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        val authorName = arguments?.getString("authorId") ?: return

        // 어댑터 생성
        workAdapter = ArtistReviewWorkAdapter()
        reviewAdapter = ArtistReviewAdapter()

        // RecyclerView 연결 + 레이아웃 매니저 설정
        binding.rvAuthorWorkList.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = workAdapter
            setHasFixedSize(true)
        }

        binding.rvAuthorReviewList.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = reviewAdapter
            setHasFixedSize(true)
        }

        // ViewModel observe
        observeViewModel()

        // 데이터 로드 (authorId 기준으로 작가 상세 불러오기)
        viewModel.getArtistList(authorName)
    }

    private fun observeViewModel() {
        viewModel.artistReviewList.observe(viewLifecycleOwner) { artistReview ->
            artistReview?.let { bindArtistReview(artistReview) }
        }
    }

    private fun bindArtistReview(artistReview: ArtistReview) {
        binding.tvAuthorName.text = artistReview.author
        binding.rbAuthorAverageRating.rating = artistReview.avgStrRating
        binding.tvAuthorAverageRatingValue.text =
            "${artistReview.avgStrRating} / 5.0"

        val profileUrl =
            "${ApplicationClass.SERVER_URL}images/artist/${artistReview.authorImage}"

        Glide.with(binding.ivAuthorProfile.context)
            .load(profileUrl)
            .placeholder(R.drawable.placeholder)   // 로딩 중
            .error(R.drawable.error)               // 실패 시
            .into(binding.ivAuthorProfile)


        workAdapter.submitList(artistReview.itemList)
        reviewAdapter.submitList(artistReview.itemReviewList)
    }
}
