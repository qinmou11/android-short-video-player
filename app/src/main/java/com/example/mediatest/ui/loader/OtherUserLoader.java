package com.example.mediatest.ui.loader;

import android.content.Context;
import android.widget.ImageView;
import com.bumptech.glide.Glide;
import com.example.mediatest.ui.model.OtherUserModel;
import com.example.mediatest.utils.GlideOptions;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class OtherUserLoader {

    private Context context;
    private List<String> imageUrls;
    private boolean isImageUrlsLoaded;
    private static OtherUserLoader instance;

    private OtherUserLoader(Context context) {
        this.context = context.getApplicationContext();
        this.imageUrls = new ArrayList<>();
        this.isImageUrlsLoaded = false;
    }

    public static synchronized OtherUserLoader getInstance(Context context) {
        if (instance == null) {
            instance = new OtherUserLoader(context);
        }
        return instance;
    }

    public void loadImageUrls() {
        if (isImageUrlsLoaded || !imageUrls.isEmpty()) {
            return;
        }
        CompletableFuture.supplyAsync(() -> {
            List<String> urls = new ArrayList<>();
            try {
                InputStream is = context.getAssets().open("photos_data.json");
                int size = is.available();
                byte[] buffer = new byte[size];
                is.read(buffer);
                is.close();
                String json = new String(buffer, "UTF-8");
                org.json.JSONArray jsonArray = new org.json.JSONArray(json);
                for (int i = 0; i < jsonArray.length(); i++) {
                    org.json.JSONObject photo = jsonArray.getJSONObject(i);
                    org.json.JSONObject src = photo.getJSONObject("src");
                    String mediumUrl = src.getString("medium");
                    urls.add(mediumUrl);
                }
            } catch (IOException | org.json.JSONException e) {
                e.printStackTrace();
            }
            return urls;
        }).thenAcceptAsync(urls -> {
            imageUrls.addAll(urls);
            isImageUrlsLoaded = true;
        }).exceptionally(throwable -> {
            throwable.printStackTrace();
            isImageUrlsLoaded = true;
            return null;
        });
    }

    public OtherUserModel getUserData(String videoUrl) {
        return OtherUserModel.getByVideoUrl(videoUrl);
    }

    public void loadUserAvatar(OtherUserModel userModel, ImageView imageView) {
        if (imageUrls.isEmpty()) {
            Glide.with(context)
                    .load(com.example.mediatest.R.drawable.image3)
                    .apply(GlideOptions.circle())
                    .placeholder(com.example.mediatest.R.drawable.image3)
                    .error(com.example.mediatest.R.drawable.image3)
                    .into(imageView);
        } else {
            int avatarIndex = userModel.getLikes() % imageUrls.size();
            String avatarUrl = imageUrls.get(avatarIndex);
            Glide.with(context)
                    .load(avatarUrl)
                    .apply(GlideOptions.circle())
                    .placeholder(com.example.mediatest.R.drawable.image3)
                    .error(com.example.mediatest.R.drawable.image3)
                    .into(imageView);
        }
    }

    public void loadUserBackground(OtherUserModel userModel, ImageView imageView) {
        if (imageUrls.isEmpty()) {
            Glide.with(context)
                    .load(com.example.mediatest.R.drawable.image6)
                    .apply(GlideOptions.centerCropLarge())
                    .placeholder(com.example.mediatest.R.drawable.image6)
                    .error(com.example.mediatest.R.drawable.image6)
                    .into(imageView);
        } else {
            int backgroundIndex = userModel.getFollowers() % imageUrls.size();
            String backgroundUrl = imageUrls.get(backgroundIndex);
            Glide.with(context)
                    .load(backgroundUrl)
                    .apply(GlideOptions.centerCropLarge())
                    .placeholder(com.example.mediatest.R.drawable.image6)
                    .error(com.example.mediatest.R.drawable.image6)
                    .into(imageView);
        }
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    public boolean isImageUrlsLoaded() {
        return isImageUrlsLoaded;
    }

    public void clearCache() {
        imageUrls.clear();
        isImageUrlsLoaded = false;
        OtherUserModel.clearCache();
    }
}
