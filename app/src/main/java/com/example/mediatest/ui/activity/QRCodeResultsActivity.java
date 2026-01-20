package com.example.mediatest.ui.activity;

import android.annotation.SuppressLint;
import android.content.ContentResolver;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.os.AsyncTask;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.example.mediatest.R;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.LuminanceSource;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.Result;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.RGBLuminanceSource;
import java.io.FileNotFoundException;

public class QRCodeResultsActivity extends AppCompatActivity {

    private ImageView backgroundImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_code_results);
        String uriString = getIntent().getStringExtra("imageUri");
        Uri imageUri = Uri.parse(uriString);
        backgroundImage = findViewById(R.id.backgroundImage);
        Glide.with(this).load(imageUri).into(backgroundImage);
        Bitmap bitmap = getBitmapFromUri(imageUri);
        if (bitmap != null) {
            new DecodeQRCodeTask().execute(bitmap);
        } else {
            Toast.makeText(this, "无法加载图片", Toast.LENGTH_SHORT).show();
        }
    }

    private Bitmap getBitmapFromUri(Uri uri) {
        try {
            ContentResolver contentResolver = getContentResolver();
            return BitmapFactory.decodeStream(contentResolver.openInputStream(uri));
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
        return null;
    }

    private class DecodeQRCodeTask extends AsyncTask<Bitmap, Void, String> {

        @Override
        protected String doInBackground(Bitmap... bitmaps) {
            Bitmap bitmap = bitmaps[0];
            try {
                int[] intArray = new int[bitmap.getWidth() * bitmap.getHeight()];
                bitmap.getPixels(intArray, 0, bitmap.getWidth(), 0, 0, bitmap.getWidth(), bitmap.getHeight());
                LuminanceSource source = new RGBLuminanceSource(bitmap.getWidth(), bitmap.getHeight(), intArray);
                BinaryBitmap binaryBitmap = new BinaryBitmap(new HybridBinarizer(source));
                MultiFormatReader reader = new MultiFormatReader();
                Result result = reader.decode(binaryBitmap);
                if (result != null) {
                    return result.getText();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }

        @Override
        protected void onPostExecute(String qrCodeResult) {
            super.onPostExecute(qrCodeResult);
            Intent intent = new Intent(QRCodeResultsActivity.this, WebViewActivity.class);
            if (qrCodeResult != null) {
                intent.putExtra("url", qrCodeResult);
            } else {
                intent.putExtra("url", getIntent().getStringExtra("url"));
            }
            startActivity(intent);
        }
    }
}
