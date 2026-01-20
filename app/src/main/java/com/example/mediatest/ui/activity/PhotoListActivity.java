package com.example.mediatest.ui.activity;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import com.example.mediatest.BuildConfig;
import com.example.mediatest.R;
import com.example.mediatest.network.PexelsApiService;
import com.example.mediatest.network.PexelsApiClient;
import com.example.mediatest.network.response.PexelsResponse;
import com.example.mediatest.ui.page0.adapter.PhotoAdapter;
import com.example.mediatest.ui.activity.adapter.GallerySelectionAdapter;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import com.example.mediatest.network.response.PexelsResponse;
import com.example.mediatest.network.response.PexelsResponse.PhotoResult;
import com.example.mediatest.network.response.PexelsResponse.Src;
public class PhotoListActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private PhotoAdapter photoAdapter;
    private GallerySelectionAdapter galleryAdapter;
    private List<PhotoResult> photoResultList;
    private ProgressBar progressBar;
    private boolean isGalleryMode = false;
    private static final int PERMISSION_REQUEST_CODE = 100;
    private static final String API_KEY = "your_api_key_here";
    private boolean isLoading = false;
    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_photo_list);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        Intent intent = getIntent();
        String source = intent.getStringExtra("source");
        if (source != null) {
            setTitle(source.equals("gallery") ? "打开相册" : "精美照片");
            isGalleryMode = source.equals("gallery");
        }
        if (isGalleryMode) {
            recyclerView = findViewById(R.id.recyclerView);
            photoResultList = new ArrayList<>();
            galleryAdapter = new GallerySelectionAdapter(this, photoResultList);
            recyclerView.setAdapter(galleryAdapter);
            progressBar = findViewById(R.id.progressBar);
            progressBar.setVisibility(View.VISIBLE);
            setupGallerySelectionListeners();
            checkPermissionAndLoadGallery();
        }else{
            recyclerView = findViewById(R.id.recyclerView);
            photoResultList = new ArrayList<>();
            photoAdapter = new PhotoAdapter(this, photoResultList);
            recyclerView.setAdapter(photoAdapter);
            progressBar = findViewById(R.id.progressBar);
            progressBar.setVisibility(View.VISIBLE);
            loadPhotosFromAssets();
            recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
                @Override
                public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                    super.onScrolled(recyclerView, dx, dy);
                    if (!recyclerView.canScrollVertically(1) && !isLoading) {
                        isLoading = true;
                    }
                }
            });
        }
    }

    private void setupGallerySelectionListeners() {
        galleryAdapter.setSelectionChangedListener(new GallerySelectionAdapter.OnSelectionChangedListener() {
            @Override
            public void onSelectionChanged(int selectedCount) {
                if (selectedCount > 0) {
                    showSelectionBar(selectedCount);
                } else {
                    hideSelectionBar();
                }
            }
            @Override
            public void onPhotoSelected(PexelsResponse.PhotoResult photoResult) {
                returnSelectedPhoto(photoResult);
            }
        });
    }

    private void showSelectionBar(int count) {
        setTitle(String.format("已选择 %d 张", count));
    }

    private void hideSelectionBar() {
        setTitle("打开相册");
    }

    private void returnSelectedPhoto(PexelsResponse.PhotoResult photoResult) {
        Intent resultIntent = new Intent();
        resultIntent.putExtra("selected_photo_uri", photoResult.getSrc().getOriginal());
        resultIntent.putExtra("selected_photo_id", photoResult.getId());
        setResult(RESULT_OK, resultIntent);
        finish();
    }

    private void returnSelectedPhotos() {
        List<PexelsResponse.PhotoResult> selectedPhotos = galleryAdapter.getSelectedPhotos();
        if (!selectedPhotos.isEmpty()) {
            Intent resultIntent = new Intent();
            ArrayList<String> selectedUris = new ArrayList<>();
            ArrayList<Integer> selectedIds = new ArrayList<>();
            
            for (PexelsResponse.PhotoResult photo : selectedPhotos) {
                selectedUris.add(photo.getSrc().getOriginal());
                selectedIds.add(photo.getId());
            }
            
            resultIntent.putStringArrayListExtra("selected_photo_uris", selectedUris);
            resultIntent.putIntegerArrayListExtra("selected_photo_ids", selectedIds);
            setResult(RESULT_OK, resultIntent);
            finish();
        }
    }

    private void checkPermissionAndLoadGallery() {
        String permission;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permission = Manifest.permission.READ_MEDIA_IMAGES;
        } else {
            permission = Manifest.permission.READ_EXTERNAL_STORAGE;
        }
        if (ContextCompat.checkSelfPermission(this, permission) 
                == PackageManager.PERMISSION_GRANTED) {
            loadPhotosFromGallery();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{permission}, PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, 
                                         @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loadPhotosFromGallery();
            } else {
                progressBar.setVisibility(View.GONE);
                showToast("需要存储权限来访问相册");
            }
        }
    }
    private void loadPhotosFromGallery() {
        new Thread(() -> {
            Uri collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
            String[] projection = {
                    MediaStore.Images.Media._ID,
                    MediaStore.Images.Media.DATA,
                    MediaStore.Images.Media.DISPLAY_NAME
            };
            String sortOrder = MediaStore.Images.Media.DATE_ADDED + " DESC";
            try (Cursor cursor = getContentResolver().query(
                    collection,
                    projection,
                    null,
                    null,
                    sortOrder
            )) {
                if (cursor != null) {
                    int idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID);
                    int dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
                    int nameColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME);
                    List<PhotoResult> newPhotoResults = new ArrayList<>();
                    while (cursor.moveToNext()) {
                        long id = cursor.getLong(idColumn);
                        String path = cursor.getString(dataColumn);
                        String displayName = cursor.getString(nameColumn);
                        Uri imageUri = Uri.withAppendedPath(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, String.valueOf(id));
                        String imageUriString = imageUri.toString();
                        Src src = new Src();
                        src.setOriginal(imageUriString);
                        src.setMedium(imageUriString);
                        src.setSmall(imageUriString);
                        src.setTiny(imageUriString);
                        PhotoResult photoResult = new PhotoResult(
                                (int) id,
                                0,
                                0,
                                "",
                                "",
                                "",
                                src,
                                displayName
                        );
                        newPhotoResults.add(photoResult);
                    }
                    runOnUiThread(() -> {
                        progressBar.setVisibility(View.GONE);
                        int startPosition = photoResultList.size();
                        photoResultList.addAll(newPhotoResults);
                        if (isGalleryMode && galleryAdapter != null) {
                            galleryAdapter.notifyItemRangeInserted(startPosition, newPhotoResults.size());
                        } else if (photoAdapter != null) {
                            photoAdapter.notifyItemRangeInserted(startPosition, newPhotoResults.size());
                        }
                    });
                }
            }
        }).start();
    }
    private void loadPhotosFromAssets() {
        try {
            InputStream inputStream = getAssets().open("photos_data.json");
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
            StringBuilder stringBuilder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                stringBuilder.append(line);
            }
            reader.close();
            String jsonString = stringBuilder.toString();
            JSONArray photosArray = new JSONArray(jsonString);
            List<PhotoResult> newPhotoResults = new ArrayList<>();
            for (int i = 0; i < photosArray.length(); i++) {
                JSONObject photoObject = photosArray.getJSONObject(i);
                JSONObject srcObject = photoObject.getJSONObject("src");
                Src src = new Src();
                src.setOriginal(srcObject.getString("original"));
                src.setMedium(srcObject.getString("medium"));
                src.setSmall(srcObject.getString("small"));
                src.setTiny(srcObject.getString("tiny"));
                PhotoResult photoResult = new PhotoResult(
                        photoObject.getInt("id"),
                        photoObject.getInt("width"),
                        photoObject.getInt("height"),
                        photoObject.getString("url"),
                        photoObject.getString("photographer"),
                        photoObject.getString("photographer_url"),
                        src,
                        photoObject.getString("alt")
                );
                newPhotoResults.add(photoResult);
            }
            int startPosition = photoResultList.size();
            photoResultList.addAll(newPhotoResults);
            if (isGalleryMode && galleryAdapter != null) {
                galleryAdapter.notifyItemRangeInserted(startPosition, newPhotoResults.size());
            } else if (photoAdapter != null) {
                photoAdapter.notifyItemRangeInserted(startPosition, newPhotoResults.size());
            }
        } catch (IOException | JSONException e) {
            Log.e("PhotoListActivity", "Error loading photos from assets", e);
            showToast("加载本地照片失败");
        }
    }
    private void fetchPhotos(String query, int perPage, int page) {
        PexelsApiService pexelsApiService = PexelsApiClient.getPexelsApi();
        Call<PexelsResponse> call = pexelsApiService.searchPhotos(API_KEY, query, perPage, page);
        call.enqueue(new Callback<PexelsResponse>() {
            @Override
            public void onResponse(Call<PexelsResponse> call, Response<PexelsResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<PhotoResult> photoResults = response.body().getPhotos();
                    if (photoResults != null && !photoResults.isEmpty()) {
                        List<PhotoResult> newPhotoResults = new ArrayList<>();
                        for (PhotoResult result : photoResults) {
                            newPhotoResults.add(new PhotoResult(result.getId(), result.getWidth(), result.getHeight(),
                                    result.getUrl(), result.getPhotographer(), result.getPhotographerUrl(), result.getSrc(), result.getAlt()));
                        }
                        int startPosition = photoResultList.size();
                        photoResultList.addAll(newPhotoResults);
                        if (isGalleryMode && galleryAdapter != null) {
                            galleryAdapter.notifyItemRangeInserted(startPosition, newPhotoResults.size());
                        } else if (photoAdapter != null) {
                            photoAdapter.notifyItemRangeInserted(startPosition, newPhotoResults.size());
                        }
                    }
                } else {
                    Log.e("PhotoListActivity", "Response unsuccessful");
                    showToast("无法加载照片");
                }
            }
            @Override
            public void onFailure(Call<PexelsResponse> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Log.e("PhotoListActivity", "API call failed: " + t.getMessage());
                showToast("加载失败，请重试");
            }
        });
    }
    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (isGalleryMode && galleryAdapter != null && galleryAdapter.getSelectedPhotos().size() > 0) {
            getMenuInflater().inflate(R.menu.menu_gallery_selection, menu);
            return true;
        }
        return super.onCreateOptionsMenu(menu);
    }
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_confirm) {
            returnSelectedPhotos();
            return true;
        } else if (id == R.id.action_cancel) {
            if (galleryAdapter != null) {
                galleryAdapter.clearSelection();
            }
            return true;
        } else {
            return super.onOptionsItemSelected(item);
        }
    }
}
