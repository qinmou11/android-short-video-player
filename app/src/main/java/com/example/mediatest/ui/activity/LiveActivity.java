package com.example.mediatest.ui.activity;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import android.Manifest;
import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.Window;
import android.widget.Button;
import android.widget.FrameLayout;
import com.example.mediatest.R;
public class LiveActivity extends AppCompatActivity {
    private static final String[] PERMISSIONS = new String[]{
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO};
    private static final int REQUEST_PERMISSION_CODE = 0XFF00;
    @Override
    @SuppressLint("MissingInflatedId")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.activity_live);
        requestPermission();
        FrameLayout fl = findViewById(R.id.camera_view);
        Button publishBtn = findViewById(R.id.publish_btn);
        publishBtn.setOnClickListener((v) -> {
        });
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
    private void requestPermission() {
        ActivityCompat.requestPermissions(LiveActivity.this, PERMISSIONS, REQUEST_PERMISSION_CODE);
    }
}