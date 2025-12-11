package com.ssafy.ssafyfinalproject.secondActivity.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.databinding.ListItemArtistWorkBinding
import com.ssafy.ssafyfinalproject.dto.Item

class ArtistReviewWorkAdapter :
    ListAdapter<Item, ArtistReviewWorkAdapter.WorkViewHolder>(diffCallback) {

    companion object {
        private val diffCallback = object : DiffUtil.ItemCallback<Item>() {
            override fun areItemsTheSame(oldItem: Item, newItem: Item): Boolean =
                oldItem.itemId == newItem.itemId   // Item의 PK 필드에 맞게 사용

            override fun areContentsTheSame(oldItem: Item, newItem: Item): Boolean =
                oldItem == newItem
        }
    }

    inner class WorkViewHolder(
        private val binding: ListItemArtistWorkBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Item) = with(binding) {
            // 작품 제목
            tvAuthorWorkTitle.text = item.title

            // 작품 이미지
            val imageUrl = "${ApplicationClass.SERVER_URL}images/auction/${item.image}"

            Glide.with(binding.ivAuthorWorkImage.context)
                .load(imageUrl)
                .placeholder(R.drawable.placeholder)   // 로딩 중 표시할 이미지
                .error(R.drawable.error)               // 실패 시 표시할 이미지
                .into(binding.ivAuthorWorkImage)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WorkViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ListItemArtistWorkBinding.inflate(inflater, parent, false)
        return WorkViewHolder(binding)
    }

    override fun onBindViewHolder(holder: WorkViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}
