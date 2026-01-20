package com.example.mediatest.worker;

import static com.example.mediatest.utils.AssetsInitHelper.loadPhotos;
import android.content.Context;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.mediatest.network.response.PexelsResponse;
import com.bumptech.glide.Glide;
import org.json.JSONException;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PreloadPhotosWorker extends Worker {

    public PreloadPhotosWorker(Context context, WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @Override
    public Result doWork() {
        String assetFileName = getInputData().getString("assetFileName");
        if (assetFileName == null) {
            return Result.failure();
        }
        try {
            List<PexelsResponse.PhotoResult> photoResults = loadPhotos(getApplicationContext(), assetFileName);
            ExecutorService executorService = Executors.newFixedThreadPool(4);
            for (PexelsResponse.PhotoResult photoResult : photoResults) {
                executorService.submit(() -> {
                    Glide.with(getApplicationContext())
                            .load(photoResult.getSrc().getSmall())
                            .skipMemoryCache(true)
                            .diskCacheStrategy(DiskCacheStrategy.NONE)
                            .override(200, 200)
                            .centerCrop()
                            .submit();
                });
            }
            return Result.success();
        } catch (IOException | JSONException e) {
            return Result.failure();
        }
    }
}
