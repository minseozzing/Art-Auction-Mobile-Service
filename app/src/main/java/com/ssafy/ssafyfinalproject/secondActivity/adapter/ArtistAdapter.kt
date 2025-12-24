package com.ssafy.ssafyfinalproject.secondActivity.adapter

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.signature.ObjectKey
import com.ssafy.ssafyfinalproject.ApplicationClass
import com.ssafy.ssafyfinalproject.R
import com.ssafy.ssafyfinalproject.databinding.ListItemAuthorBinding
import com.ssafy.ssafyfinalproject.firstActivity.dto.ArtistReview

private const val TAG = "ArtistAdapter_싸피"
class ArtistAdapter(
    private val onClick: (ArtistReview) -> Unit
) : ListAdapter<ArtistReview, ArtistAdapter.AuthorViewHolder>(DIFF_CALLBACK) {

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<ArtistReview>() {
            override fun areItemsTheSame(oldItem: ArtistReview, newItem: ArtistReview): Boolean =
                oldItem.author == newItem.author

            override fun areContentsTheSame(oldItem: ArtistReview, newItem: ArtistReview): Boolean =
                oldItem == newItem
        }
    }

    class AuthorViewHolder(
        private val binding: ListItemAuthorBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ArtistReview, onClick: (ArtistReview) -> Unit) {
            binding.tvAuthorName.text = item.author
            binding.ratingBar.rating = item.avgStrRating

            val reviewCount = item.itemReviewList?.size ?: 0
            binding.tvReviewCount.text = "($reviewCount)"

            // authorImage: "user/xx.png" or "artist/xx.png" or null

            Log.d(TAG, "item.authorImage : ${item.authorImage}")

            val imageUrl: String? = item.authorImage
                ?.takeIf { it.isNotBlank() }
                ?.let { path ->
                    "${ApplicationClass.SERVER_URL}images/$path"
                }

            var requestBuilder = Glide.with(binding.ivAuthor.context)
                .load(imageUrl)
                .placeholder(R.drawable.placeholder)
                .error(R.drawable.error)
                .diskCacheStrategy(DiskCacheStrategy.NONE)
                .skipMemoryCache(true)

            item.authorImageVersion?.let { version ->
                requestBuilder = requestBuilder.signature(ObjectKey(version))
            }

            requestBuilder.into(binding.ivAuthor)

            binding.root.setOnClickListener { onClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AuthorViewHolder {
        val binding = ListItemAuthorBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return AuthorViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AuthorViewHolder, position: Int) {
        holder.bind(getItem(position), onClick)
    }
}
