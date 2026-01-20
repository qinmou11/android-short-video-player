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

    /**
     * 加载图片URLs从assets目录
     */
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

    /**
     * 根据视频URL获取用户数据
     */
    public OtherUserModel getUserData(String videoUrl) {
        return OtherUserModel.getByVideoUrl(videoUrl);
    }

    /**
     * 加载用户头像
     */
    public void loadUserAvatar(OtherUserModel userModel, ImageView imageView) {
        if (imageUrls.isEmpty()) {
            // 使用默认头像
            Glide.with(context)
                    .load(com.example.mediatest.R.drawable.image3)
                    .apply(GlideOptions.circle())
                    .placeholder(com.example.mediatest.R.drawable.image3)
                    .error(com.example.mediatest.R.drawable.image3)
                    .into(imageView);
        } else {
            // 从加载的图片URLs中选择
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

    /**
     * 加载用户背景图片
     */
    public void loadUserBackground(OtherUserModel userModel, ImageView imageView) {
        if (imageUrls.isEmpty()) {
            // 使用默认背景
            Glide.with(context)
                    .load(com.example.mediatest.R.drawable.image6)
                    .apply(GlideOptions.centerCropLarge())
                    .placeholder(com.example.mediatest.R.drawable.image6)
                    .error(com.example.mediatest.R.drawable.image6)
                    .into(imageView);
        } else {
            // 从加载的图片URLs中选择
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

    /**
     * 获取图片URLs列表
     */
    public List<String> getImageUrls() {
        return imageUrls;
    }

    /**
     * 检查图片URLs是否已加载
     */
    public boolean isImageUrlsLoaded() {
        return isImageUrlsLoaded;
    }

    /**
     * 清除缓存
     */
    public void clearCache() {
        imageUrls.clear();
        isImageUrlsLoaded = false;
        OtherUserModel.clearCache();
    }
}
