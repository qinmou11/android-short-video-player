package com.example.mediatest.cache;
import android.content.Context;
import androidx.annotation.OptIn;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.database.ExoDatabaseProvider;
import androidx.media3.datasource.DefaultDataSource;
import androidx.media3.datasource.cache.CacheDataSource;
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor;
import androidx.media3.datasource.cache.SimpleCache;
import java.io.File;
/**
 * 全局缓存管理器
 * 单例模式管理SimpleCache，确保所有组件使用同一个缓存数据源
 */
@UnstableApi
public class GlobalCacheManager {
    private static final String TAG = "GlobalCacheManager";
    private static final String CACHE_DIR = "global_video_cache";
    private static final long CACHE_SIZE = 100 * 1024 * 1024L; // 100MB
    private static volatile GlobalCacheManager instance;
    private final SimpleCache simpleCache;
    private final CacheDataSource.Factory cacheDataSourceFactory;
    /**
     * 私有构造函数
     */
    @OptIn(markerClass = UnstableApi.class)
    private GlobalCacheManager(Context context) {
        File cacheDir = new File(context.getCacheDir(), CACHE_DIR);
        if (!cacheDir.exists()) {
            cacheDir.mkdirs();
        }
        simpleCache = new SimpleCache(
                cacheDir,
                new LeastRecentlyUsedCacheEvictor(CACHE_SIZE),
                new ExoDatabaseProvider(context)
        );
        cacheDataSourceFactory = new CacheDataSource.Factory()
                .setCache(simpleCache)
                .setUpstreamDataSourceFactory(new DefaultDataSource.Factory(context))
                .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR);
    }
    /**
     * 获取单例实例
     */
    public static GlobalCacheManager getInstance(Context context) {
        if (instance == null) {
            synchronized (GlobalCacheManager.class) {
                if (instance == null) {
                    instance = new GlobalCacheManager(context.getApplicationContext());
                }
            }
        }
        return instance;
    }
    /**
     * 获取全局共享的SimpleCache
     */
    public SimpleCache getSimpleCache() {
        return simpleCache;
    }
    /**
     * 获取统一的缓存数据源工厂
     */
    public CacheDataSource.Factory getCacheDataSourceFactory() {
        return cacheDataSourceFactory;
    }
    /**
     * 释放缓存资源
     */
    public void release() {
        simpleCache.release();
    }
}