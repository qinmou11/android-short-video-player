package com.example.mediatest.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.media.MediaMetadataRetriever;
import android.util.Log;
import java.io.File;
import java.io.FileOutputStream;
import java.security.MessageDigest;
import java.util.List;

public class ThumbnailStripCache {

    private static final String TAG = "ThumbnailStripCache";
    private static final String CACHE_DIR_NAME = "thumbnail_strips";
    private static final Bitmap.Config BITMAP_CONFIG = Bitmap.Config.ARGB_8888;
    private static final Bitmap.Config DECODE_CONFIG = Bitmap.Config.ARGB_8888;
    private static final int THUMBNAIL_COUNT = 10;
    private static final int JPEG_QUALITY = 85;
    private final File cacheDir;

    public ThumbnailStripCache(Context context) {
        File externalCacheDir = context.getExternalCacheDir();
        cacheDir = externalCacheDir != null
                ? new File(externalCacheDir, CACHE_DIR_NAME)
                : new File(context.getCacheDir(), CACHE_DIR_NAME);
        if (!cacheDir.exists() && !cacheDir.mkdirs()) {
        }
    }

    private String generateCacheKey(String videoUrl) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(videoUrl.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return String.valueOf(videoUrl.hashCode());
        }
    }

    public boolean isCached(String videoUrl) {
        String cacheKey = generateCacheKey(videoUrl);
        File cacheFile = new File(cacheDir, cacheKey + ".jpg");
        if (cacheFile.exists()) {
            return true;
        }
        cacheFile = new File(cacheDir, cacheKey + ".png");
        return cacheFile.exists();
    }

    private File getCacheFile(String videoUrl) {
        String cacheKey = generateCacheKey(videoUrl);
        File cacheFile = new File(cacheDir, cacheKey + ".jpg");
        if (cacheFile.exists()) {
            return cacheFile;
        }
        cacheFile = new File(cacheDir, cacheKey + ".png");
        return cacheFile.exists() ? cacheFile : null;
    }

    public String saveThumbnailStrip(String videoUrl, List<Bitmap> thumbnails) {
        if (thumbnails == null || thumbnails.isEmpty()) {
            return null;
        }
        try {
            Bitmap longBitmap = generateLongBitmap(thumbnails);
            if (longBitmap == null) {
                return null;
            }
            String cacheKey = generateCacheKey(videoUrl);
            File cacheFile = new File(cacheDir, cacheKey + ".jpg");
            saveBitmapToFile(longBitmap, cacheFile);
            return cacheFile.getAbsolutePath();
        } catch (Exception e) {
            return null;
        }
    }

    public Bitmap loadThumbnailStrip(String videoUrl) {
        try {
            File cacheFile = getCacheFile(videoUrl);
            if (cacheFile == null) {
                return null;
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inPreferredConfig = DECODE_CONFIG;
            options.inBitmap = null;
            options.inPurgeable = true;
            options.inInputShareable = true;
            Bitmap bitmap = BitmapFactory.decodeFile(cacheFile.getAbsolutePath(), options);
            if (bitmap != null) {
            }
            return bitmap;
        } catch (Exception e) {
            return null;
        }
    }

    public void extractAndCache(Context context, String videoUrl, OnThumbnailStripReadyListener listener) {
        Bitmap cachedBitmap = loadThumbnailStrip(videoUrl);
        if (cachedBitmap != null) {
            notifyReadyOnMainThread(listener, cachedBitmap);
            return;
        }
        ThreadPoolManager.getInstance().executeIO(() -> {
            extractFirstFramePriority(context, videoUrl, listener);
            extractFullThumbnailsAsync(context, videoUrl);
        });
    }

    public float getVideoAspectRatio(String videoUrl) {
        MediaMetadataRetriever retriever = null;
        try {
            retriever = new MediaMetadataRetriever();
            retriever.setDataSource(videoUrl);
            String widthStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH);
            String heightStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT);
            if (widthStr != null && heightStr != null) {
                int videoWidth = Integer.parseInt(widthStr);
                int videoHeight = Integer.parseInt(heightStr);
                if (videoHeight > 0) {
                    return (float) videoWidth / videoHeight;
                }
            }
        } catch (Exception e) {
        } finally {
            if (retriever != null) {
                try {
                    retriever.release();
                } catch (Exception e) {
                }
            }
        }
        return 1.0f;
    }

    private void extractFirstFramePriority(Context context, String videoUrl, OnThumbnailStripReadyListener listener) {
        try {
            VideoThumbnailExtractor.getFrameAtTime(videoUrl, 0,
                    new VideoThumbnailExtractor.OnThumbnailsExtractedListener() {
                @Override
                public void onThumbnailsExtracted(List<Bitmap> thumbnails) {
                    if (thumbnails != null && !thumbnails.isEmpty()) {
                        Bitmap firstFrame = thumbnails.get(0);
                        if (firstFrame != null) {
                            notifyReadyOnMainThread(listener, firstFrame);
                        }
                    }
                }

                @Override
                public void onError(Exception e) {
                }
            }
            );
        } catch (Exception e) {
        }
    }

    private void extractFullThumbnailsAsync(Context context, String videoUrl) {
        try {
            VideoThumbnailExtractor.extractThumbnailsAsync(
                    context,
                    videoUrl,
                    THUMBNAIL_COUNT,
                    new VideoThumbnailExtractor.OnThumbnailsExtractedListener() {
                @Override
                public void onThumbnailsExtracted(List<Bitmap> thumbnails) {
                    try {
                        Bitmap longBitmap = generateLongBitmap(thumbnails);
                        if (longBitmap != null) {
                            saveThumbnailStripToFile(videoUrl, longBitmap);
                        }
                    } catch (Exception e) {
                    }
                }

                @Override
                public void onError(Exception e) {
                }
            }
            );
        } catch (Exception e) {
        }
    }

    private void notifyReadyOnMainThread(OnThumbnailStripReadyListener listener, Bitmap bitmap) {
        if (listener != null) {
            ThreadPoolManager.getInstance().runOnMainThread(() -> {
                listener.onReady(bitmap);
            });
        }
    }

    private Bitmap generateLongBitmap(List<Bitmap> thumbnails) {
        if (thumbnails == null || thumbnails.isEmpty()) {
            return null;
        }
        try {
            int singleWidth = thumbnails.get(0).getWidth();
            int singleHeight = thumbnails.get(0).getHeight();
            int totalWidth = singleWidth * thumbnails.size();
            Bitmap longBitmap = Bitmap.createBitmap(totalWidth, singleHeight, BITMAP_CONFIG);
            Canvas canvas = new Canvas(longBitmap);
            for (int i = 0; i < thumbnails.size(); i++) {
                Bitmap thumbnail = thumbnails.get(i);
                if (thumbnail != null && !thumbnail.isRecycled()) {
                    canvas.drawBitmap(thumbnail, i * singleWidth, 0, null);
                }
            }
            return longBitmap;
        } catch (Exception e) {
            return null;
        }
    }

    private void saveThumbnailStripToFile(String videoUrl, Bitmap longBitmap) {
        if (longBitmap == null) {
            return;
        }
        String cacheKey = generateCacheKey(videoUrl);
        File cacheFile = new File(cacheDir, cacheKey + ".jpg");
        saveBitmapToFile(longBitmap, cacheFile);
    }

    private void saveBitmapToFile(Bitmap bitmap, File file) {
        ThreadPoolManager.getInstance().executeIO(() -> {
            try (FileOutputStream fos = new FileOutputStream(file)) {
                bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, fos);
                fos.flush();
            } catch (Exception e) {
            }
        });
    }

    public void clearCache() {
        ThreadPoolManager.getInstance().executeIO(() -> {
            try {
                File[] files = cacheDir.listFiles();
                if (files != null) {
                    int deletedCount = 0;
                    for (File file : files) {
                        if (file.delete()) {
                            deletedCount++;
                        }
                    }
                }
            } catch (Exception e) {
            }
        });
    }

    public long getCacheSize() {
        long size = 0;
        File[] files = cacheDir.listFiles();
        if (files != null) {
            for (File file : files) {
                size += file.length();
            }
        }
        return size;
    }

    private void notifyError(OnThumbnailStripReadyListener listener, Exception e) {
        if (listener != null) {
            ThreadPoolManager.getInstance().runOnMainThread(() -> {
                listener.onError(e);
            });
        }
    }

    public interface OnThumbnailStripReadyListener {

        void onReady(Bitmap thumbnailStrip);

        void onError(Exception e);
    }
}
