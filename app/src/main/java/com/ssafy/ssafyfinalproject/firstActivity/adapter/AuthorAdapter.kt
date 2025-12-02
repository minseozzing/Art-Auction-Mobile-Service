package com.ssafy.ssafyfinalproject.firstActivity.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.databinding.ListItemAuthorBinding
import com.ssafy.ssafyfinalproject.dto.AuthorRating

class AuthorAdapter(
    private val onClick: (AuthorRating) -> Unit
) : ListAdapter<AuthorRating, AuthorAdapter.AuthorViewHolder>(DIFF_CALLBACK) {

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<AuthorRating>() {
            override fun areItemsTheSame(oldItem: AuthorRating, newItem: AuthorRating): Boolean =
                oldItem.author == newItem.author   // author가 고유 키 역할이면 OK

            override fun areContentsTheSame(oldItem: AuthorRating, newItem: AuthorRating): Boolean =
                oldItem == newItem
        }
    }

    class AuthorViewHolder(
        private val binding: ListItemAuthorBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: AuthorRating, onClick: (AuthorRating) -> Unit) {
            // 작가 이름
            binding.tvAuthorName.text = item.author

            // 평균 평점
            binding.ratingBar.rating = item.avgRating.toFloat()

            // 리뷰 수
            binding.tvReviewCount.text = "(${item.reviewCount})"

            // 작가 이미지 (지금은 기본 아이콘)
            binding.ivAuthor.setImageResource(R.mipmap.ic_launcher_round)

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
