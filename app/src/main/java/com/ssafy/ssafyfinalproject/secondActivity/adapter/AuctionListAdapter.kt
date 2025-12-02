package com.ssafy.ssafyfinalproject.secondActivity.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.ssafy.ssafyfinalproject.databinding.ListItemAuctionBinding
import com.ssafy.ssafyfinalproject.dto.Item
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class AuctionListAdapter(
    private val onClick: (Item) -> Unit
) : ListAdapter<Item, AuctionListAdapter.ItemViewHolder>(diffCallback) {

    companion object {
        private val diffCallback = object : DiffUtil.ItemCallback<Item>() {
            override fun areItemsTheSame(oldItem: Item, newItem: Item): Boolean =
                oldItem.itemId == newItem.itemId

            override fun areContentsTheSame(oldItem: Item, newItem: Item): Boolean =
                oldItem == newItem
        }

        // 단말 언어 + 단말(사용자) 타임존 기준 포맷터
        private val deadlineFormatter =
            SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.getDefault()).apply {
                timeZone = TimeZone.getDefault()
            }
    }

    inner class ItemViewHolder(
        private val binding: ListItemAuctionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        @SuppressLint("SetTextI18n")
        fun bind(item: Item) {
            // 제목
            binding.auctionItemTitle.text = item.title

            // 숫자 포맷 (단말 로케일 기준)
            val numberFormatter = NumberFormat.getNumberInstance(Locale.getDefault())

            // 현재 가격 / 시작 가격
            binding.auctionItemCurrentPrice.text =
                numberFormatter.format(item.currentPrice)

            binding.auctionItemStartPrice.text =
                numberFormatter.format(item.startPrice)

            // 마감 시간: Date -> 단말 시간대 기준 문자열
            val deadlineText = deadlineFormatter.format(item.deadline)
            binding.auctionItemDeadlineTime.text = "마감 시간 : $deadlineText"

            // 이미지
            Glide.with(binding.root)
                .load(item.image)          // 필요하면 baseUrl + item.image 로 변경
                .into(binding.auctionItemImage)

            // 클릭 콜백
            binding.root.setOnClickListener { onClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ListItemAuctionBinding.inflate(inflater, parent, false)
        return ItemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}
