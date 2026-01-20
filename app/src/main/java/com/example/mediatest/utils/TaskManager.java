package com.example.mediatest.utils;

import android.content.Context;
import androidx.work.Data;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;
import com.example.mediatest.worker.DownloadWatermarkWorker;
import com.example.mediatest.worker.PreloadPhotosWorker;

public class TaskManager {

    public static void downloadWatermark(Context context, String watermarkUrl) {
        Data inputData = new Data.Builder()
                .putString("watermarkUrl", watermarkUrl)
                .build();
        OneTimeWorkRequest downloadWorkRequest = new OneTimeWorkRequest.Builder(DownloadWatermarkWorker.class)
                .setInputData(inputData)
                .build();
        WorkManager.getInstance(context).enqueue(downloadWorkRequest);
    }

    public static void initPhotosFromAssets(Context context, String assetFileName) {
        Data inputData = new Data.Builder()
                .putString("assetFileName", assetFileName)
                .build();
        OneTimeWorkRequest preloadPhotosRequest = new OneTimeWorkRequest.Builder(PreloadPhotosWorker.class)
                .setInputData(inputData)
                .build();
        WorkManager.getInstance(context).enqueue(preloadPhotosRequest);
    }
}
