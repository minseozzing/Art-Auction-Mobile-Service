package com.ssafy.ssafyfinalproject.secondActivity.adapter

import android.annotation.SuppressLint
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.databinding.ListItemAuctionBinding
import com.ssafy.ssafyfinalproject.dto.Item
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import com.ssafy.ssafyfinalproject.R

private const val TAG = "AuctionListAdapter"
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
    }

    // 날짜 포맷터: "yyyy.MM.dd HH:mm", 단말 설정 시간대 사용
    private val dateFormat = SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.getDefault()).apply {
        timeZone = TimeZone.getDefault()      // 사용자가 설정한 시간대
    }

    // Firebase 실시간 현재가 갱신
    fun updateCurrentPrice(itemId: Int, price: Long) {
        // ListAdapter 내부 리스트는 불변 → 복사해서 수정
        val newList = currentList.toMutableList()

        val index = newList.indexOfFirst { it.itemId == itemId }
        if (index == -1) return

        newList[index] = newList[index].copy(currentPrice = price)
        submitList(newList)
    }

    inner class ItemViewHolder(
        private val binding: ListItemAuctionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Item) {
            binding.auctionItemTitle.text = item.title

            val formatter = NumberFormat.getNumberInstance(Locale.getDefault())
            binding.auctionItemCurrentPrice.text = formatter.format(item.currentPrice)
            binding.auctionItemStartPrice.text = formatter.format(item.startPrice)

            // deadline 포맷팅 (null 안전 처리)
            val deadlineText: String = item.deadline?.let { dateFormat.format(it) } ?: "-"

            binding.auctionItemDeadlineTime.text = binding.root.context.getString(
                R.string.auction_deadline,
                deadlineText
            )

            // SERVER_URL로 부터 경로를 통해 이미지 가져오기
            val imageUrl = "${ApplicationClass.SERVER_URL}images/auction/${item.image}"

            Log.d(TAG, "Auction Item Bind: ${imageUrl}")
            // 작가 이미지 (지금은 기본 아이콘)
            Glide.with(binding.auctionItemImage.context)
                .load(imageUrl)
                .placeholder(R.drawable.placeholder)   // 로딩 중 표시할 이미지 (선택)
                .error(R.drawable.error)           // 실패 시 표시할 이미지 (선택)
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
        holder.bind(getItem(position))
    }
}