package com.ssafy.ssafyfinalproject.secondActivity.fragment

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.baseCode.base.BaseFragment
import com.ssafy.ssafyfinalproject.databinding.FragmentAuthorReviewBinding
import com.ssafy.ssafyfinalproject.firstActivity.dto.ArtistReview
import com.ssafy.ssafyfinalproject.secondActivity.adapter.AuthorReviewAdapter
import com.ssafy.ssafyfinalproject.secondActivity.adapter.AuthorReviewWorkAdapter
import com.ssafy.ssafyfinalproject.secondActivity.viewModel.AuthorReviewViewModel

class AuthorReviewFragment :
    BaseFragment<FragmentAuthorReviewBinding>(
        FragmentAuthorReviewBinding::bind,
        R.layout.fragment_author_review
    ) {

    private lateinit var workAdapter: AuthorReviewWorkAdapter
    private lateinit var reviewAdapter: AuthorReviewAdapter

    private val viewModel: AuthorReviewViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        val authorName = arguments?.getString("authorId") ?: return

        // 어댑터 생성
        workAdapter = AuthorReviewWorkAdapter()
        reviewAdapter = AuthorReviewAdapter(
            onEdit = { review ->
                // TODO: 리뷰 수정 다이얼로그 띄우기
                // showEditDialog(review)
            },
            onDelete = { review ->
                // TODO: 리뷰 삭제 확인 다이얼로그 띄우기
                // showDeleteDialog(review)
            }
        )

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
        //viewModel.loadAuthorReview(authorName)
    }

    private fun observeViewModel() {
//        viewModel.artistReview.observe(viewLifecycleOwner) { artistReview ->
//            artistReview?.let { bindArtistReview(it) }
//        }
//
//        viewModel.error.observe(viewLifecycleOwner) { msg ->
//            // 필요하면 토스트나 로그 처리
//            // showToast(msg)
//        }
    }

    private fun bindArtistReview(artistReview: ArtistReview) {
        // 헤더 영역
        binding.tvAuthorName.text = artistReview.author
        binding.rbAuthorAverageRating.rating = artistReview.avgStrRating
        binding.tvAuthorAverageRatingValue.text =
            "${artistReview.avgStrRating} / 5.0"

        val profileUrl =
            "${ApplicationClass.SERVER_URL}images/author/${artistReview.authorImage}"

        Glide.with(binding.ivAuthorProfile.context)
            .load(profileUrl)
            .into(binding.ivAuthorProfile)

        // 리스트
        workAdapter.submitList(artistReview.itemList)
        reviewAdapter.submitList(artistReview.itemReviewList)
    }
}
