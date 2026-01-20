package com.example.mediatest.ui.model;

public class UserProfile {

    private int id;
    private String username;
    private String avatarUrl;
    private String backgroundUrl;
    private String bio;

    public UserProfile(int id, String username, String avatarUrl, String backgroundUrl, String bio) {
        this.id = id;
        this.username = username;
        this.avatarUrl = avatarUrl;
        this.backgroundUrl = backgroundUrl;
        this.bio = bio;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public String getBackgroundUrl() {
        return backgroundUrl;
    }

    public String getBio() {
        return bio;
    }
}
