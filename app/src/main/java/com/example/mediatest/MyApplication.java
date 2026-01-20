package com.example.mediatest;

import android.app.Application;
import android.net.Uri;
import android.os.SystemClock;
import android.util.Log;
import androidx.annotation.OptIn;
import androidx.media3.common.MediaItem;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.datasource.DefaultDataSource;
import androidx.media3.datasource.cache.CacheDataSource;
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor;
import androidx.media3.datasource.cache.SimpleCache;
import androidx.media3.exoplayer.ExoPlayer;
import com.example.mediatest.ui.page1.cache.VideoFirstFrameCache;
import java.io.File;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MyApplication extends Application {

    @UnstableApi
    public static ExoPlayer exoPlayer;
    public static long startTime;
    private static ExecutorService executorService = Executors.newSingleThreadExecutor();
    private static androidx.media3.exoplayer.ExoPlayer preloadedPlayer;
    private static String preloadedVideoUrl;
    private static final long cacheSize = 100 * 1024 * 1024L;

    public static androidx.media3.exoplayer.ExoPlayer getPreloadedPlayer() {
        return preloadedPlayer;
    }

    public static String getPreloadedVideoUrl() {
        return preloadedVideoUrl;
    }

    public static void clearPreloadedPlayer() {
        if (preloadedPlayer != null) {
            preloadedPlayer.release();
            preloadedPlayer = null;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        startTime = SystemClock.elapsedRealtime();
        initializeVideoCache();
        try {
        } catch (Exception e) {
        }
    }

    @OptIn(markerClass = UnstableApi.class)
    private void initializeVideoCache() {
        File cacheDir = new File(getCacheDir(), "media");
        SimpleCache simpleCache = new SimpleCache(cacheDir, new LeastRecentlyUsedCacheEvictor(cacheSize));
        CacheDataSource.Factory cacheDataSourceFactory = new CacheDataSource.Factory()
                .setCache(simpleCache)
                .setUpstreamDataSourceFactory(new DefaultDataSource.Factory(this))
                .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR);
        exoPlayer = new ExoPlayer.Builder(this).build();
        executorService.execute(() -> {
            try {
                String firstVideoUrl = VideoFirstFrameCache.FIRST_VIDEO_URL;
                preloadedVideoUrl = firstVideoUrl;
            } catch (Exception e) {
            }
        });
    }
}
