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
import com.example.mediatest.ui.loader.OtherUserLoader;
import com.example.mediatest.utils.GlideOptions;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;

public class HomeOtherAdapter extends RecyclerView.Adapter<HomeOtherAdapter.ViewHolder> {

    private Context context;
    private List<HomeOtherItem> itemList;
    private Random random;
    private OtherUserLoader userLoader;

    public HomeOtherAdapter(Context context) {
        this.context = context;
        this.itemList = new ArrayList<>();
        this.random = new Random();
        this.userLoader = OtherUserLoader.getInstance(context);
        loadData();
    }

    private void loadData() {
        userLoader.loadImageUrls();
        CompletableFuture.supplyAsync(() -> {
            List<HomeOtherItem> items = new ArrayList<>();
            List<String> imageUrls = userLoader.getImageUrls();
            for (int i = 1; i <= 60; i++) {
                int likesCount = random.nextInt(1000) + 1;
                String imageUrl = "";
                if (!imageUrls.isEmpty()) {
                    imageUrl = imageUrls.get(random.nextInt(imageUrls.size()));
                }
                items.add(new HomeOtherItem(likesCount, imageUrl));
            }
            return items;
        }).thenAcceptAsync(items -> {
            itemList.addAll(items);
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                notifyDataSetChanged();
            });
        }).exceptionally(throwable -> {
            throwable.printStackTrace();
            for (int i = 1; i <= 60; i++) {
                int likesCount = random.nextInt(1000) + 1;
                itemList.add(new HomeOtherItem(likesCount, ""));
            }
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                notifyDataSetChanged();
            });
            return null;
        });
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(com.example.mediatest.R.layout.item_video_homepage, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        if (position < itemList.size()) {
            HomeOtherItem item = itemList.get(position);
            if (!item.getImageUrl().isEmpty()) {
                Glide.with(holder.ivItemBackground.getContext())
                        .load(item.getImageUrl())
                        .apply(GlideOptions.centerCropLarge())
                        .placeholder(com.example.mediatest.R.drawable.ic_launcher_foreground)
                        .error(com.example.mediatest.R.drawable.ic_launcher_foreground)
                        .into(holder.ivItemBackground);
            } else {
                Glide.with(holder.ivItemBackground.getContext())
                        .load(com.example.mediatest.R.drawable.ic_launcher_foreground)
                        .apply(GlideOptions.centerCropLarge())
                        .into(holder.ivItemBackground);
            }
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
            ivItemBackground = view.findViewById(com.example.mediatest.R.id.iv_item_background);
            tvLikesCount = view.findViewById(com.example.mediatest.R.id.tv_likes_count);
        }
    }

    private static class HomeOtherItem {

        private int likesCount;
        private String imageUrl;

        public HomeOtherItem(int likesCount, String imageUrl) {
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
