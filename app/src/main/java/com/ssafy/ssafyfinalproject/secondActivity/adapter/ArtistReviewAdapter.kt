package com.ssafy.ssafyfinalproject.secondActivity.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ssafy.ssafyfinalproject.databinding.ListItemArtistReviewBinding
import com.ssafy.ssafyfinalproject.dto.ItemReview

class ArtistReviewAdapter() : ListAdapter<ItemReview, ArtistReviewAdapter.ReviewViewHolder>(diffCallback) {

    companion object {
        private val diffCallback = object : DiffUtil.ItemCallback<ItemReview>() {
            override fun areItemsTheSame(oldItem: ItemReview, newItem: ItemReview): Boolean =
                oldItem.itemId == newItem.itemId    // PK 필드에 맞게 수정

            override fun areContentsTheSame(oldItem: ItemReview, newItem: ItemReview): Boolean =
                oldItem == newItem
        }
    }

    inner class ReviewViewHolder(
        private val binding: ListItemArtistReviewBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ItemReview) = with(binding) {
            // ItemReview 실제 필드명에 맞게 수정해서 사용

            tvAuthorReviewNickname.text = item.nickname?.takeIf { it.isNotBlank() } ?: item.userId
            rbAuthorReviewRating.rating = item.starRating.toFloat()      // 예: rating: Float
            tvAuthorReviewContent.text = item.review      // 예: comment: String
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReviewViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ListItemArtistReviewBinding.inflate(inflater, parent, false)
        return ReviewViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReviewViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}
