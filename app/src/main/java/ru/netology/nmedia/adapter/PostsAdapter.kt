package ru.netology.nmedia.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ru.netology.nmedia.R
import ru.netology.nmedia.databinding.PostCardBinding
import ru.netology.nmedia.dto.Post

typealias OnLikeListener = (Post) -> Unit
typealias OnRepostListener = (Post) -> Unit

class PostsAdapter(
    private val onLikeListener: OnLikeListener,
    private val onRepostListener: OnRepostListener
) : ListAdapter<Post, PostViewHolder>(PostDiffCallback) {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): PostViewHolder {
        val binding = PostCardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PostViewHolder(binding, onLikeListener, onRepostListener)
    }

    override fun onBindViewHolder(
        holder: PostViewHolder,
        position: Int
    ) {
        val post = getItem(position)
        holder.bind(post)
    }
}

class PostViewHolder(
    private val binding: PostCardBinding,
    private val onLikeListener: OnLikeListener,
    private val onRepostListener: OnRepostListener
) : RecyclerView.ViewHolder(binding.root) {
    fun bind(post: Post) {
        binding.apply {
            author.text = post.author
            avatar.setImageResource(post.authorAvatar)
            published.text = post.published
            content.text = post.content
            likeCount.text = countDelim(post.likes)
            repostsCount.text = countDelim(post.reposts)
            viewCount.text = countDelim(post.views)
            likeIcon.setImageResource(
                if (post.likedByMe) R.drawable.liked else R.drawable.likes
            )
            likeIcon.setOnClickListener { onLikeListener(post) }
            repostsIcon.setOnClickListener { onRepostListener(post) }
        }
    }
}

object PostDiffCallback : DiffUtil.ItemCallback<Post>() {
    override fun areItemsTheSame(
        oldItem: Post,
        newItem: Post
    ): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(
        oldItem: Post,
        newItem: Post
    ): Boolean {
        return oldItem == newItem
    }
}

fun countDelim(count: Int): String {
    val countStr = count.toString()
    when (count) {
        in 0..999 -> return "$count"
        in 1000..1099 -> return "${countStr.dropLast(3)}K"
        in 1100..9999 -> return "${countStr[0]}.${countStr[1]}K"
        in 10000..999999 -> return "${countStr.dropLast(3)}K"
        else -> return "${countStr.dropLast(6)}.${countStr[countStr.length-5]}M"
    }
}