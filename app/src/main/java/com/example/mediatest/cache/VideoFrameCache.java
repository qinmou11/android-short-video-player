package com.example.mediatest.cache;
import android.content.Context;
import android.graphics.Bitmap;
import android.util.LruCache;
import androidx.annotation.OptIn;
import androidx.media3.common.util.UnstableApi;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
/**
 * 视频首帧缓存管理器
 * 实现内存+磁盘的完整缓存链
 * 1. 内存缓存：LRUCache缓存解码后的首帧
 * 2. 磁盘缓存：使用GlobalCacheManager的SimpleCache
 */
@UnstableApi
public class VideoFrameCache {
    private static final String TAG = "VideoFrameCache";
    private static final int MEMORY_CACHE_SIZE = 10 * 1024 * 1024; // 10MB
    private static volatile VideoFrameCache instance;
    private final LruCache<String, Bitmap> memoryCache;
    private final ExecutorService executorService;
    /**
     * 私有构造函数
     */
    private VideoFrameCache() {
        memoryCache = new LruCache<String, Bitmap>(MEMORY_CACHE_SIZE) {
            @Override
            protected int sizeOf(String key, Bitmap bitmap) {
                return bitmap.getByteCount();
            }
        };
        executorService = Executors.newSingleThreadExecutor();
    }
    /**
     * 获取单例实例
     */
    public static VideoFrameCache getInstance() {
        if (instance == null) {
            synchronized (VideoFrameCache.class) {
                if (instance == null) {
                    instance = new VideoFrameCache();
                }
            }
        }
        return instance;
    }
    /**
     * 从内存缓存获取首帧
     * @param videoUrl 视频URL
     * @return 缓存的首帧Bitmap，null表示缓存未命中
     */
    public Bitmap getFromMemoryCache(String videoUrl) {
        return memoryCache.get(getCacheKey(videoUrl));
    }
    /**
     * 将首帧缓存到内存
     * @param videoUrl 视频URL
     * @param bitmap 首帧Bitmap
     */
    public void putToMemoryCache(String videoUrl, Bitmap bitmap) {
        if (bitmap != null) {
            String key = getCacheKey(videoUrl);
            memoryCache.put(key, bitmap);
        }
    }
    /**
     * 异步将首帧缓存到内存
     * @param videoUrl 视频URL
     * @param bitmap 首帧Bitmap
     */
    public void putToMemoryCacheAsync(String videoUrl, Bitmap bitmap) {
        executorService.execute(() -> putToMemoryCache(videoUrl, bitmap));
    }
    /**
     * 清除指定视频的内存缓存
     * @param videoUrl 视频URL
     */
    public void removeFromMemoryCache(String videoUrl) {
        memoryCache.remove(getCacheKey(videoUrl));
    }
    /**
     * 清除所有内存缓存
     */
    public void clearMemoryCache() {
        memoryCache.evictAll();
    }
    /**
     * 获取缓存键
     * @param videoUrl 视频URL
     * @return 缓存键
     */
    private String getCacheKey(String videoUrl) {
        return String.valueOf(videoUrl.hashCode());
    }
    /**
     * 释放资源
     */
    public void release() {
        executorService.shutdown();
        clearMemoryCache();
    }
}