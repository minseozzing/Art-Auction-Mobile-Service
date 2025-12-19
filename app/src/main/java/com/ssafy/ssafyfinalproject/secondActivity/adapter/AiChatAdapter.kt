package com.ssafy.ssafyfinalproject.secondActivity.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ssafy.ssafyfinalproject.databinding.ItemChatAiBinding
import com.ssafy.ssafyfinalproject.databinding.ItemChatLoadingBinding
import com.ssafy.ssafyfinalproject.databinding.ItemChatUserBinding
import com.ssafy.ssafyfinalproject.dto.AiChatMessage
import com.ssafy.ssafyfinalproject.dto.AiMessageType

class AiChatAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<AiChatMessage>()

    /* ---------- public ---------- */

    fun submitList(list: List<AiChatMessage>) {
        items.clear()
        items.addAll(list)
        notifyDataSetChanged()
    }

    /* ---------- override ---------- */

    override fun getItemCount(): Int = items.size

    override fun getItemViewType(position: Int): Int {
        return when (items[position].type) {
            AiMessageType.USER -> VIEW_TYPE_USER
            AiMessageType.AI -> VIEW_TYPE_AI
            AiMessageType.LOADING -> VIEW_TYPE_LOADING
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int)
            : RecyclerView.ViewHolder {

        val inflater = LayoutInflater.from(parent.context)

        return when (viewType) {
            VIEW_TYPE_USER -> {
                val binding = ItemChatUserBinding.inflate(inflater, parent, false)
                UserViewHolder(binding)
            }
            VIEW_TYPE_AI -> {
                val binding = ItemChatAiBinding.inflate(inflater, parent, false)
                AiViewHolder(binding)
            }
            else -> {
                val binding = ItemChatLoadingBinding.inflate(inflater, parent, false)
                LoadingViewHolder(binding)
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]

        when (holder) {
            is UserViewHolder -> holder.bind(item)
            is AiViewHolder -> holder.bind(item)
            is LoadingViewHolder -> holder.bind()
        }
    }

    /* ---------- ViewHolder ---------- */

    class UserViewHolder(
        private val binding: ItemChatUserBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: AiChatMessage) {
            binding.myMessage.text = item.message
        }
    }

    class AiViewHolder(
        private val binding: ItemChatAiBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: AiChatMessage) {
            binding.otherMessage.text = item.message
        }
    }

    class LoadingViewHolder(
        private val binding: ItemChatLoadingBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind() {
            // 텍스트 방식
            // binding.loadingText.text = "GPT가 답변 중입니다…"

            // ProgressBar 방식이면 아무 것도 안 해도 됨
        }
    }

    companion object {
        private const val VIEW_TYPE_USER = 0
        private const val VIEW_TYPE_AI = 1
        private const val VIEW_TYPE_LOADING = 2
    }
}