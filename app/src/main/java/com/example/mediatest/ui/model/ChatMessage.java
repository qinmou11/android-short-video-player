package com.example.mediatest.ui.model;

public class ChatMessage {

    private String name;
    private String lastMessage;
    private String date;
    private String avatarUrl;

    public ChatMessage(String name, String lastMessage, String date, String avatarUrl) {
        this.name = name;
        this.lastMessage = lastMessage;
        this.date = date;
        this.avatarUrl = avatarUrl;
    }

    public String getName() {
        return name;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public String getDate() {
        return date;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }
}
