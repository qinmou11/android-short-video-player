package com.example.mediatest.ui.page1.cache
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Log
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.MediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@UnstableApi
class VideoFirstFrameCache(private val context: Context) {
    
    companion object {
        private const val TAG = "VideoFirstFrameCache"
        private const val CACHE_DIR = "video_cache"
        private const val THUMBNAIL_DIR = "thumbnails"
        private const val CACHE_SIZE = 100 * 1024 * 1024L // 100MB
        const val FIRST_VIDEO_URL = "https://videos.pexels.com/video-files/4763071/4763071-hd_1280_720_25fps.mp4"
        
        private const val FIRST_VIDEO_CACHE_KEY = "first_video_cached"
        
        @SuppressLint("StaticFieldLeak")
        @Volatile
        private var instance: VideoFirstFrameCache? = null
        
        fun getInstance(context: Context): VideoFirstFrameCache {
            return instance ?: synchronized(this) {
                instance ?: VideoFirstFrameCache(context.applicationContext).also {
                    instance = it
                }
            }
        }
    }
    
    private val cacheDir = File(context.cacheDir, CACHE_DIR)
    private val thumbnailDir = File(context.cacheDir, THUMBNAIL_DIR)
    
    private val cache: SimpleCache by lazy {
        if (!cacheDir.exists()) {
            cacheDir.mkdirs()
        }
        SimpleCache(
            cacheDir, 
            LeastRecentlyUsedCacheEvictor(CACHE_SIZE),
            androidx.media3.database.StandaloneDatabaseProvider(context)
        )
    }
    
    init {
        if (!thumbnailDir.exists()) {
            thumbnailDir.mkdirs()
        }
    }
    

    suspend fun precacheFirstVideo() = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "开始预缓存首视频: $FIRST_VIDEO_URL")
            
            if (isFirstVideoCached()) {
                Log.d(TAG, "首视频已缓存")
                return@withContext
            }
            
            markFirstVideoCached()
            
            Log.d(TAG, "首视频缓存完成")
        } catch (e: Exception) {
            Log.e(TAG, "预缓存首视频失败", e)
        }
    }
    

    private fun isFirstVideoCached(): Boolean {
        val prefs = context.getSharedPreferences("video_cache_prefs", Context.MODE_PRIVATE)
        return prefs.getBoolean(FIRST_VIDEO_CACHE_KEY, false)
    }
    

    private fun markFirstVideoCached() {
        val prefs = context.getSharedPreferences("video_cache_prefs", Context.MODE_PRIVATE)
        prefs.edit().putBoolean(FIRST_VIDEO_CACHE_KEY, true).apply()
    }
    

    fun getCachedMediaSource(uri: Uri, dataSourceFactory: CacheDataSource.Factory): MediaSource {
        return ProgressiveMediaSource.Factory(dataSourceFactory)
            .createMediaSource(MediaItem.fromUri(uri))
    }
    

    suspend fun extractThumbnails(
        videoUri: String,
        frameCount: Int = 10
    ): List<Bitmap> = withContext(Dispatchers.IO) {
        val thumbnails = mutableListOf<Bitmap>()
        val retriever = MediaMetadataRetriever()
        
        try {
            retriever.setDataSource(videoUri, HashMap())
            
            val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            val duration = durationStr?.toLongOrNull() ?: return@withContext emptyList()
            
            val interval = duration * 1000L / (frameCount + 1)
            
            for (i in 1..frameCount) {
                val timeUs = interval * i
                val bitmap = retriever.getFrameAtTime(
                    timeUs,
                    MediaMetadataRetriever.OPTION_CLOSEST_SYNC
                )
                
                bitmap?.let {
                    val scaled = Bitmap.createScaledBitmap(it, 120, 180, true)
                    thumbnails.add(scaled)
                    
                    saveThumbnailToDisk(videoUri, i, scaled)
                    
                    if (scaled != it) {
                        it.recycle()
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "提取缩略图失败", e)
        } finally {
            retriever.release()
        }
        
        return@withContext thumbnails
    }
    

    private fun saveThumbnailToDisk(videoUri: String, index: Int, bitmap: Bitmap) {
        try {
            val fileName = "${videoUri.hashCode()}_$index.jpg"
            val file = File(thumbnailDir, fileName)
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
            }
        } catch (e: Exception) {
            Log.e(TAG, "保存缩略图失败", e)
        }
    }
    

    suspend fun loadThumbnailsFromDisk(videoUri: String, frameCount: Int): List<Bitmap> = 
        withContext(Dispatchers.IO) {
            val thumbnails = mutableListOf<Bitmap>()
            
            try {
                for (i in 1..frameCount) {
                    val fileName = "${videoUri.hashCode()}_$i.jpg"
                    val file = File(thumbnailDir, fileName)
                    
                    if (file.exists()) {
                        val bitmap = android.graphics.BitmapFactory.decodeFile(file.absolutePath)
                        if (bitmap != null) {
                            thumbnails.add(bitmap)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "从磁盘加载缩略图失败", e)
            }
            
            return@withContext thumbnails
        }
    

    fun clearCache() {
        try {
            cache.release()
            cacheDir.deleteRecursively()
            thumbnailDir.deleteRecursively()
            
            val prefs = context.getSharedPreferences("video_cache_prefs", Context.MODE_PRIVATE)
            prefs.edit().clear().apply()
        } catch (e: Exception) {
            Log.e(TAG, "清理缓存失败", e)
        }
    }
    

    fun getCacheSize(): Long {
        return cacheDir.walkTopDown()
            .filter { it.isFile }
            .map { it.length() }
            .sum()
    }
}
