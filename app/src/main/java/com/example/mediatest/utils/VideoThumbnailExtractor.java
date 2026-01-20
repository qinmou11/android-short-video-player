package com.example.mediatest.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.AsyncTask;
import android.util.Log;
import java.util.ArrayList;
import java.util.List;

public class VideoThumbnailExtractor {

    private static final String TAG = "ThumbnailExtractor";
    private static final int THUMBNAIL_WIDTH = 120;

    public interface OnThumbnailsExtractedListener {

        void onThumbnailsExtracted(List<Bitmap> thumbnails);

        void onError(Exception e);
    }

    public static void extractThumbnailsAsync(Context context, String videoUri, int frameCount, OnThumbnailsExtractedListener listener) {
        ThreadPoolManager.getInstance().executeIO(() -> {
            List<Bitmap> thumbnails = new ArrayList<>();
            MediaMetadataRetriever retriever = new MediaMetadataRetriever();
            Exception error = null;
            try {
                retriever.setDataSource(videoUri);
                if (frameCount == 1) {
                    Bitmap frame = retriever.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
                    if (frame != null) {
                        Bitmap scaled = Bitmap.createScaledBitmap(frame, THUMBNAIL_WIDTH,
                                (int) (THUMBNAIL_WIDTH * (float) frame.getHeight() / frame.getWidth()), false);
                        thumbnails.add(scaled);
                        if (scaled != frame) {
                            frame.recycle();
                        }
                    }
                } else {
                    String durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
                    if (durationStr != null) {
                        long duration = Long.parseLong(durationStr);
                        long interval = duration / (frameCount + 1);
                        for (int i = 1; i <= frameCount; i++) {
                            long timeUs = interval * i;
                            Bitmap frame = retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
                            if (frame != null) {
                                Bitmap scaled = Bitmap.createScaledBitmap(frame, THUMBNAIL_WIDTH,
                                        (int) (THUMBNAIL_WIDTH * (float) frame.getHeight() / frame.getWidth()), false);
                                thumbnails.add(scaled);
                                if (scaled != frame) {
                                    frame.recycle();
                                }
                            }
                        }
                    }
                }
            } catch (Exception e) {
                error = e;
            } finally {
                try {
                    retriever.release();
                } catch (Exception e) {
                }
            }
            final List<Bitmap> finalThumbnails = thumbnails;
            final Exception finalError = error;
            ThreadPoolManager.getInstance().runOnMainThread(() -> {
                if (finalError != null && listener != null) {
                    listener.onError(finalError);
                } else if (listener != null) {
                    listener.onThumbnailsExtracted(finalThumbnails);
                }
            });
        });
    }

    public static void getFrameAtTime(String videoUri, long timeMs, OnThumbnailsExtractedListener listener) {
        ThreadPoolManager.getInstance().executeIO(() -> {
            MediaMetadataRetriever retriever = null;
            Bitmap frame = null;
            Exception error = null;
            try {
                retriever = new MediaMetadataRetriever();
                retriever.setDataSource(videoUri);
                frame = retriever.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC);
                if (frame != null) {
                    Bitmap scaled = Bitmap.createScaledBitmap(frame, THUMBNAIL_WIDTH,
                            (int) (THUMBNAIL_WIDTH * (float) frame.getHeight() / frame.getWidth()), false);
                    if (scaled != frame) {
                        frame.recycle();
                    }
                    frame = scaled;
                }
            } catch (Exception e) {
                error = e;
            } finally {
                if (retriever != null) {
                    try {
                        retriever.release();
                    } catch (Exception e) {
                    }
                }
            }
            final Bitmap finalFrame = frame;
            final Exception finalError = error;
            ThreadPoolManager.getInstance().runOnMainThread(() -> {
                if (finalError != null && listener != null) {
                    listener.onError(finalError);
                } else if (listener != null && finalFrame != null) {
                    List<Bitmap> list = new ArrayList<>();
                    list.add(finalFrame);
                    listener.onThumbnailsExtracted(list);
                }
            });
        });
    }
}
