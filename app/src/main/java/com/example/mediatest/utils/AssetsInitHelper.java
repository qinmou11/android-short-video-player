package com.example.mediatest.utils;

import android.content.Context;
import android.content.res.AssetManager;
import android.util.Log;
import com.bumptech.glide.Glide;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import com.example.mediatest.network.response.PexelsResponse.*;

public class AssetsInitHelper {

    private static final String TAG = "AssetsInitHelper";
    private static final ExecutorService executorService = Executors.newFixedThreadPool(5);

    public static void downloadWatermark(Context context, String watermarkUrl) {
        new Thread(() -> {
            try {
                OkHttpClient client = new OkHttpClient();
                Request request = new Request.Builder().url(watermarkUrl).build();
                Response response = client.newCall(request).execute();
                byte[] bytes = response.body().bytes();
                File watermarkFile = new File(context.getFilesDir(), "watermark.png");
                try (FileOutputStream fos = new FileOutputStream(watermarkFile)) {
                    fos.write(bytes);
                } catch (IOException e) {
                }
            } catch (IOException e) {
            }
        }).start();
    }

    public static void initPhotosFromAssets(Context context, String assetFileName) {
        new Thread(() -> {
            try {
                List<PhotoResult> photoResults = loadPhotos(context, assetFileName);
                for (PhotoResult photoResult : photoResults) {
                    executorService.submit(() -> {
                        Glide.with(context)
                                .load(photoResult.getSrc().getMedium())
                                .submit();
                    });
                }
            } catch (IOException | JSONException e) {
            }
        }).start();
    }

    public static List<PhotoResult> loadPhotos(Context context, String assetFileName) throws IOException, JSONException {
        List<PhotoResult> photoResultList = new ArrayList<>();
        AssetManager assetManager = context.getAssets();
        InputStream inputStream = assetManager.open(assetFileName);
        BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
        StringBuilder stringBuilder = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            stringBuilder.append(line);
        }
        reader.close();
        JSONArray photosArray = new JSONArray(stringBuilder.toString());
        for (int i = 0; i < photosArray.length(); i++) {
            JSONObject photoObject = photosArray.getJSONObject(i);
            JSONObject srcObject = photoObject.getJSONObject("src");
            Src src = parseSrc(srcObject);
            PhotoResult photoResult = new PhotoResult(
                    photoObject.getInt("id"),
                    photoObject.getInt("width"),
                    photoObject.getInt("height"),
                    photoObject.getString("url"),
                    photoObject.getString("photographer"),
                    photoObject.getString("photographer_url"),
                    src,
                    photoObject.getString("alt")
            );
            photoResultList.add(photoResult);
        }
        return photoResultList;
    }

    private static Src parseSrc(JSONObject srcObject) throws JSONException {
        Src src = new Src();
        src.setOriginal(srcObject.getString("original"));
        src.setLarge2x(srcObject.getString("large2x"));
        src.setLarge(srcObject.getString("large"));
        src.setMedium(srcObject.getString("medium"));
        src.setSmall(srcObject.getString("small"));
        src.setPortrait(srcObject.getString("portrait"));
        src.setLandscape(srcObject.getString("landscape"));
        src.setTiny(srcObject.getString("tiny"));
        return src;
    }
}
