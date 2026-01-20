package com.example.mediatest.worker;

import android.content.Context;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class DownloadWatermarkWorker extends Worker {

    public DownloadWatermarkWorker(Context context, WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @Override
    public Result doWork() {
        String watermarkUrl = getInputData().getString("watermarkUrl");
        if (watermarkUrl == null) {
            return Result.failure();
        }
        try {
            OkHttpClient client = new OkHttpClient();
            Request request = new Request.Builder().url(watermarkUrl).build();
            Response response = client.newCall(request).execute();
            byte[] bytes = response.body().bytes();
            File watermarkFile = new File(getApplicationContext().getFilesDir(), "watermark.png");
            try (FileOutputStream fos = new FileOutputStream(watermarkFile)) {
                fos.write(bytes);
                return Result.success();
            } catch (IOException e) {
                return Result.failure();
            }
        } catch (IOException e) {
            return Result.failure();
        }
    }
}
