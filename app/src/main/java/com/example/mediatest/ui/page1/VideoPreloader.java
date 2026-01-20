package com.example.mediatest.ui.page1;
import android.content.Context;
import androidx.annotation.OptIn;
import androidx.media3.common.MediaItem;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.datasource.cache.CacheDataSource;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import com.example.mediatest.cache.GlobalCacheManager;
import java.util.List;
@UnstableApi
public class VideoPreloader {
    private final Context context;
    private final CacheDataSource.Factory cacheDataSourceFactory;
    @OptIn(markerClass = UnstableApi.class)
    public VideoPreloader(Context context) {
        this.context = context;
        GlobalCacheManager cacheManager = GlobalCacheManager.getInstance(context);
        this.cacheDataSourceFactory = cacheManager.getCacheDataSourceFactory();
    }
    public void preloadVideos(List<String> videoUrls, int count) {
        for (int i = 0; i < Math.min(videoUrls.size(), count); i++) {
            String url = videoUrls.get(i);
            preload(url);
        }
    }
    private void preload(String url) {
        MediaItem mediaItem = MediaItem.fromUri(url);
        
        DefaultMediaSourceFactory mediaSourceFactory = new DefaultMediaSourceFactory(cacheDataSourceFactory);
        
        ExoPlayer player = new ExoPlayer.Builder(context)
                .setMediaSourceFactory(mediaSourceFactory)
                .build();
        player.setMediaItem(mediaItem);
        player.prepare();
    }
    public void release() {
    }
}
