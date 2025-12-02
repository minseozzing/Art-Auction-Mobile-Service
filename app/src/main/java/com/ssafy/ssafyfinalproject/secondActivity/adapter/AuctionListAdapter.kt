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
import java.util.Locale

class AuctionListAdapter(
    private val onClick: (Item) -> Unit
) : ListAdapter<Item, AuctionListAdapter.ItemViewHolder>(diffCallback) {
    companion object {
        private val diffCallback = object : DiffUtil.ItemCallback<Item>() {
            override fun areItemsTheSame(oldItem: Item, newItem: Item): Boolean {
                return oldItem.itemId == newItem.itemId
            }

            override fun areContentsTheSame(oldItem: Item, newItem: Item): Boolean {
                return oldItem == newItem
            }
        }
    }

    inner class ItemViewHolder(
        private val binding: ListItemAuctionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        @SuppressLint("SetTextI18n")
        fun bind(item: Item) {
            // 타이틀
            binding.auctionItemTitle.text = item.title

            // 통화 포맷
            val formatter = NumberFormat.getNumberInstance(Locale.getDefault())

            // 현재 가격
            binding.auctionItemCurrentPrice.text = formatter.format(item.currentPrice)

            // 시작 가격
            binding.auctionItemStartPrice.text = formatter.format(item.startPrice)

            // 마감 시간
            binding.auctionItemDeadlineTime.text = "마감 시간 : ${item.deadLine}"

            Glide.with(binding.root)
                 .load(item.image)
                 .into(binding.auctionItemImage)

            binding.root.setOnClickListener {
                onClick(item)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ListItemAuctionBinding.inflate(inflater, parent, false)
        return ItemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item)
    }
}
