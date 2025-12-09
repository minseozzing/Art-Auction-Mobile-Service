package com.ssafy.ssafyfinalproject.secondActivity.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.databinding.ListItemAuthorWorkBinding
import com.ssafy.ssafyfinalproject.dto.Item

class AuthorReviewWorkAdapter :
    ListAdapter<Item, AuthorReviewWorkAdapter.WorkViewHolder>(diffCallback) {

    companion object {
        private val diffCallback = object : DiffUtil.ItemCallback<Item>() {
            override fun areItemsTheSame(oldItem: Item, newItem: Item): Boolean =
                oldItem.itemId == newItem.itemId   // Item의 PK 필드에 맞게 사용

            override fun areContentsTheSame(oldItem: Item, newItem: Item): Boolean =
                oldItem == newItem
        }
    }

    inner class WorkViewHolder(
        private val binding: ListItemAuthorWorkBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Item) = with(binding) {
            // 작품 제목
            tvAuthorWorkTitle.text = item.title

            // 작품 이미지 (경로는 프로젝트에 맞게 수정 가능)
            val imageUrl = "${ApplicationClass.SERVER_URL}images/author/${item.image}"

            Glide.with(ivAuthorWorkImage.context)
                .load(imageUrl)
                .into(ivAuthorWorkImage)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WorkViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ListItemAuthorWorkBinding.inflate(inflater, parent, false)
        return WorkViewHolder(binding)
    }

    override fun onBindViewHolder(holder: WorkViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}
