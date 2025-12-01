import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.databinding.ItemUnreceivedBinding
import com.ssafy.ssafyfinalproject.makeCode.dto.home.ItemDto

private const val TAG = "UnreceivedAdapter_싸피"
class UnreceivedAdapter(private val onClick: (ItemDto) -> Unit) :
    ListAdapter<ItemDto, UnreceivedAdapter.VH>(UnreceivedDiff()) {

    class VH(private val binding: ItemUnreceivedBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ItemDto, onClick: (ItemDto) -> Unit) {
            Log.d(TAG, "bind: $item")
            binding.tvItemName.text = item.title ?: ""
            // 이미지 로드
            if (!item.image.isNullOrEmpty()) {
                Glide.with(binding.ivItem).load(item.image).centerCrop().into(binding.ivItem)
            } else {
                binding.ivItem.setImageResource(R.drawable.ic_launcher_background)
            }
            binding.root.setOnClickListener { onClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemUnreceivedBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position), onClick)
    }
}

class UnreceivedDiff : DiffUtil.ItemCallback<ItemDto>() {
    override fun areItemsTheSame(oldItem: ItemDto, newItem: ItemDto) = oldItem.itemId == newItem.itemId
    override fun areContentsTheSame(oldItem: ItemDto, newItem: ItemDto) = oldItem == newItem
}
