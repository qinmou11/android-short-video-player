package com.example.mediatest.ui.viewmodel
import android.app.Application
import android.content.Context
import android.util.Log
import androidx.annotation.OptIn
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import androidx.media3.common.util.UnstableApi
import androidx.tracing.Trace
import com.example.mediatest.ui.page1.cache.VideoFirstFrameCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader

class VideoViewModel(
    application: Application,
) : AndroidViewModel(application) {
    private val _videoUrls = MutableLiveData<List<String>>()
    val videoUrls: LiveData<List<String>> = _videoUrls

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _currentTabIndex = MutableLiveData<Int>(0)
    val currentTabIndex: LiveData<Int> = _currentTabIndex

    private val _currentPlayingPosition = MutableLiveData<Int>(-1)
    val currentPlayingPosition: LiveData<Int> = _currentPlayingPosition

    private val _videoInteractions = MutableLiveData<Map<String, VideoInteraction>>()
    val videoInteractions: LiveData<Map<String, VideoInteraction>> = _videoInteractions

    companion object {
        private const val TAG = "VideoViewModel"
        private const val VIDEO_URLS_FILE = "video_urls.txt"
    }

    init {
        _videoInteractions.value = mutableMapOf()
    }

    private suspend fun loadVideoUrlsFromAssets(): List<String> =
        withContext(Dispatchers.IO) {
            val urls = mutableListOf<String>()

            try {
                val inputStream = getApplication<Application>().assets.open(VIDEO_URLS_FILE)
                val reader = BufferedReader(InputStreamReader(inputStream))

                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    line?.trim()?.takeIf { it.isNotEmpty() }?.let { urls.add(it) }
                }

                reader.close()
                Log.d(TAG, "加载了 ${urls.size} 个视频URL")
            } catch (e: Exception) {
                Log.e(TAG, "加载视频URL失败", e)
            }

            return@withContext urls
        }

    private suspend fun fetchVideoListFromNetwork(
        tabType: String = "recommend",
        page: Int = 1,
        pageSize: Int = 20,
    ): List<VideoItem> =
        withContext(Dispatchers.IO) {
            emptyList()
        }

    @UnstableApi
    fun loadVideoUrls(shuffle: Boolean = true) {
        viewModelScope.launch {
            _isLoading.value = true
            val finalUrls =
                withContext<List<String>>(Dispatchers.IO) {
                    val firstVideoUrl = VideoFirstFrameCache.FIRST_VIDEO_URL
                    val urls = listOf(firstVideoUrl)
                    urls
                }
            if (finalUrls.isEmpty()) {
                _errorMessage.value = "视频列表为空"
            } else {
                _videoUrls.value = finalUrls

                viewModelScope.launch(Dispatchers.IO) {
                    val fullUrls = loadVideoUrlsFromAssets()
                    if (fullUrls.isNotEmpty()) {
                        val firstVideoUrl = VideoFirstFrameCache.FIRST_VIDEO_URL
                        val remaining = fullUrls.filter { it != firstVideoUrl }.toMutableList()
                        if (shuffle) remaining.shuffle()
                        val completeUrls = listOf(firstVideoUrl) + remaining

                        withContext(Dispatchers.Main) {
                            _videoUrls.value = completeUrls
                        }
                    }
                }
            }
            _isLoading.value = false
        }
    }

    fun switchTab(index: Int) {
        _currentTabIndex.value = index
    }

    @UnstableApi
    fun refreshVideoList() {
        loadVideoUrls(shuffle = true)
    }

    fun updatePlayingPosition(position: Int) {
        _currentPlayingPosition.value = position
    }

    fun toggleLike(videoUrl: String) {
        val interactions = _videoInteractions.value?.toMutableMap() ?: mutableMapOf()
        val current = interactions[videoUrl] ?: VideoInteraction()
        interactions[videoUrl] = current.copy(isLiked = !current.isLiked)
        _videoInteractions.value = interactions
    }

    fun toggleFavorite(videoUrl: String) {
        val interactions = _videoInteractions.value?.toMutableMap() ?: mutableMapOf()
        val current = interactions[videoUrl] ?: VideoInteraction()
        interactions[videoUrl] = current.copy(isFavorited = !current.isFavorited)
        _videoInteractions.value = interactions
    }

    fun getInteraction(videoUrl: String): VideoInteraction = _videoInteractions.value?.get(videoUrl) ?: VideoInteraction()

    data class VideoInteraction(
        val isLiked: Boolean = false,
        val isFavorited: Boolean = false,
        val likeCount: Int = 0,
        val commentCount: Int = 0,
        val shareCount: Int = 0,
    )

    data class VideoItem(
        val id: String,
        val url: String,
        val title: String,
        val author: String,
        val authorAvatar: String,
        val likeCount: Int = 0,
        val commentCount: Int = 0,
        val shareCount: Int = 0,
    )
}
