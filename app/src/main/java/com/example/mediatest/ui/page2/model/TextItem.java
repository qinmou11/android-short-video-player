package com.example.mediatest.ui.page2.model;

public class TextItem extends ForumItem {

    private String textDescription1;
    private String textDescription2;
    private String imageUrl;

    public TextItem(String textDescription1, String textDescription2, String imageUrl) {
        this.textDescription1 = textDescription1;
        this.textDescription2 = textDescription2;
        this.imageUrl = imageUrl;
    }

    public String getTextDescription1() {
        return textDescription1;
    }

    public String getTextDescription2() {
        return textDescription2;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public int getItemType() {
        return 2;
    }
}
