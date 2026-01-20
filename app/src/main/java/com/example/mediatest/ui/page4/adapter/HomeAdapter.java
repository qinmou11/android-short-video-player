package com.example.mediatest.ui.page4.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.mediatest.utils.GlideOptions;
import com.example.mediatest.R;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class HomeAdapter extends RecyclerView.Adapter<HomeAdapter.ViewHolder> {

    private List<HomeItem> itemList;
    private List<String> imageUrls;
    private Random random = new Random();

    public HomeAdapter(Context context) {
        itemList = new ArrayList<>();
        imageUrls = new ArrayList<>();
        java.util.concurrent.CompletableFuture.supplyAsync(() -> {
            return loadImageUrlsFromJson(context);
        }).thenAcceptAsync(imageUrlsList -> {
            imageUrls.addAll(imageUrlsList);
            for (int i = 1; i <= 60; i++) {
                int likesCount = random.nextInt(1000) + 1;
                if (!imageUrls.isEmpty()) {
                    String imageUrl = imageUrls.get(random.nextInt(imageUrls.size()));
                    itemList.add(new HomeItem(likesCount, imageUrl));
                }
            }
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                notifyDataSetChanged();
            });
        }).exceptionally(throwable -> {
            throwable.printStackTrace();
            for (int i = 1; i <= 60; i++) {
                int likesCount = random.nextInt(1000) + 1;
                itemList.add(new HomeItem(likesCount, ""));
            }
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                notifyDataSetChanged();
            });
            return null;
        });
    }

    private List<String> loadImageUrlsFromJson(Context context) {
        List<String> imageUrls = new ArrayList<>();
        try {
            InputStream is = context.getAssets().open("photos_data.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            String json = new String(buffer, "UTF-8");
            JSONArray jsonArray = new JSONArray(json);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject photo = jsonArray.getJSONObject(i);
                JSONObject src = photo.getJSONObject("src");
                String mediumUrl = src.getString("medium");
                imageUrls.add(mediumUrl);
            }
        } catch (IOException | JSONException e) {
            e.printStackTrace();
        }
        return imageUrls;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_video_homepage, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (position < itemList.size()) {
            HomeItem item = itemList.get(position);
            Glide.with(holder.ivItemBackground.getContext())
                    .load(item.getImageUrl())
                    .apply(GlideOptions.centerCropLarge())
                    .placeholder(R.drawable.ic_launcher_foreground)
                    .error(R.drawable.ic_launcher_foreground)
                    .into(holder.ivItemBackground);
            holder.tvLikesCount.setText(String.valueOf(item.getLikesCount()));
        }
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        public ImageView ivItemBackground;
        public TextView tvLikesCount;

        public ViewHolder(View view) {
            super(view);
            ivItemBackground = view.findViewById(R.id.iv_item_background);
            tvLikesCount = view.findViewById(R.id.tv_likes_count);
        }
    }

    private static class HomeItem {

        private int likesCount;
        private String imageUrl;

        public HomeItem(int likesCount, String imageUrl) {
            this.likesCount = likesCount;
            this.imageUrl = imageUrl;
        }

        public int getLikesCount() {
            return likesCount;
        }

        public String getImageUrl() {
            return imageUrl;
        }
    }
}
