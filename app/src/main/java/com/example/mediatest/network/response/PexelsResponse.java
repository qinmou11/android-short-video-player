package com.example.mediatest.network.response;

import java.util.List;

public class PexelsResponse {

    private List<PhotoResult> photos;
    private int total_results;
    private int page;
    private int per_page;

    public List<PhotoResult> getPhotos() {
        return photos;
    }

    public void setPhotos(List<PhotoResult> photos) {
        this.photos = photos;
    }

    public int getTotalResults() {
        return total_results;
    }

    public void setTotalResults(int total_results) {
        this.total_results = total_results;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getPerPage() {
        return per_page;
    }

    public void setPerPage(int per_page) {
        this.per_page = per_page;
    }

    public static class PhotoResult {

        private int id;
        private int width;
        private int height;
        private String url;
        private String photographer;
        private String photographer_url;
        private Src src;
        private String alt;

        public PhotoResult(int id, int width, int height, String url, String photographer, String photographer_url, Src src, String alt) {
            this.id = id;
            this.width = width;
            this.height = height;
            this.url = url;
            this.photographer = photographer;
            this.photographer_url = photographer_url;
            this.src = src;
            this.alt = alt;
        }

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public int getWidth() {
            return width;
        }

        public void setWidth(int width) {
            this.width = width;
        }

        public int getHeight() {
            return height;
        }

        public void setHeight(int height) {
            this.height = height;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getPhotographer() {
            return photographer;
        }

        public void setPhotographer(String photographer) {
            this.photographer = photographer;
        }

        public String getPhotographerUrl() {
            return photographer_url;
        }

        public void setPhotographerUrl(String photographer_url) {
            this.photographer_url = photographer_url;
        }

        public Src getSrc() {
            return src;
        }

        public void setSrc(Src src) {
            this.src = src;
        }

        public String getAlt() {
            return alt;
        }

        public void setAlt(String alt) {
            this.alt = alt;
        }
    }

    public static class Src {

        private String original;
        private String large2x;
        private String large;
        private String medium;
        private String small;
        private String portrait;
        private String landscape;
        private String tiny;

        public Src() {
        }

        public String getOriginal() {
            return original;
        }

        public void setOriginal(String original) {
            this.original = original;
        }

        public String getLarge2x() {
            return large2x;
        }

        public void setLarge2x(String large2x) {
            this.large2x = large2x;
        }

        public String getLarge() {
            return large;
        }

        public void setLarge(String large) {
            this.large = large;
        }

        public String getMedium() {
            return medium;
        }

        public void setMedium(String medium) {
            this.medium = medium;
        }

        public String getSmall() {
            return small;
        }

        public void setSmall(String small) {
            this.small = small;
        }

        public String getPortrait() {
            return portrait;
        }

        public void setPortrait(String portrait) {
            this.portrait = portrait;
        }

        public String getLandscape() {
            return landscape;
        }

        public void setLandscape(String landscape) {
            this.landscape = landscape;
        }

        public String getTiny() {
            return tiny;
        }

        public void setTiny(String tiny) {
            this.tiny = tiny;
        }

        public Src(String original, String large2x, String large, String medium, String small, String portrait, String landscape, String tiny) {
            this.original = original;
            this.large2x = large2x;
            this.large = large;
            this.medium = medium;
            this.small = small;
            this.portrait = portrait;
            this.landscape = landscape;
            this.tiny = tiny;
        }
    }
}
