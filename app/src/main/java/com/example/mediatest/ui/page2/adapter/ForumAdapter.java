package com.example.mediatest.ui.page2.adapter;
import android.content.Context;
import android.media.MediaPlayer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.SurfaceHolder;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.VideoView;
import android.widget.Toast;
import java.io.IOException;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.mediatest.R;
import com.example.mediatest.ui.page2.model.ForumItem;
import com.example.mediatest.ui.page2.model.ImageItem;
import com.example.mediatest.ui.page2.model.TextItem;
import com.example.mediatest.ui.page2.model.VideoItem;
import java.util.ArrayList;
import java.util.List;

public class ForumAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private List<ForumItem> itemList;
    private List<String> videoUrlList;
    private Context context;
    private List<String> usernames;
    private List<Integer> avatarResources;
    public ForumAdapter(List<ForumItem> itemList, List<String> videoUrlList, Context context) {
        this.itemList = itemList;
        this.videoUrlList = videoUrlList;
        this.context = context;
        
        usernames = new ArrayList<>();
        usernames.add("科技前沿");
        usernames.add("娱乐达人");
        usernames.add("体育爱好者");
        usernames.add("财经专家");
        usernames.add("健康生活");
        usernames.add("教育资讯");
        usernames.add("旅行探索");
        usernames.add("美食分享");
        
        avatarResources = new ArrayList<>();
        avatarResources.add(R.drawable.image1);
        avatarResources.add(R.drawable.image2);
        avatarResources.add(R.drawable.image3);
        avatarResources.add(R.drawable.image4);
        avatarResources.add(R.drawable.image5);
        avatarResources.add(R.drawable.image6);
    }

    @Override
    public int getItemViewType(int position) {
        ForumItem item = itemList.get(position);
        if (item instanceof VideoItem) {
            return 1;
        } else if (item instanceof ImageItem) {
            return 2;
        } else if (item instanceof TextItem) {
            return 3;
        }
        return 0;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        switch (viewType) {
            case 1:
                View videoView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_activity_video, parent, false);
                return new VideoViewHolder(videoView);
            case 2:
                View imageView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_activity_image, parent, false);
                return new ImageViewHolder(imageView);
            case 3:
                View textView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_activity_text, parent, false);
                return new TextViewHolder(textView);
            default:
                View defaultView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_activity_text, parent, false);
                return new TextViewHolder(defaultView);
        }
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        ForumItem item = itemList.get(position);
        if (holder instanceof VideoViewHolder) {
            VideoItem videoItem = (VideoItem) item;
            ((VideoViewHolder) holder).bind(videoItem, position);
        } else if (holder instanceof TextViewHolder) {
            TextItem textItem = (TextItem) item;
            ((TextViewHolder) holder).bind(textItem);
        } else if (holder instanceof ImageViewHolder) {
            ImageItem imageItem = (ImageItem) item;
            ((ImageViewHolder) holder).bind(imageItem);
        }
    }

    @Override
    public void onViewDetachedFromWindow(@NonNull RecyclerView.ViewHolder holder) {
        super.onViewDetachedFromWindow(holder);
        if (holder instanceof VideoViewHolder) {
            ((VideoViewHolder) holder).pauseVideo();
        }
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }
    public class VideoViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        public VideoViewHolder(View itemView) {
            super(itemView);
        }

        private String videoUrl;
        private boolean isPlaying = false;
        private VideoView videoView;
        public void bind(VideoItem videoItem, int position) {
            videoView = itemView.findViewById(R.id.video_view);
            
            if (!videoUrlList.isEmpty()) {
                int videoIndex = position % videoUrlList.size();
                videoUrl = videoUrlList.get(videoIndex);
            }
            
            int userIndex = position % usernames.size();
            TextView tvUsername = itemView.findViewById(R.id.tv_username);
            ImageView ivAvatar = itemView.findViewById(R.id.iv_avatar);
            
            tvUsername.setText(usernames.get(userIndex));
            int avatarIndex = position % avatarResources.size();
            ivAvatar.setImageResource(avatarResources.get(avatarIndex));
        }
        private void playVideo() {
            if (videoView != null) {
                videoView.setVideoPath(videoUrl);
                videoView.start();
                isPlaying = true;
            }
        }

        public void pauseVideo() {
            if (videoView != null && videoView.isPlaying()) {
                videoView.pause();
                isPlaying = false;
            }
        }

        private void stopVideo() {
            if (videoView != null) {
                videoView.stopPlayback();
                isPlaying = false;
            }
        }
        @Override
        public void onClick(View v) {
            if (isPlaying) {
                pauseVideo();
            } else {
                playVideo();
            }
        }
    }
    public class TextViewHolder extends RecyclerView.ViewHolder {
        public TextViewHolder(View itemView) {
            super(itemView);
        }

        public void bind(TextItem textItem) {
            int position = getAdapterPosition();
            if (position != RecyclerView.NO_POSITION) {
                int userIndex = position % usernames.size();
                TextView tvUsername = itemView.findViewById(R.id.tv_username);
                ImageView ivAvatar = itemView.findViewById(R.id.iv_avatar);
                
                tvUsername.setText(usernames.get(userIndex));
                int avatarIndex = position % avatarResources.size();
                ivAvatar.setImageResource(avatarResources.get(avatarIndex));
            }
        }
    }
    public class ImageViewHolder extends RecyclerView.ViewHolder {
        private ImageView imageView1;
        private ImageView imageView2;
        private ImageView imageView3;
        public ImageViewHolder(View itemView) {
            super(itemView);
            imageView1 = itemView.findViewById(R.id.iv_image1);
            imageView2 = itemView.findViewById(R.id.iv_image2);
            imageView3 = itemView.findViewById(R.id.iv_image3);
        }
        public void bind(ImageItem imageItem) {
            Glide.with(itemView)
                    .load(imageItem.getImageUrl1())
                    .into(imageView1);
            Glide.with(itemView)
                    .load(imageItem.getImageUrl2())
                    .into(imageView2);
            Glide.with(itemView)
                    .load(imageItem.getImageUrl3())
                    .into(imageView3);
            
            int position = getAdapterPosition();
            if (position != RecyclerView.NO_POSITION) {
                int userIndex = position % usernames.size();
                TextView tvUsername = itemView.findViewById(R.id.tv_username);
                ImageView ivAvatar = itemView.findViewById(R.id.iv_avatar);
                
                tvUsername.setText(usernames.get(userIndex));
                int avatarIndex = position % avatarResources.size();
                ivAvatar.setImageResource(avatarResources.get(avatarIndex));
            }
        }
    }
}
