package ru.netology.nmedia.dto

import androidx.annotation.DrawableRes
import ru.netology.nmedia.R

data class Post(
    val id: Long = 0,
    val author: String,
    @DrawableRes val authorAvatar: Int = R.drawable.post_avatar_drawable,
    val published: String,
    val content: String,
    val likes: Int = 0,
    val likedByMe: Boolean = false,
    val reposts: Int = 0,
    val views: Int = 0,
)
