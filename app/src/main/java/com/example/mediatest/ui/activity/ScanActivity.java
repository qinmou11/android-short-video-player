package com.example.mediatest.ui.activity;
import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.util.Size;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ExperimentalGetImage;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.example.mediatest.R;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.barcode.BarcodeScannerOptions;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;
import java.io.File;
import java.util.concurrent.ExecutionException;

@ExperimentalGetImage
public class ScanActivity extends AppCompatActivity {
    private static final int REQUEST_CODE_PERMISSIONS = 10;
    private static final String[] REQUIRED_PERMISSIONS = new String[]{Manifest.permission.CAMERA};
    private ProcessCameraProvider cameraProvider;
    private ImageAnalysis imageAnalysis;
    private ImageCapture imageCapture;
    private File photoFile;
    private Uri imageUri;
    private String scannedUrl;
    private boolean isCameraActive = true;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scan);
        if (allPermissionsGranted()) {
            startCamera();
        } else {
            ActivityCompat.requestPermissions(this, REQUIRED_PERMISSIONS, REQUEST_CODE_PERMISSIONS);
        }
    }
    /**
     * 启动相机并配置预览、图像分析和拍照功能
     */
    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(this);
        cameraProviderFuture.addListener(() -> {
            try {
                cameraProvider = cameraProviderFuture.get();
                Preview preview = new Preview.Builder().build();
                imageAnalysis = new ImageAnalysis.Builder()
                        .setTargetResolution(new Size(1280, 720))
                        .build();
                imageCapture = new ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build();
                imageAnalysis.setAnalyzer(ContextCompat.getMainExecutor(this), image -> {
                    try {
                        InputImage inputImage = InputImage.fromMediaImage(image.getImage(), image.getImageInfo().getRotationDegrees());
                        BarcodeScannerOptions options = new BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_QR_CODE).build();
                        BarcodeScanning.getClient(options).process(inputImage)
                                .addOnSuccessListener(barcodes -> {
                                    if (!barcodes.isEmpty() && isCameraActive) {
                                        Barcode barcode = barcodes.get(0);
                                        scannedUrl = barcode.getRawValue();
                                        Log.d("ScanActivityQHT", "NUM = " + barcodes.size());
                                        if (scannedUrl != null && scannedUrl.startsWith("http")) {
                                            Log.d("ScanActivity", "Scanned URL: " + scannedUrl);
                                            isCameraActive = false;
                                            openScannedUrl(scannedUrl);
                                        } else {
                                            Toast.makeText(ScanActivity.this, "非 URL 类型二维码", Toast.LENGTH_SHORT).show();
                                        }
                                    }
                                    image.close();
                                })
                                .addOnFailureListener(e -> {
                                    Log.e("ScanActivity", "QR code scan failed", e);
                                    image.close();
                                });
                    } catch (Exception e) {
                        Log.e("ScanActivity", "Error processing image", e);
                        image.close();
                    }
                });
                CameraSelector cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA;
                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageAnalysis, imageCapture);
            } catch (ExecutionException | InterruptedException e) {
                Log.e("ScanActivity", "Camera initialization failed", e);
            }
        }, ContextCompat.getMainExecutor(this));
    }
    private void openScannedUrl(String url) {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        startActivity(intent);
        finish();
    }
    private File getOutputDirectory() {
        File mediaDir = getFilesDir();
        File appDir = new File(mediaDir, "CameraX");
        if (!appDir.exists()) {
            if (!appDir.mkdirs()) {
                Log.e("CameraXApp", "Failed to create directory: " + appDir.getAbsolutePath());
            }
        }
        return appDir;
    }
    private boolean allPermissionsGranted() {
        for (String permission : REQUIRED_PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE_PERMISSIONS) {
            if (allPermissionsGranted()) {
                startCamera();
            } else {
                Toast.makeText(this, "Permissions not granted by the user.", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }
    @Override
    protected void onPause() {
        super.onPause();
        isCameraActive = false;
    }
    @Override
    protected void onResume() {
        super.onResume();
        if (allPermissionsGranted()) {
            isCameraActive = true;
        }
    }
}
