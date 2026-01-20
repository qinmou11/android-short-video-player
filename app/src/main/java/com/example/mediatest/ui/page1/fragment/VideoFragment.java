package com.example.mediatest.ui.page1.fragment;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.OptIn;
import androidx.camera.core.ExperimentalGetImage;
import androidx.fragment.app.Fragment;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.analytics.AnalyticsListener;
import androidx.media3.ui.PlayerView;

import com.example.mediatest.MainActivity;
import com.example.mediatest.MyApplication;
import com.example.mediatest.R;
import com.example.mediatest.cache.GlobalCacheManager;
import com.example.mediatest.ui.activity.LiveActivity;
import androidx.media3.datasource.cache.CacheDataSource;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.example.mediatest.utils.GlideOptions;
import com.example.mediatest.ui.view.VideoProgressBar;
import com.example.mediatest.utils.AppStartupTraceProvider;
import com.example.mediatest.utils.ThumbnailStripCache;
import com.example.mediatest.ui.viewmodel.VideoViewModel;
import androidx.lifecycle.ViewModelProvider;
import android.os.Handler;
import android.os.Looper;
import android.graphics.Bitmap;
public class VideoFragment extends Fragment {
    private String videoUrl;
    private PlayerView playerView;
    private ExoPlayer player;
    private GestureDetector gestureDetector;
    private boolean isPrepared = false;
    private VideoProgressBar progressBar;
    private LinearLayout authorDescLayout;
    private LinearLayout actionIconsLayout;
    private VideoViewModel viewModel;
    
    private FrameLayout pauseOverlay;
    private ImageView pauseIcon;
    
    private Handler progressHandler = new Handler(Looper.getMainLooper());
    private Runnable progressRunnable = new Runnable() {
        @Override
        public void run() {
            if (player != null && player.isPlaying() && isVisible() && isAdded()) {
                long currentPos = player.getCurrentPosition();
                long duration = player.getDuration();
                if (duration > 0 && progressBar != null) {
                    progressBar.updatePlaybackProgress((int)currentPos, (int)duration);
                }
                progressHandler.postDelayed(this, 16);
            }
        }
    };
    
    private float initialX = 0f;
    private float initialY = 0f;
    private Handler longPressHandler = new Handler(Looper.getMainLooper());
    private boolean isLongPressing = false;
    private boolean isHorizontalSwipe = false;
    
    public interface OnTabSwipeListener {
        void onSwipeLeft();
        void onSwipeRight();
    }
    private OnTabSwipeListener tabSwipeListener;
    public static VideoFragment newInstance(String videoUrl) {
        return newInstance(videoUrl, false);
    }
    
    public static VideoFragment newInstance(String videoUrl, boolean isFirstVideo) {
        VideoFragment fragment = new VideoFragment();
        Bundle args = new Bundle();
        args.putString("video_url", videoUrl);
        args.putBoolean(ARG_IS_FIRST_VIDEO, isFirstVideo);
        fragment.setArguments(args);
        return fragment;
    }
    
    public void setTabSwipeListener(OnTabSwipeListener listener) {
        this.tabSwipeListener = listener;
    }
    @SuppressLint("ClickableViewAccessibility")
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_video, container, false);
        
        if (getParentFragment() != null) {
            viewModel = new ViewModelProvider(getParentFragment()).get(VideoViewModel.class);
        }
        playerView = view.findViewById(R.id.playerView);
        ImageView authorAvatar = view.findViewById(R.id.author_avatar);
        TextView authorInfo = view.findViewById(R.id.author_info);
        authorDescLayout = view.findViewById(R.id.author_description_layout);
        actionIconsLayout = view.findViewById(R.id.action_icons_layout);
        progressBar = view.findViewById(R.id.vpb);
        
        pauseOverlay = view.findViewById(R.id.pause_overlay);
        pauseIcon = view.findViewById(R.id.pause_icon);
        
        ImageView likeIcon = view.findViewById(R.id.like_icon);
        ImageView favoriteIcon = view.findViewById(R.id.favorite_icon);
        ImageView shareIcon = view.findViewById(R.id.share_icon);
        ImageView commentIcon = view.findViewById(R.id.comment_icon);
        
        setupActionIcons(likeIcon, favoriteIcon, shareIcon, commentIcon);
        Glide.with(this)
                .load(R.drawable.image1)
                .apply(GlideOptions.circle())
                .into(authorAvatar);
        View.OnClickListener authorClickListener = v -> {
            @OptIn(markerClass = ExperimentalGetImage.class)
            Intent intent = new Intent(getActivity(), LiveActivity.class);
            startActivity(intent);
        };
        authorAvatar.setOnClickListener(authorClickListener);
        authorInfo.setOnClickListener(authorClickListener);
        initializePlayer();
        gestureDetector = new GestureDetector(requireContext(), new GestureListener());
        playerView.setOnTouchListener((v, event) -> {
            // 先处理手势检测，确保点击事件能够被正确捕获
            gestureDetector.onTouchEvent(event);
            handleComplexGesture(event);
            return true;
        });
        
        if (progressBar != null) {
            progressBar.setOnSeekListener(new VideoProgressBar.OnSeekListener() {
                @Override
                public void onSeekStarted() {
                    progressHandler.removeCallbacks(progressRunnable);
                    if (authorDescLayout != null) authorDescLayout.setVisibility(View.GONE);
                    if (actionIconsLayout != null) actionIconsLayout.setVisibility(View.GONE);
                }
                @Override
                public void onSeeking(int progressMs) {
                }
                @Override
                public void onSeekEnded(int progressMs) {
                    if (player != null && progressMs >= 0) {
                        player.seekTo(progressMs);
                        Log.d("VideoFragment", "Seek to: " + progressMs + "ms");
                    }
                    if (authorDescLayout != null) authorDescLayout.setVisibility(View.VISIBLE);
                    if (actionIconsLayout != null) actionIconsLayout.setVisibility(View.VISIBLE);
                    if (player != null && player.isPlaying()) {
                        progressHandler.post(progressRunnable);
                    }
                }
            });
        }
        if (getArguments() != null) {
            videoUrl = getArguments().getString("video_url");
            isFirstVideo = getArguments().getBoolean(ARG_IS_FIRST_VIDEO, false);
            
            if (progressBar != null) {
                progressBar.setVideoUrl(videoUrl);
            }
            prepareVideo();
            extractVideoThumbnails();
        }
        return view;
    }
    
    private void setupActionIcons(ImageView likeIcon, ImageView favoriteIcon, ImageView shareIcon, ImageView commentIcon) {
        if (viewModel != null && videoUrl != null) {
            VideoViewModel.VideoInteraction interaction = viewModel.getInteraction(videoUrl);
            updateIconState(likeIcon, interaction.isLiked(), R.drawable.ic_like_heart_filled, R.drawable.ic_like_heart);
            updateIconState(favoriteIcon, interaction.isFavorited(), R.drawable.ic_favorite_star_filled, R.drawable.ic_favorite_star);
        }
        
        likeIcon.setOnClickListener(v -> {
            if (viewModel != null && videoUrl != null) {
                viewModel.toggleLike(videoUrl);
                VideoViewModel.VideoInteraction interaction = viewModel.getInteraction(videoUrl);
                updateIconState(likeIcon, interaction.isLiked(), R.drawable.ic_like_heart_filled, R.drawable.ic_like_heart);
                Toast.makeText(getContext(), interaction.isLiked() ? "已点赞" : "取消点赞", Toast.LENGTH_SHORT).show();
            }
        });
        
        favoriteIcon.setOnClickListener(v -> {
            if (viewModel != null && videoUrl != null) {
                viewModel.toggleFavorite(videoUrl);
                VideoViewModel.VideoInteraction interaction = viewModel.getInteraction(videoUrl);
                updateIconState(favoriteIcon, interaction.isFavorited(), R.drawable.ic_favorite_star_filled, R.drawable.ic_favorite_star);
                Toast.makeText(getContext(), interaction.isFavorited() ? "已收藏" : "取消收藏", Toast.LENGTH_SHORT).show();
            }
        });
        
        shareIcon.setOnClickListener(v -> {
            Toast.makeText(getContext(), "分享功能", Toast.LENGTH_SHORT).show();
        });
        
        commentIcon.setOnClickListener(v -> {
            Toast.makeText(getContext(), "评论功能", Toast.LENGTH_SHORT).show();
        });
    }
    
    private void updateIconState(ImageView icon, boolean isActive, int activeRes, int inactiveRes) {
        icon.setSelected(isActive);
        icon.setImageResource(isActive ? activeRes : inactiveRes);
    }
    
    private void extractVideoThumbnails() {
        if (videoUrl != null && progressBar != null && getContext() != null) {
            ThumbnailStripCache cache = new ThumbnailStripCache(requireContext());
            
            cache.extractAndCache(requireContext(), videoUrl, new ThumbnailStripCache.OnThumbnailStripReadyListener() {
                @Override
                public void onReady(Bitmap thumbnailStrip) {
                    if (progressBar != null && isAdded()) {
                        Log.d("VideoFragment", "长图已加载，宽度: " + thumbnailStrip.getWidth());
                    }
                }
                
                @Override
                public void onError(Exception e) {
                    Log.e("VideoFragment", "加载长图失败", e);
                }
            });
        }
    }
    @OptIn(markerClass = UnstableApi.class)
    private void initializePlayer() {
        if (player == null) {
            androidx.media3.exoplayer.DefaultLoadControl loadControl = 
                new androidx.media3.exoplayer.DefaultLoadControl.Builder()
                    .setBufferDurationsMs(
                        20,
                        20,
                        20,
                        20)
                    .setPrioritizeTimeOverSizeThresholds(true)
                    .setTargetBufferBytes(-1)
                    .setBackBuffer(0, false)
                    .build();
            
            CacheDataSource.Factory cacheDataSourceFactory = GlobalCacheManager.getInstance(requireContext()).getCacheDataSourceFactory();
            
            player = new ExoPlayer.Builder(requireContext())
                    .setLoadControl(loadControl)
                    .setMediaSourceFactory(new androidx.media3.exoplayer.source.DefaultMediaSourceFactory(cacheDataSourceFactory))
                    .setHandleAudioBecomingNoisy(true)
                    .setPauseAtEndOfMediaItems(false)
                    .setSeekBackIncrementMs(5000)
                    .setSeekForwardIncrementMs(5000)
                    .build();
            
            if (isFirstVideo && videoUrl.equals(MyApplication.getPreloadedVideoUrl())) {
                Log.d("VideoFragment", "首视频加载优化：使用缓存数据源");
            }
            
            playerView.setPlayer(player);
            playerView.setUseController(false);
            
            player.setRepeatMode(Player.REPEAT_MODE_ONE);
            player.setVideoScalingMode(androidx.media3.common.C.VIDEO_SCALING_MODE_SCALE_TO_FIT_WITH_CROPPING);
            player.setPlayWhenReady(false);
            
            player.addListener(new Player.Listener() {
                @Override
                public void onPlaybackStateChanged(int state) {
                    if (state == Player.STATE_READY) {
                        isPrepared = true;
                        startAutoPlay();
                    }
                }
                
                @Override
                public void onIsPlayingChanged(boolean isPlaying) {
                    if (isPlaying) {
                        progressHandler.post(progressRunnable);
                        if (pauseOverlay != null && pauseIcon != null) {
                            pauseOverlay.setVisibility(View.GONE);
                            pauseIcon.setVisibility(View.GONE);
                        }
                    } else {
                        progressHandler.removeCallbacks(progressRunnable);
                        if (pauseOverlay != null && pauseIcon != null) {
                            pauseOverlay.setVisibility(View.VISIBLE);
                            pauseIcon.setVisibility(View.VISIBLE);
                        }
                    }
                    if (progressBar != null) {
                        progressBar.setPlaying(isPlaying);
                    }
                }
                
                @Override
                public void onRenderedFirstFrame() {
                }
            });

            player.addAnalyticsListener(new AnalyticsListener() {
                @Override
                    public void onRenderedFirstFrame(
                            EventTime eventTime,
                            Object output,
                            long renderTimeMs) {

                    // 只统计第一个视频的首帧
                    if (!isFirstVideo || hasRecordedFirstFrame) {
                        return;
                    }
                    hasRecordedFirstFrame = true;

                    // 使用ContentProvider提供的更精确的启动时间
                    long startRealtimeMs = AppStartupTraceProvider.appStartupTime;
                    long duration = SystemClock.elapsedRealtime() - startRealtimeMs;

                    Log.d("VideoFirstFrame", "第一个视频首帧: " + duration + "ms");

                    Toast.makeText(
                            getContext(),
                            "首帧展示: " + duration + "ms",
                            Toast.LENGTH_LONG
                    ).show();
                }
            });
        }
    }

    private static boolean hasRecordedFirstFrame = false;
    private static final String ARG_IS_FIRST_VIDEO = "is_first_video";
    private boolean isFirstVideo = false;
    public void prepareVideo() {
        System.out.printf("QHQHQH");
        if (player != null && videoUrl != null && !isPrepared) {
            try {
                Uri uri = Uri.parse(videoUrl);
                MediaItem mediaItem = MediaItem.fromUri(uri);

                if (isFirstVideo) {
                    player.setMediaItem(mediaItem, 0);

                    player.prepare();
                } else {
                    player.setMediaItem(mediaItem);
                    player.prepare();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    @Override
    public void onResume() {
        super.onResume();
        if (getUserVisibleHint() && isAdded() && isPrepared) {
            resumeVideo();
        }
    }
    @Override
    public void onPause() {
        super.onPause();
        pauseVideo();
        progressHandler.removeCallbacks(progressRunnable);
    }
    
    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        if (isVisibleToUser) {
            if (isResumed() && isAdded() && isPrepared) {
                resumeVideo();
            }
        } else {
            pauseVideo();
        }
    }
    
    @Override
    public void onDestroy() {
        super.onDestroy();
        progressHandler.removeCallbacks(progressRunnable);
        longPressHandler.removeCallbacksAndMessages(null);
        releasePlayer();
    }
    private void releasePlayer() {
        if (player != null) {
            player.stop();
            player.clearMediaItems();
            player.release();
            player = null;
            isPrepared = false;
        }
    }
    public void pauseVideo() {
        if (player != null && player.isPlaying()) {
            player.pause();
        }
        stopProgressUpdate();
    }
    
    public void stopProgressUpdate() {
        if (progressHandler != null) {
            progressHandler.removeCallbacks(progressRunnable);
        }
    }
    public void resumeVideo() {
        if (player != null && !player.isPlaying() && isPrepared &&
            isAdded() && isVisible() && getUserVisibleHint() && isResumed()) {
            try {
                player.play();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    
    public void startAutoPlay() {
        if (player != null && isPrepared && !player.isPlaying()) {
            try {
                player.play();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    
    private boolean handleComplexGesture(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();
        int width = playerView.getWidth();
        float regionWidth = width / 4f;
        
        // 优化区域计算
        int region = (int)(x / regionWidth) + 1;
        region = Math.max(1, Math.min(4, region));
        
        float deltaX = x - initialX;
        float deltaY = y - initialY;
        
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                initialX = x;
                initialY = y;
                isHorizontalSwipe = false;
                isLongPressing = false;
                
                if (region == 1 || region == 4) {
                    longPressHandler.postDelayed(() -> {
                        if (!isHorizontalSwipe) {
                            isLongPressing = true;
                            if (player != null && player.isPlaying()) {
                                player.setPlaybackSpeed(2f);
                                if (progressBar != null) {
                                    progressBar.set2xSpeedPlaying(true);
                                }
                                Toast.makeText(getContext(), "2倍速", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }, 500);
                }
                else if (region == 2 || region == 3) {
                    longPressHandler.postDelayed(() -> {
                        if (!isHorizontalSwipe) {
                            isLongPressing = true;
                            if (getActivity() != null) {
                                getActivity().runOnUiThread(() -> {
                                    showBottomSheet();
                                });
                            }
                        }
                    }, 500);
                }
                break;
                
            case MotionEvent.ACTION_MOVE:
                if (Math.abs(deltaX) > Math.abs(deltaY) && Math.abs(deltaX) > 50) {
                    longPressHandler.removeCallbacksAndMessages(null);
                    
                    if (region == 2 || region == 3 || region == 4) {
                        isHorizontalSwipe = true;
                        
                        if (region == 4 && deltaX < 0) {
                            float swipeDistance = Math.abs(deltaX);
                            float totalDistance = playerView.getWidth();
                            float progress = swipeDistance / totalDistance;
                            progress = Math.min(1f, progress);
                            
                            // 优化动画性能
                            playerView.setTranslationX(deltaX);
                            playerView.setAlpha(1f - progress * 0.7f);
                            float scale = 1f - progress * 0.05f;
                            playerView.setScaleX(scale);
                            playerView.setScaleY(scale);
                        }
                    }
                }
                break;
                
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                longPressHandler.removeCallbacksAndMessages(null);
                if (isLongPressing && player != null) {
                    isLongPressing = false;
                    player.setPlaybackSpeed(1f);
                    if (progressBar != null) {
                        progressBar.set2xSpeedPlaying(false);
                    }
                }
                
                if (isHorizontalSwipe) {
                    float threshold = playerView.getWidth() * 0.3f;
                    
                    if (region == 4 && deltaX > threshold) {
                        // 4区域右滑，打开右侧滑栏进入他人页
                        playerView.animate()
                            .alpha(0f)
                            .translationX(playerView.getWidth())
                            .scaleX(0.9f)
                            .scaleY(0.9f)
                            .setDuration(200)
                            .setInterpolator(new android.view.animation.DecelerateInterpolator())
                            .withEndAction(() -> {
                                pauseVideo();
                                if (getActivity() instanceof MainActivity mainActivity) {
                                    mainActivity.openRightDrawer(videoUrl);
                                }
                                // 重置视图状态
                                playerView.setAlpha(1f);
                                playerView.setTranslationX(0f);
                                playerView.setScaleX(1f);
                                playerView.setScaleY(1f);
                            })
                            .start();
                    } else if (region == 4 && deltaX < -threshold) {
                        // 4区域左滑，进入LiveActivity
                        playerView.animate()
                            .alpha(0f)
                            .translationX(-playerView.getWidth())
                            .scaleX(0.9f)
                            .scaleY(0.9f)
                            .setDuration(200)
                            .setInterpolator(new android.view.animation.DecelerateInterpolator())
                            .withEndAction(() -> {
                                pauseVideo();
                                Intent intent = new Intent(getContext(), LiveActivity.class);
                                startActivity(intent);
                                // 重置视图状态
                                playerView.setAlpha(1f);
                                playerView.setTranslationX(0f);
                                playerView.setScaleX(1f);
                                playerView.setScaleY(1f);
                            })
                            .start();
                    } else if (region == 4) {
                        playerView.animate()
                            .alpha(1f)
                            .translationX(0f)
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(200)
                            .setInterpolator(new android.view.animation.DecelerateInterpolator())
                            .start();
                    }
                    

                }
                
                // 只有在有水平滑动时才返回true，否则返回false让点击事件被处理
                boolean wasHorizontalSwipe = isHorizontalSwipe;
                isHorizontalSwipe = false;
                return wasHorizontalSwipe;
        }
        
        return isHorizontalSwipe;
    }
    private class GestureListener extends GestureDetector.SimpleOnGestureListener {
        @Override
        public boolean onSingleTapUp(MotionEvent e) {
            try {
                if (player != null && isAdded() && isPrepared) {
                    if (player.isPlaying()) {
                        player.pause();
                    } else {
                        player.play();
                    }
                }
            } catch (Exception e1) {
                e1.printStackTrace();
            }
            return true;
        }
        @Override
        public boolean onSingleTapConfirmed(MotionEvent e) {
            // 只处理一次单击事件，避免重复触发
            return false;
        }
        @Override
        public void onLongPress(MotionEvent e) {
            float x = e.getX();
            int width = playerView.getWidth();
            float regionWidth = width / 4f;
            int region = (int)(x / regionWidth) + 1;
            
            if (region == 2 || region == 3) {
                    showBottomSheet();
            }
        }
    }
    private void showBottomSheet() {
        try {
            if (isAdded() && getParentFragmentManager() != null) {
                BottomSheetFragment bottomSheetFragment = BottomSheetFragment.newInstance(videoUrl);
                bottomSheetFragment.show(getParentFragmentManager(), bottomSheetFragment.getTag());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
