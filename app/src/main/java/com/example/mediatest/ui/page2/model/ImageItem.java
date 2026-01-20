package com.example.mediatest.ui.page2.model;

public class ImageItem extends ForumItem {

    private String imageDescription;
    private String imageUrl1;
    private String imageUrl2;
    private String imageUrl3;

    public ImageItem(String imageDescription, String imageUrl1, String imageUrl2, String imageUrl3) {
        this.imageDescription = imageDescription;
        this.imageUrl1 = imageUrl1;
        this.imageUrl2 = imageUrl2;
        this.imageUrl3 = imageUrl3;
    }

    public String getImageDescription() {
        return imageDescription;
    }

    public String getImageUrl1() {
        return imageUrl1;
    }

    public String getImageUrl2() {
        return imageUrl2;
    }

    public String getImageUrl3() {
        return imageUrl3;
    }

    public int getItemType() {
        return 3;
    }
}
