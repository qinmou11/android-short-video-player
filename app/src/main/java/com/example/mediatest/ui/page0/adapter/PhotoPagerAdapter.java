package com.example.mediatest.ui.page0.adapter;
import android.Manifest;
import android.app.Activity;
import android.app.DownloadManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Environment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.mediatest.R;
import com.example.mediatest.network.response.PexelsResponse.PhotoResult;
import java.util.List;
public class PhotoPagerAdapter extends RecyclerView.Adapter<PhotoPagerAdapter.PhotoViewHolder> {
    private List<PhotoResult> photoResultList;
    private long downloadId;
    /**
     * 构造函数，接收一个照片数据列表
     * @param photoResultList 照片数据列表
     */
    public PhotoPagerAdapter(List<PhotoResult> photoResultList) {
        this.photoResultList = photoResultList;
    }
    @NonNull
    @Override
    public PhotoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_fullscreen_photo, parent, false);
        return new PhotoViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull PhotoViewHolder holder, int position) {
        PhotoResult photoResult = photoResultList.get(position);
        Glide.with(holder.imageView.getContext())
                .load(photoResult.getSrc().getLarge())
                .into(holder.imageView);
        Log.d("IMG",photoResult.getSrc().getLarge());
        holder.authorInfo.setText("作者: " + photoResult.getPhotographer());
        holder.authorHomepage.setText("主页: " + photoResult.getPhotographerUrl());
        holder.saveImageText.setOnClickListener(v -> {
            downloadImage(holder.itemView.getContext(), photoResult.getSrc().getLarge());
        });
    }
    @Override
    public int getItemCount() {
        return photoResultList.size();
    }
    /**
     * ViewHolder类，持有单个图片项的视图组件
     */
    static class PhotoViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView authorInfo;
        TextView authorHomepage;
        TextView saveImageText;
        
        public PhotoViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.fullscreenImageView);
            authorInfo = itemView.findViewById(R.id.authorInfo);
            authorHomepage = itemView.findViewById(R.id.authorHomepage);
            saveImageText = itemView.findViewById(R.id.saveImageText);
        }
    }
    /**
     * 下载图片的方法
     * @param context 上下文
     * @param imageUrl 图片的 URL 地址
     */
    private void downloadImage(Context context, String imageUrl) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions((Activity) context, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
        } else {
            Toast.makeText(context, "正在下载图片...", Toast.LENGTH_SHORT).show();
            DownloadManager.Request request = new DownloadManager.Request(Uri.parse(imageUrl));
            DownloadManager downloadManager = (DownloadManager) context.getSystemService(Context.DOWNLOAD_SERVICE);
            BroadcastReceiver onDownloadComplete = new BroadcastReceiver() {
                @Override
                public void onReceive(Context ctxt, Intent intent) {
                    long id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1);
                    if (downloadId == id) {
                        Toast.makeText(context, "图片下载成功", Toast.LENGTH_SHORT).show();
                    }
                    context.unregisterReceiver(this);
                }
            };
            
            context.registerReceiver(onDownloadComplete, new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE), Context.RECEIVER_EXPORTED);
        }
    }
}
