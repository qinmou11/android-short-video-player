package com.example.mediatest.ui.page1;
import android.content.Context;
import androidx.annotation.OptIn;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.datasource.cache.CacheDataSource;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import com.example.mediatest.cache.GlobalCacheManager;
@OptIn(markerClass = UnstableApi.class)
public class ExoPlayerManager {
    private static ExoPlayerManager instance;
    private ExoPlayer player;
    private ExoPlayerManager(Context context) {
        CacheDataSource.Factory cacheDataSourceFactory = GlobalCacheManager.getInstance(context).getCacheDataSourceFactory();
        
        player = new ExoPlayer.Builder(context.getApplicationContext())
                .setMediaSourceFactory(new DefaultMediaSourceFactory(cacheDataSourceFactory))
                .build();
    }
    public static ExoPlayerManager getInstance(Context context) {
        if (instance == null) {
            instance = new ExoPlayerManager(context);
        }
        return instance;
    }
    public ExoPlayer getPlayer() {
        return player;
    }
    public void releasePlayer() {
        if (player != null) {
            player.release();
            player = null;
        }
    }
}
