package com.example.mediatest.ui.model
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class VideoModel(
    val id: String,
    val url: String,
    val title: String = "",
    val description: String = "视频相关的描述内容，最多展示两行",
    val authorName: String = "用户名",
    val authorId: String = "",
    val likeCount: Int = 0,
    val commentCount: Int = 0,
    val shareCount: Int = 0,
    val isLiked: Boolean = false,
    val isFavorited: Boolean = false,
) : Parcelable
