package com.example.mediatest.ui.page2.model;

public class VideoItem extends ForumItem {

    private String videoDescription;
    private String videoCoverUrl;

    public VideoItem(String videoDescription, String videoCoverUrl) {
        this.videoDescription = videoDescription;
        this.videoCoverUrl = videoCoverUrl;
    }

    public String getVideoDescription() {
        return videoDescription;
    }

    public String getVideoCoverUrl() {
        return videoCoverUrl;
    }

    public int getItemType() {
        return 1;
    }
}
