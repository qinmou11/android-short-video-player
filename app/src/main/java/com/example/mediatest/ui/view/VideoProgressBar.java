package com.example.mediatest.ui.view;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.util.LruCache;
import android.util.Log;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import com.example.mediatest.utils.ThreadPoolManager;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class VideoProgressBar extends View {

    private static final String TAG = "VideoProgressBar";
    private static final int DEFAULT_UNREACHED_COLOR = Color.parseColor("#40FFFFFF");
    private static final int DEFAULT_REACHED_COLOR = Color.parseColor("#FFFFFFFF");
    private static final int PLAYING_REACHED_COLOR = Color.parseColor("#FF40C4FF");
    private static final int PAUSED_REACHED_COLOR = Color.parseColor("#FFFFFFFF");
    private static final int NORMAL_HEIGHT_DP = 3;
    private static final int NORMAL_THUMB_RADIUS_DP = 6;
    private static final int TEXT_SIZE_DP = 12;
    private static final int EXPANDED_HEIGHT_DP = 6;
    private static final int EXPANDED_THUMB_HEIGHT_DP = 8;
    private static final int TIME_COLOR_CURRENT = Color.parseColor("#FF40C4FF");
    private static final int TIME_COLOR_TOTAL = Color.parseColor("#FFFFFFFF");
    private static final int totalPreGeneratedFrames = 10;
    private OnProgressChangeListener progressChangeListener;
    private OnSeekListener seekListener;
    private Paint linePaint;
    private Paint thumbPaint;
    private Paint textPaint;
    private Paint borderPaint;
    private int unreachedColor;
    private int reachedColor;
    private float currentHeight;
    private float currentThumbSize;
    private boolean isDragging = false;
    private boolean isPlaying = false;
    private boolean is2xSpeedPlaying = false;
    private float dragStartX;
    private int dragStartMs;
    private int currentMs = 0;
    private int durationMs = 10000;
    private LruCache<Integer, Bitmap> frameCache;
    private Bitmap thumbnailStripBitmap;
    private String videoUrl;
    private Context context;
    private float hotZoneTop;
    private float hotZoneBottom;
    private List<Bitmap> preGeneratedFrames = new ArrayList<>();
    private boolean isPreGenerated = false;
    private Bitmap currentFramePreview;
    private ValueAnimator heightAnimator;
    private ValueAnimator thumbAnimator;
    private float thumbCenterX;
    private float capsuleWidth = dp(60f);
    private float capsuleHeight = dp(30f);
    private int previewWidth = (int) dp(120f);
    private float videoAspectRatio = 16f / 9f;
    private float padding = dp(12f);
    private float textHeight = dp(20f);
    private float textPadding = dp(8f);
    private float bubbleY;
    private float videoRatio = 16f / 9f;
    private float textY;

    public interface OnProgressChangeListener {

        void onProgressChanged(int progress, boolean fromUser);
    }

    public interface OnSeekListener {

        void onSeekStarted();

        void onSeeking(int progress);

        void onSeekEnded(int progress);
    }

    public void setOnProgressChangeListener(OnProgressChangeListener listener) {
        this.progressChangeListener = listener;
    }

    public void setOnSeekListener(OnSeekListener listener) {
        this.seekListener = listener;
    }

    public VideoProgressBar(Context context) {
        this(context, null);
    }

    public VideoProgressBar(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public VideoProgressBar(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        this.context = context;
        linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        linePaint.setStrokeCap(Paint.Cap.ROUND);
        thumbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        thumbPaint.setColor(Color.WHITE);
        thumbPaint.setStyle(Paint.Style.FILL);
        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setTextSize(dp(TEXT_SIZE_DP));
        borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        borderPaint.setColor(0xFFFFFFFF);
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(dp(1f));
        unreachedColor = DEFAULT_UNREACHED_COLOR;
        reachedColor = DEFAULT_REACHED_COLOR;
        currentHeight = dp(NORMAL_HEIGHT_DP);
        currentThumbSize = dp(NORMAL_THUMB_RADIUS_DP);
        frameCache = new LruCache<>(10);
        setLayerType(LAYER_TYPE_HARDWARE, null);
    }

    private float dp(float dp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp,
                getResources().getDisplayMetrics());
    }

    @Override
    @SuppressLint("ClickableViewAccessibility")
    public boolean onTouchEvent(MotionEvent event) {
        float touchX = event.getX();
        float touchY = event.getY();
        int width = getWidth();
        int height = getHeight();
        int progressWidth = width - getPaddingLeft() - getPaddingRight();
        float progressY = height - getPaddingBottom() - currentHeight;
        float hotZoneTop = progressY - dp(40f);
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            if (touchY < hotZoneTop || touchY > (float) height) {
                return false;
            }
        }
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                isDragging = true;
                dragStartX = touchX;
                dragStartMs = currentMs;
                getParent().requestDisallowInterceptTouchEvent(true);
                if (seekListener != null) {
                    seekListener.onSeekStarted();
                }
                startExpandAnimation();
                break;
            case MotionEvent.ACTION_MOVE:
                if (isDragging) {
                    float deltaX = touchX - dragStartX;
                    updateDragProgressRelative(deltaX, progressWidth);
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                if (isDragging) {
                    isDragging = false;
                    getParent().requestDisallowInterceptTouchEvent(false);
                    if (seekListener != null) {
                        seekListener.onSeekEnded(currentMs);
                    }
                    startShrinkAnimation();
                }
                break;
        }
        return true;
    }

    private void updateDragProgressRelative(float deltaX, int progressWidth) {
        float deltaRatio = deltaX / progressWidth;
        int deltaMs = (int) (deltaRatio * durationMs);
        currentMs = dragStartMs + deltaMs;
        currentMs = Math.max(0, Math.min(currentMs, durationMs));
        float ratio = (float) currentMs / durationMs;
        updateCurrentFramePreview(ratio);
        if (seekListener != null) {
            seekListener.onSeeking(currentMs);
        }
        if (progressChangeListener != null) {
            progressChangeListener.onProgressChanged(currentMs, true);
        }
        invalidate();
    }

    public void setPlaying(boolean isPlaying) {
        this.isPlaying = isPlaying;
        this.reachedColor = isPlaying ? PLAYING_REACHED_COLOR : PAUSED_REACHED_COLOR;
        invalidate();
    }

    public void updatePlaybackProgress(int currentMs, int durationMs) {
        if (!isDragging) {
            this.currentMs = currentMs;
            this.durationMs = Math.max(1, durationMs);
            invalidate();
        }
    }

    public void set2xSpeedPlaying(boolean is2xSpeed) {
        this.is2xSpeedPlaying = is2xSpeed;
        invalidate();
    }

    public void setThumbnailStripBitmap(Bitmap bitmap) {
        if (this.thumbnailStripBitmap != null && !this.thumbnailStripBitmap.isRecycled()) {
            this.thumbnailStripBitmap.recycle();
        }
        this.thumbnailStripBitmap = bitmap;
        invalidate();
    }

    public void setVideoUrl(String videoUrl) {
        this.videoUrl = videoUrl;
        loadThumbnailStripFromAssets();
        loadPreviewFramesFromAssets();
    }

    private void loadThumbnailStripFromAssets() {
        ThreadPoolManager.getInstance().executeIO(() -> {
            try {
                InputStream is = context.getAssets().open("thumbnails/long/long_preview.jpg");
                Bitmap bitmap = BitmapFactory.decodeStream(is);
                is.close();
                if (bitmap != null) {
                    thumbnailStripBitmap = bitmap;
                    ThreadPoolManager.getInstance().runOnMainThread(this::invalidate);
                }
            } catch (Exception e) {
            }
        });
    }

    private void loadPreviewFramesFromAssets() {
        ThreadPoolManager.getInstance().executeIO(() -> {
            try {
                InputStream is = context.getAssets().open("thumbnails/thumb20/thumb_01.jpg");
                Bitmap firstFrame = BitmapFactory.decodeStream(is);
                is.close();
                if (firstFrame != null) {
                    float videoRatio = (float) firstFrame.getWidth() / firstFrame.getHeight();
                    int previewWidth = (int) dp(120f);
                    int previewHeight = (int) (previewWidth / videoRatio);
                    Bitmap scaledFrame = Bitmap.createScaledBitmap(firstFrame, previewWidth, previewHeight, true);
                    currentFramePreview = scaledFrame;
                    frameCache.put(0, scaledFrame);
                    firstFrame.recycle();
                    preloadAllPreviewFrames();
                    ThreadPoolManager.getInstance().runOnMainThread(this::invalidate);
                }
            } catch (Exception e) {
            }
        });
    }

    private void preloadAllPreviewFrames() {
        try {
            for (int i = 1; i <= 20; i++) {
                String fileName = String.format("thumbnails/thumb20/thumb_%02d.jpg", i);
                InputStream is = context.getAssets().open(fileName);
                Bitmap frame = BitmapFactory.decodeStream(is);
                is.close();
                if (frame != null) {
                    float videoRatio = (float) frame.getWidth() / frame.getHeight();
                    int previewWidth = (int) dp(120f);
                    int previewHeight = (int) (previewWidth / videoRatio);
                    Bitmap scaledFrame = Bitmap.createScaledBitmap(frame, previewWidth, previewHeight, true);
                    preGeneratedFrames.add(scaledFrame);
                    int timeMs = (i - 1) * (durationMs / 20);
                    frameCache.put(timeMs, scaledFrame);
                    frame.recycle();
                } else {
                    preGeneratedFrames.add(null);
                }
            }
            isPreGenerated = true;
        } catch (Exception e) {
        }
    }

    private void updateCurrentFramePreview(float ratio) {
        long currentTimeMs = (long) (ratio * durationMs);
        long cacheKey = currentTimeMs / 100 * 100;
        Bitmap cachedFrame = frameCache.get((int) cacheKey);
        if (cachedFrame != null && !cachedFrame.isRecycled()) {
            currentFramePreview = cachedFrame;
            return;
        }
        if (!preGeneratedFrames.isEmpty()) {
            int frameIndex = (int) (ratio * (preGeneratedFrames.size() - 1));
            frameIndex = Math.max(0, Math.min(frameIndex, preGeneratedFrames.size() - 1));
            Bitmap preGeneratedFrame = preGeneratedFrames.get(frameIndex);
            if (preGeneratedFrame != null && !preGeneratedFrame.isRecycled()) {
                currentFramePreview = preGeneratedFrame;
                frameCache.put((int) cacheKey, preGeneratedFrame);
                return;
            }
        }
    }

    private void startExpandAnimation() {
        if (heightAnimator != null) {
            heightAnimator.cancel();
        }
        if (thumbAnimator != null) {
            thumbAnimator.cancel();
        }
        heightAnimator = ValueAnimator.ofFloat(currentHeight, dp(EXPANDED_HEIGHT_DP));
        heightAnimator.setInterpolator(new DecelerateInterpolator());
        heightAnimator.addUpdateListener(anim -> {
            currentHeight = (float) anim.getAnimatedValue();
        });
        heightAnimator.start();
        thumbAnimator = ValueAnimator.ofFloat(currentThumbSize, dp(EXPANDED_THUMB_HEIGHT_DP));
        thumbAnimator.setDuration(200);
        thumbAnimator.setInterpolator(new DecelerateInterpolator());
        thumbAnimator.addUpdateListener(anim -> {
            currentThumbSize = (float) anim.getAnimatedValue();
        });
        thumbAnimator.start();
    }

    private void startShrinkAnimation() {
        if (heightAnimator != null) {
            heightAnimator.cancel();
        }
        if (thumbAnimator != null) {
            thumbAnimator.cancel();
        }
        heightAnimator = ValueAnimator.ofFloat(currentHeight, dp(NORMAL_HEIGHT_DP));
        heightAnimator.setInterpolator(new DecelerateInterpolator());
        heightAnimator.addUpdateListener(anim -> {
            currentHeight = (float) anim.getAnimatedValue();
        });
        heightAnimator.start();
        thumbAnimator = ValueAnimator.ofFloat(currentThumbSize, dp(NORMAL_THUMB_RADIUS_DP));
        thumbAnimator.setDuration(200);
        thumbAnimator.setInterpolator(new DecelerateInterpolator());
        thumbAnimator.addUpdateListener(anim -> {
            currentThumbSize = (float) anim.getAnimatedValue();
        });
        thumbAnimator.addListener(new android.animation.Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(android.animation.Animator animation) {
            }

            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                currentHeight = dp(NORMAL_HEIGHT_DP);
                currentThumbSize = dp(NORMAL_THUMB_RADIUS_DP);
                invalidate();
            }

            @Override
            public void onAnimationCancel(android.animation.Animator animation) {
                currentHeight = dp(NORMAL_HEIGHT_DP);
                currentThumbSize = dp(NORMAL_THUMB_RADIUS_DP);
            }

            @Override
            public void onAnimationRepeat(android.animation.Animator animation) {
            }
        });
        thumbAnimator.start();
    }

    @Override
    @SuppressLint("DrawAllocation")
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();
        int progressBarWidth = width - getPaddingLeft() - getPaddingRight();
        float ratio = durationMs > 0 ? (currentMs * 1.0f / durationMs) : 0f;
        float progressY = height - getPaddingBottom() - currentHeight;
        thumbCenterX = getPaddingLeft() + progressBarWidth * ratio;
        linePaint.setColor(unreachedColor);
        linePaint.setStrokeWidth(currentHeight);
        canvas.drawLine(
                getPaddingLeft(),
                progressY,
                getPaddingLeft() + progressBarWidth,
                progressY,
                linePaint
        );
        linePaint.setColor(reachedColor);
        canvas.drawLine(
                getPaddingLeft(),
                progressY,
                getPaddingLeft() + progressBarWidth * ratio,
                progressY,
                linePaint
        );
        if (isDragging) {
            thumbPaint.setColor(Color.parseColor("#FF40C4FF"));
            canvas.drawCircle(thumbCenterX, progressY, currentThumbSize, thumbPaint);
        } else {
            thumbPaint.setColor(Color.parseColor("#FFFFFFFF"));
            canvas.drawCircle(thumbCenterX, progressY, currentThumbSize, thumbPaint);
        }
        drawTimeText(canvas, progressY);
        if (is2xSpeedPlaying) {
            draw2xSpeedIndicator(canvas, progressY);
        }
        if (isDragging) {
            float thumbnailHeight = dp(60f);
            float thumbnailY = progressY - currentHeight - dp(35f) - thumbnailHeight;
            drawThumbnailStrip(canvas, progressY, ratio, progressBarWidth, thumbnailY, thumbnailHeight);
            drawBubble(canvas, thumbCenterX, progressY, thumbnailY, thumbnailHeight);
        }
    }

    private void drawTimeText(Canvas canvas, float progressY) {
        String currentTime = formatTime(currentMs);
        String totalTime = formatTime(durationMs);
        textPaint.setColor(TIME_COLOR_CURRENT);
        float currentWidth = textPaint.measureText(currentTime);
        canvas.drawText(currentTime, getPaddingLeft(), progressY - currentHeight - dp(8f), textPaint);
        canvas.drawText("/", getPaddingLeft() + currentWidth + dp(2f),
                progressY - currentHeight - dp(8f), textPaint);
        textPaint.setColor(TIME_COLOR_TOTAL);
        canvas.drawText(totalTime,
                getPaddingLeft() + currentWidth + dp(2f) + textPaint.measureText("/") + dp(2f),
                progressY - currentHeight - dp(8f), textPaint);
    }

    private String formatTime(int ms) {
        int seconds = (ms / 1000) % 60;
        int minutes = (ms / 1000) / 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    private void draw2xSpeedIndicator(Canvas canvas, float progressY) {
        String currentTime = formatTime(currentMs);
        String totalTime = formatTime(durationMs);
        String timeStr = currentTime + "/" + totalTime;
        float timeWidth = textPaint.measureText(timeStr);
        Paint indicatorBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        indicatorBgPaint.setStyle(Paint.Style.FILL);
        indicatorBgPaint.setColor(Color.parseColor("#80FF40C4"));
        String indicatorText = "2倍速";
        Paint indicatorTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        indicatorTextPaint.setTextSize(dp(11f));
        indicatorTextPaint.setFakeBoldText(true);
        indicatorTextPaint.setColor(Color.parseColor("#FFFFFFFF"));
        float indicatorTextWidth = indicatorTextPaint.measureText(indicatorText);
        float indicatorHeight = dp(18f);
        float indicatorWidth = indicatorTextWidth + dp(12f);
        float indicatorX = getPaddingLeft() + timeWidth + dp(12f);
        float indicatorY = progressY - currentHeight - dp(10f) - indicatorHeight;
        RectF indicatorRect = new RectF(
                indicatorX,
                indicatorY,
                indicatorX + indicatorWidth,
                indicatorY + indicatorHeight
        );
        canvas.drawRoundRect(indicatorRect, dp(9f), dp(9f), indicatorBgPaint);
        float textX = indicatorX + dp(6f);
        textY = indicatorY + indicatorHeight / 2 + indicatorTextPaint.getTextSize() / 2 - dp(2f);
        canvas.drawText(indicatorText, textX, textY, indicatorTextPaint);
    }

    private void drawThumbnailStrip(Canvas canvas, float progressY, float ratio, int progressBarWidth, float thumbnailY, float thumbnailHeight) {
        Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bgPaint.setStyle(Paint.Style.FILL);
        bgPaint.setColor(Color.parseColor("#80000000"));
        RectF thumbnailRect = new RectF(
                getPaddingLeft(),
                thumbnailY - dp(4f),
                getPaddingLeft() + progressBarWidth,
                thumbnailY + thumbnailHeight + dp(4f)
        );
        canvas.drawRoundRect(thumbnailRect, dp(6f), dp(6f), bgPaint);
        if (thumbnailStripBitmap != null && !thumbnailStripBitmap.isRecycled()) {
            int stripWidth = thumbnailStripBitmap.getWidth();
            int stripHeight = thumbnailStripBitmap.getHeight();
            float originalRatio = (float) stripWidth / stripHeight;
            float targetWidth = thumbnailHeight * originalRatio;
            float visibleWidth = stripWidth;
            float scrollRange = targetWidth - progressBarWidth;
            float leftX = ratio * scrollRange;
            if (leftX < 0) {
                leftX = 0;
            }
            if (leftX > scrollRange) {
                leftX = scrollRange;
            }
            Rect srcRect = new Rect(
                    (int) (leftX * (stripWidth / targetWidth)),
                    0,
                    (int) ((leftX + progressBarWidth) * (stripWidth / targetWidth)),
                    stripHeight
            );
            float dstLeft = getPaddingLeft();
            float dstRight = dstLeft + progressBarWidth;
            RectF dstRect = new RectF(
                    dstLeft,
                    thumbnailY,
                    dstRight,
                    thumbnailY + thumbnailHeight
            );
            Paint imgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            imgPaint.setFilterBitmap(true);
            canvas.drawBitmap(thumbnailStripBitmap, srcRect, dstRect, imgPaint);
        } else {
            int segmentCount = 10;
            float segmentWidth = (progressBarWidth - dp(8f)) / segmentCount;
            Paint gradientPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            for (int i = 0; i < segmentCount; i++) {
                int alpha = 60 + (i * 15);
                gradientPaint.setColor(Color.argb(alpha, 200, 200, 200));
                canvas.drawRect(
                        getPaddingLeft() + dp(4f) + i * segmentWidth,
                        thumbnailY + dp(2f),
                        getPaddingLeft() + dp(4f) + (i + 1) * segmentWidth - dp(2f),
                        thumbnailY + thumbnailHeight - dp(2f),
                        gradientPaint
                );
            }
        }
        Paint linePaint2 = new Paint(Paint.ANTI_ALIAS_FLAG);
        linePaint2.setStrokeWidth(dp(3f));
        linePaint2.setStyle(Paint.Style.STROKE);
        linePaint2.setColor(Color.parseColor("#FF40C4FF"));
        float indicatorX = getPaddingLeft() + progressBarWidth * ratio;
        canvas.drawLine(indicatorX, thumbnailY - dp(2f), indicatorX, thumbnailY + thumbnailHeight + dp(2f), linePaint2);
        android.graphics.Path trianglePath = new android.graphics.Path();
        trianglePath.moveTo(indicatorX, thumbnailY - dp(2f));
        trianglePath.lineTo(indicatorX - dp(5f), thumbnailY - dp(8f));
        trianglePath.lineTo(indicatorX + dp(5f), thumbnailY - dp(8f));
        trianglePath.close();
        linePaint2.setStyle(Paint.Style.FILL);
        canvas.drawPath(trianglePath, linePaint2);
    }

    private void drawBubble(Canvas canvas, float thumbX, float progressY, float thumbnailY, float thumbnailHeight) {
        float fixedBubbleHeight = dp(150f);
        bubbleY = thumbnailY - fixedBubbleHeight - dp(10f);
        if (currentFramePreview != null && !currentFramePreview.isRecycled()) {
            videoRatio = (float) currentFramePreview.getWidth() / currentFramePreview.getHeight();
        }
        float previewHeight = fixedBubbleHeight - padding * 2 - textHeight - textPadding;
        float previewWidth = previewHeight * videoRatio;
        float bubbleWidth = previewWidth + padding * 2;
        if (bubbleY < getPaddingTop() + dp(10f)) {
            bubbleY = getPaddingTop() + dp(10f);
        }
        float bubbleX = thumbX;
        if (bubbleX - bubbleWidth / 2 < getPaddingLeft()) {
            bubbleX = getPaddingLeft() + bubbleWidth / 2;
        }
        if (bubbleX + bubbleWidth / 2 > getWidth() - getPaddingRight()) {
            bubbleX = getWidth() - getPaddingRight() - bubbleWidth / 2;
        }
        Paint bubblePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bubblePaint.setStyle(Paint.Style.FILL);
        bubblePaint.setShadowLayer(dp(8f), 0, dp(4f), 0xAA000000);
        RectF bubbleRect = new RectF(
                bubbleX - bubbleWidth / 2,
                bubbleY,
                bubbleX + bubbleWidth / 2,
                bubbleY + fixedBubbleHeight
        );
        canvas.drawRoundRect(bubbleRect, dp(12f), dp(12f), bubblePaint);
        android.graphics.Path trianglePath = new android.graphics.Path();
        float triangleTop = bubbleY + fixedBubbleHeight;
        trianglePath.moveTo(bubbleX, triangleTop);
        trianglePath.lineTo(bubbleX - dp(8f), triangleTop + dp(12f));
        trianglePath.lineTo(bubbleX + dp(8f), triangleTop + dp(12f));
        trianglePath.close();
        canvas.drawPath(trianglePath, bubblePaint);
        RectF previewRect = new RectF(
                bubbleX - previewWidth / 2,
                bubbleY + padding,
                bubbleX + previewWidth / 2,
                bubbleY + padding + previewHeight
        );
        if (currentFramePreview != null && !currentFramePreview.isRecycled()) {
            Paint imgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            imgPaint.setFilterBitmap(true);
            Rect srcRect = new Rect(0, 0, currentFramePreview.getWidth(), currentFramePreview.getHeight());
            canvas.drawBitmap(currentFramePreview, srcRect, previewRect, imgPaint);
            Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            borderPaint.setColor(Color.parseColor("#80FFFFFF"));
            borderPaint.setStyle(Paint.Style.STROKE);
            borderPaint.setStrokeWidth(dp(1f));
            canvas.drawRoundRect(previewRect, dp(4f), dp(4f), borderPaint);
        } else {
            Paint previewPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            previewPaint.setColor(Color.parseColor("#40FFFFFF"));
            canvas.drawRoundRect(previewRect, dp(4f), dp(4f), previewPaint);
        }
        Paint timePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        timePaint.setTextAlign(Paint.Align.CENTER);
        timePaint.setFakeBoldText(true);
        timePaint.setColor(Color.parseColor("#FFFFFFFF"));
        timePaint.setTextSize(dp(12f));
        String timeText = formatTime(currentMs);
        float textY = bubbleY + padding + previewHeight + dp(16f);
        canvas.drawText(timeText, bubbleX, textY, timePaint);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (heightAnimator != null) {
            heightAnimator.cancel();
        }
        if (thumbAnimator != null) {
            thumbAnimator.cancel();
        }
        if (thumbnailStripBitmap != null && !thumbnailStripBitmap.isRecycled()) {
            thumbnailStripBitmap.recycle();
            thumbnailStripBitmap = null;
        }
        if (preGeneratedFrames != null) {
            List<Bitmap> preGeneratedCopy = new ArrayList<>(preGeneratedFrames);
            for (Bitmap bitmap : preGeneratedCopy) {
                if (bitmap != null && !bitmap.isRecycled()) {
                    bitmap.recycle();
                }
            }
            preGeneratedFrames.clear();
        }
        if (currentFramePreview != null && !currentFramePreview.isRecycled()) {
            currentFramePreview.recycle();
            currentFramePreview = null;
        }
    }
}
