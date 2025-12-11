package com.ssafy.ssafyfinalproject.secondActivity.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.databinding.ListItemRegistItemBinding
import com.ssafy.ssafyfinalproject.dto.Item
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private const val TAG = "RegistItemAdapter_싸피"
class RegistItemAdapter(
    private val baseImageUrl: String? = null
) : ListAdapter<Item, RegistItemAdapter.ViewHolder>(DiffCallback) {

    var onItemClick: ((Item) -> Unit)? = null

    inner class ViewHolder(private val binding: ListItemRegistItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Item) {
            val imageUrl = when {
                item.image.isNullOrBlank() -> null
                baseImageUrl.isNullOrBlank() -> item.image
                else -> "${baseImageUrl}${item.image}"
            }
            if (!imageUrl.isNullOrBlank()) {
                Glide.with(binding.ivItemImage.context)
                    .load(imageUrl)
                    .centerCrop()
                    .placeholder(R.drawable.placeholder)   // 로딩 중 표시할 이미지 (선택)
                    .error(R.drawable.error)           // 실패 시 표시할 이미지 (선택)
                    .into(binding.ivItemImage)
            } else {
                binding.ivItemImage.setImageResource(android.R.color.darker_gray)
            }

            binding.tvTitle.text = item.title ?: "-"
            binding.tvAuthor.text = item.author ?: "-"
            binding.tvPrice.text = formatPrice(item.currentPrice)
            binding.tvDeadline.text = formatDeadline(item.deadline)

            binding.root.setOnClickListener { onItemClick?.invoke(item) }
        }

        private fun formatPrice(price: Long?): String {
            return if (price == null) {
                "현재가: -"
            } else {
                "현재가: ${NumberFormat.getNumberInstance(Locale.KOREA).format(price)}"
            }
        }

        private fun formatDeadline(deadline: Date?): String {

            val dateFormat = SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.getDefault()).apply {
                timeZone = TimeZone.getDefault()      // 사용자가 설정한 시간대
            }
            val deadlineText = deadline?.let { date ->
                dateFormat.format(date)
            } ?: "알수없음"
            return deadlineText
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ListItemRegistItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        private val DiffCallback = object : DiffUtil.ItemCallback<Item>() {
            override fun areItemsTheSame(oldItem: Item, newItem: Item): Boolean {
                return oldItem.itemId == newItem.itemId
            }

            override fun areContentsTheSame(oldItem: Item, newItem: Item): Boolean {
                return oldItem == newItem
            }
        }
    }
}
