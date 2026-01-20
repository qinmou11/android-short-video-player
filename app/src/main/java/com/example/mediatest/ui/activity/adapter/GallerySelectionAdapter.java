package com.example.mediatest.ui.activity.adapter;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.mediatest.R;
import com.example.mediatest.network.response.PexelsResponse;
import com.bumptech.glide.Glide;
import com.example.mediatest.utils.GlideOptions;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
public class GallerySelectionAdapter extends RecyclerView.Adapter<GallerySelectionAdapter.PhotoViewHolder> {
    private List<PexelsResponse.PhotoResult> photoResultList;
    private Context context;
    private OnSelectionChangedListener selectionChangedListener;
    private Set<Integer> selectedItems;
    private boolean isSelectionMode = false;
    public interface OnSelectionChangedListener {
        void onSelectionChanged(int selectedCount);
        void onPhotoSelected(PexelsResponse.PhotoResult photoResult);
    }
    public GallerySelectionAdapter(Context context, List<PexelsResponse.PhotoResult> photoResultList) {
        this.context = context;
        this.photoResultList = photoResultList;
        this.selectedItems = new HashSet<>();
    }
    public void setSelectionChangedListener(OnSelectionChangedListener listener) {
        this.selectionChangedListener = listener;
    }
    public void setSelectionMode(boolean selectionMode) {
        this.isSelectionMode = selectionMode;
        if (!selectionMode) {
            selectedItems.clear();
        }
        notifyDataSetChanged();
    }
    public List<PexelsResponse.PhotoResult> getSelectedPhotos() {
        List<PexelsResponse.PhotoResult> selectedPhotos = new ArrayList<>();
        for (Integer position : selectedItems) {
            if (position < photoResultList.size()) {
                selectedPhotos.add(photoResultList.get(position));
            }
        }
        return selectedPhotos;
    }
    public void clearSelection() {
        selectedItems.clear();
        notifyDataSetChanged();
        if (selectionChangedListener != null) {
            selectionChangedListener.onSelectionChanged(0);
        }
    }
    @NonNull
    @Override
    public PhotoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_gallery_photo, parent, false);
        return new PhotoViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull PhotoViewHolder holder, int position) {
        PexelsResponse.PhotoResult photoResult = photoResultList.get(position);
        
        Glide.with(context)
                .load(photoResult.getSrc().getOriginal())
                .override(200, 200)
                .apply(GlideOptions.centerCropLarge())
                .into(holder.imageView);
        boolean isSelected = selectedItems.contains(position);
        holder.checkBox.setChecked(isSelected);
        holder.checkBox.setVisibility(isSelectionMode ? View.VISIBLE : View.GONE);
        
        holder.imageView.setAlpha(isSelected ? 0.6f : 1.0f);
        holder.itemView.setOnClickListener(v -> {
            if (isSelectionMode) {
                toggleSelection(position);
            } else {
                if (selectionChangedListener != null) {
                    selectionChangedListener.onPhotoSelected(photoResult);
                }
            }
        });
        holder.itemView.setOnLongClickListener(v -> {
            if (!isSelectionMode) {
                setSelectionMode(true);
                toggleSelection(position);
                return true;
            }
            return false;
        });
        holder.checkBox.setOnClickListener(v -> toggleSelection(position));
    }
    private void toggleSelection(int position) {
        if (selectedItems.contains(position)) {
            selectedItems.remove(position);
        } else {
            selectedItems.add(position);
        }
        notifyItemChanged(position);
        
        if (selectionChangedListener != null) {
            selectionChangedListener.onSelectionChanged(selectedItems.size());
        }
    }
    @Override
    public int getItemCount() {
        return photoResultList.size();
    }
    static class PhotoViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        CheckBox checkBox;
        public PhotoViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageView);
            checkBox = itemView.findViewById(R.id.checkBox);
        }
    }
}
