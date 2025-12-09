package com.ssafy.ssafyfinalproject.secondActivity.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ssafy.ssafyfinalproject.databinding.ListItemAuthorReviewBinding
import com.ssafy.ssafyfinalproject.dto.ItemReview

class AuthorReviewAdapter(
    private val onEdit: (ItemReview) -> Unit,
    private val onDelete: (ItemReview) -> Unit
) : ListAdapter<ItemReview, AuthorReviewAdapter.ReviewViewHolder>(diffCallback) {

    companion object {
        private val diffCallback = object : DiffUtil.ItemCallback<ItemReview>() {
            override fun areItemsTheSame(oldItem: ItemReview, newItem: ItemReview): Boolean =
                oldItem.itemId == newItem.itemId    // PK 필드에 맞게 수정

            override fun areContentsTheSame(oldItem: ItemReview, newItem: ItemReview): Boolean =
                oldItem == newItem
        }
    }

    inner class ReviewViewHolder(
        private val binding: ListItemAuthorReviewBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ItemReview) = with(binding) {
            // ItemReview 실제 필드명에 맞게 수정해서 사용
            rbAuthorReviewRating.rating = item.starRating.toFloat()      // 예: rating: Float
            tvAuthorReviewContent.text = item.review      // 예: comment: String


            tvReviewEdit.setOnClickListener { onEdit(item) }
            tvReviewDelete.setOnClickListener { onDelete(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReviewViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ListItemAuthorReviewBinding.inflate(inflater, parent, false)
        return ReviewViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReviewViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}
