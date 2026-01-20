package com.example.mediatest.cache;

import android.content.Context;
import android.graphics.Bitmap;
import android.util.LruCache;
import androidx.annotation.OptIn;
import androidx.media3.common.util.UnstableApi;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@UnstableApi
public class VideoFrameCache {

    private static final String TAG = "VideoFrameCache";
    private static final int MEMORY_CACHE_SIZE = 10 * 1024 * 1024;
    private static volatile VideoFrameCache instance;
    private final LruCache<String, Bitmap> memoryCache;
    private final ExecutorService executorService;

    private VideoFrameCache() {
        memoryCache = new LruCache<String, Bitmap>(MEMORY_CACHE_SIZE) {
            @Override
            protected int sizeOf(String key, Bitmap bitmap) {
                return bitmap.getByteCount();
            }
        };
        executorService = Executors.newSingleThreadExecutor();
    }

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

    public Bitmap getFromMemoryCache(String videoUrl) {
        return memoryCache.get(getCacheKey(videoUrl));
    }

    public void putToMemoryCache(String videoUrl, Bitmap bitmap) {
        if (bitmap != null) {
            String key = getCacheKey(videoUrl);
            memoryCache.put(key, bitmap);
        }
    }

    public void putToMemoryCacheAsync(String videoUrl, Bitmap bitmap) {
        executorService.execute(() -> putToMemoryCache(videoUrl, bitmap));
    }

    public void removeFromMemoryCache(String videoUrl) {
        memoryCache.remove(getCacheKey(videoUrl));
    }

    public void clearMemoryCache() {
        memoryCache.evictAll();
    }

    private String getCacheKey(String videoUrl) {
        return String.valueOf(videoUrl.hashCode());
    }

    public void release() {
        executorService.shutdown();
        clearMemoryCache();
    }
}
