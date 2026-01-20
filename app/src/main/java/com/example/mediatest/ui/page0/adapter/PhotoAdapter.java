package com.example.mediatest.ui.page0.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.example.mediatest.R;
import com.example.mediatest.network.response.PexelsResponse;
import com.example.mediatest.ui.page0.PhotoDialogFragment;
import com.bumptech.glide.Glide;
import com.example.mediatest.utils.GlideOptions;
import java.util.List;

public class PhotoAdapter extends RecyclerView.Adapter<PhotoAdapter.PhotoViewHolder> {

    private List<PexelsResponse.PhotoResult> photoResultList;
    private Context context;

    public PhotoAdapter(Context context, List<PexelsResponse.PhotoResult> photoResultList) {
        this.context = context;
        this.photoResultList = photoResultList;
    }

    @NonNull
    @Override
    public PhotoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_photo, parent, false);
        return new PhotoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PhotoViewHolder holder, int position) {
        if (position < photoResultList.size()) {
            PexelsResponse.PhotoResult photoResult = photoResultList.get(position);
            if (photoResult != null && photoResult.getSrc() != null) {
                Glide.with(context)
                        .load(photoResult.getSrc().getMedium())
                        .apply(GlideOptions.centerCropLarge())
                        .placeholder(R.drawable.ic_launcher_foreground)
                        .error(R.drawable.ic_launcher_foreground)
                        .into(holder.imageView);
            }
            holder.imageView.setOnClickListener(v -> {
                showDialog((AppCompatActivity) context, photoResultList, position);
            });
        }
    }

    public void showDialog(AppCompatActivity activity, List<PexelsResponse.PhotoResult> photoResultList, int position) {
        if (activity.getSupportFragmentManager().findFragmentByTag("photoDialog") == null) {
            PhotoDialogFragment dialogFragment = new PhotoDialogFragment(photoResultList, position);
            dialogFragment.show(activity.getSupportFragmentManager(), "photoDialog");
        }
    }

    @Override
    public int getItemCount() {
        return photoResultList != null ? photoResultList.size() : 0;
    }

    static class PhotoViewHolder extends RecyclerView.ViewHolder {

        ImageView imageView;

        public PhotoViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageView);
        }
    }
}
