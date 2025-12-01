package com.ssafy.ssafyfinalproject.secondActivity.adapter

import android.annotation.SuppressLint
import android.os.Build
import android.widget.ListAdapter
import androidx.annotation.RequiresApi
import androidx.recyclerview.widget.RecyclerView
import com.ssafy.ssafyfinalproject.databinding.ListItemAuctionBinding
import com.ssafy.ssafyfinalproject.firstActivity.dto.Item
import com.ssafy.ssafyfinalproject.firstActivity.util.DateTime
import java.text.NumberFormat
import java.time.LocalDateTime
import java.util.Locale
class AuctionListAdapter(
    private val onClick: (Item)-> Unit
) : ListAdapter<Item, AuctionListAdapter.ItemViewHolder>()
{
    inner class ItemViewHolder(
        private val binding : ListItemAuctionBinding
    ) : RecyclerView.ViewHolder(binding.root){

        @SuppressLint("SetTextI18n")
        fun binding(item : Item)
        {
            // 타이틀
            binding.auctionItemTitle.text = item.title

            // 사용자의 통화 기준으로 돈에 , 붙게 수정
            val formatter = NumberFormat.getNumberInstance(Locale.getDefault())

            // 현재 가격
            binding.auctionItemCurrentPrice.text = formatter.format(item.currentPrice)

            // 시작 가격
            binding.auctionItemStartPrice.text = formatter.format(item.startPrice)

            binding.auctionItemDeadlineTime.text = "마감 시간 : " + item.deadLine

            Glide

            binding.auctionItemImage.
        }
    }
}