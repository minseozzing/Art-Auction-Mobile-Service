package com.ssafy.ssafyfinalproject.makeCode.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import com.ssafy.ssafyfinalproject.R

import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.ssafy.ssafyfinalproject.databinding.ItemAuthorBinding
import com.ssafy.ssafyfinalproject.makeCode.dto.home.AuthorRating

class AuthorAdapter(private val onClick: (AuthorRating) -> Unit) :
    ListAdapter<AuthorRating, AuthorAdapter.VH>(AuthorDiff()) {

    class VH(private val binding: ItemAuthorBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: AuthorRating, onClick: (AuthorRating) -> Unit) {
            binding.tvAuthorName.text = item.author
            binding.ratingBar.rating = item.avgRating.toFloat()
            binding.tvReviewCount.text = "(${item.reviewCount})"
            // author 이미지가 없다면 placeholder만 보여주기. (서버에 작가 이미지가 있으면 사용)
//             Glide.with(binding.ivAuthor).load(item.imageUrl).circleCrop().into(binding.ivAuthor)
            binding.root.setOnClickListener { onClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemAuthorBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position), onClick)
    }
}

class AuthorDiff : DiffUtil.ItemCallback<AuthorRating>() {
    override fun areItemsTheSame(oldItem: AuthorRating, newItem: AuthorRating) =
        oldItem.author == newItem.author

    override fun areContentsTheSame(oldItem: AuthorRating, newItem: AuthorRating) =
        oldItem == newItem
}
