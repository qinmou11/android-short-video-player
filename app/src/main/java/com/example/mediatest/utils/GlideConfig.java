package com.example.mediatest.utils;

import android.content.Context;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.cache.DiskLruCacheFactory;
import java.io.File;

public class GlideConfig {

    public static void clearDiskCache(Context context) {
        new Thread(() -> Glide.get(context).clearDiskCache()).start();
    }

    public static void clearMemoryCache(Context context) {
        Glide.get(context).clearMemory();
    }

    public static File getCacheDirectory(Context context) {
        return new File(context.getCacheDir(), "glide-cache");
    }
}
