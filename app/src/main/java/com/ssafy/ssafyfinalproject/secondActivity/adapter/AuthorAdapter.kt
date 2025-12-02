package com.ssafy.ssafyfinalproject.secondActivity.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.databinding.ListItemAuthorBinding
import com.ssafy.ssafyfinalproject.firstActivity.dto.ArtistReview


class AuthorAdapter(
    private val onClick: (ArtistReview) -> Unit
) : ListAdapter<ArtistReview, AuthorAdapter.AuthorViewHolder>(AuthorDiffCallback()) {

    class AuthorViewHolder(
        private val binding: ListItemAuthorBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ArtistReview, onClick: (ArtistReview) -> Unit) {
            // 작가 이름
            binding.tvAuthorName.text = item.author

            // 평균 평점
            binding.ratingBar.rating = item.avgStrRating

            // 리뷰 수
            binding.tvReviewCount.text = "(${item.itemReviewList?.size})"

            val imageUrl = ApplicationClass.SERVER_URL+"images/artist/"+item.author+".png"
            // 작가 이미지 (지금은 기본 아이콘)
            Glide.with(binding.ivAuthor.context)
                .load(imageUrl)
                .placeholder(R.drawable.placeholder)   // 로딩 중 표시할 이미지 (선택)
                .error(R.drawable.error)           // 실패 시 표시할 이미지 (선택)
                .into(binding.ivAuthor)

            binding.root.setOnClickListener { onClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AuthorViewHolder {
        val binding = ListItemAuthorBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AuthorViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AuthorViewHolder, position: Int) {
        holder.bind(getItem(position), onClick)
    }
}

class AuthorDiffCallback : DiffUtil.ItemCallback<ArtistReview>() {
    override fun areItemsTheSame(oldItem: ArtistReview, newItem: ArtistReview): Boolean =
        oldItem.author == newItem.author     // 작가 이름이 고유하면 OK (아니면 id 필드 생기면 그걸로)

    override fun areContentsTheSame(oldItem: ArtistReview, newItem: ArtistReview): Boolean =
        oldItem == newItem
}
