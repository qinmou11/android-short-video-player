package com.example.mediatest.ui.model;

import android.graphics.PointF;

public class QRCodeData {

    private String text;
    private PointF position;

    public QRCodeData(String text, PointF position) {
        this.text = text;
        this.position = position;
    }

    public String getText() {
        return text;
    }

    public PointF getPosition() {
        return position;
    }
}
