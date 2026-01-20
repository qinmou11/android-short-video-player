package com.example.mediatest.ui.page1.viewmodel

sealed class VideoPlayerState {
    object Idle : VideoPlayerState()

    object Preparing : VideoPlayerState()

    object Ready : VideoPlayerState()

    object Playing : VideoPlayerState()

    object Paused : VideoPlayerState()

    object Ended : VideoPlayerState()

    data class Error(
        val message: String,
    ) : VideoPlayerState()
}

data class PlaybackProgress(
    val currentPosition: Long,
    val duration: Long,
)
