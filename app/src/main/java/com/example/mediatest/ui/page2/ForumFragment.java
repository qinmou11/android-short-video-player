package com.example.mediatest.ui.page2;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.content.res.AssetManager;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.mediatest.R;
import com.example.mediatest.ui.page2.adapter.ForumAdapter;
import com.example.mediatest.ui.page2.model.ForumItem;
import com.example.mediatest.ui.page2.model.ImageItem;
import com.example.mediatest.ui.page2.model.TextItem;
import com.example.mediatest.ui.page2.model.VideoItem;
import com.example.mediatest.ui.page2.model.ContentType;
import com.example.mediatest.ui.page2.model.ContentData;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ForumFragment extends Fragment {

    private RecyclerView recyclerView;
    private ForumAdapter adapter;
    private List<ForumItem> itemList;
    private List<String> urlList;
    private List<String> videoUrlList;
    private List<ContentData> imageContents;
    private List<ContentData> textContents;
    private List<ContentData> videoContents;
    private boolean isLoading = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fg_forum, container, false);
        LinearLayout searchContainer = view.findViewById(R.id.searchContainer);
        searchContainer.setOnClickListener(v -> {
            Toast.makeText(getContext(), "搜索功能暂未开放", Toast.LENGTH_SHORT).show();
        });
        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        itemList = new ArrayList<>();
        urlList = new ArrayList<>();
        videoUrlList = new ArrayList<>();
        imageContents = new ArrayList<>();
        textContents = new ArrayList<>();
        videoContents = new ArrayList<>();
        loadUrlsFromAssets("small.txt");
        loadUrlsFromAssets("video_urls.txt");
        initContentData();
        adapter = new ForumAdapter(itemList, videoUrlList, getContext());
        recyclerView.setAdapter(adapter);
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                LinearLayoutManager layoutManager = (LinearLayoutManager) recyclerView.getLayoutManager();
                if (layoutManager == null) {
                    return;
                }
                int totalItemCount = layoutManager.getItemCount();
                int lastVisibleItemPosition = layoutManager.findLastVisibleItemPosition();
                if (!isLoading && lastVisibleItemPosition + 1 >= totalItemCount) {
                    loadMoreData();
                }
            }
        });
        loadInitialData();
        return view;
    }

    private void initContentData() {
        try {
            imageContents.add(new ContentData(getString(R.string.forum_image_title_1), ""));
            imageContents.add(new ContentData(getString(R.string.forum_image_title_2), ""));
            imageContents.add(new ContentData(getString(R.string.forum_image_title_3), ""));
            imageContents.add(new ContentData(getString(R.string.forum_image_title_4), ""));
            imageContents.add(new ContentData(getString(R.string.forum_image_title_5), ""));
            textContents.add(new ContentData(getString(R.string.forum_image_title_1), getString(R.string.forum_text_content_1)));
            textContents.add(new ContentData(getString(R.string.forum_image_title_2), getString(R.string.forum_text_content_2)));
            textContents.add(new ContentData(getString(R.string.forum_image_title_3), getString(R.string.forum_text_content_3)));
            videoContents.add(new ContentData(getString(R.string.forum_video_title_1), ""));
            videoContents.add(new ContentData(getString(R.string.forum_video_title_2), ""));
            videoContents.add(new ContentData(getString(R.string.forum_video_title_3), ""));
            videoContents.add(new ContentData(getString(R.string.forum_video_title_4), ""));
            videoContents.add(new ContentData(getString(R.string.forum_video_title_5), ""));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadUrlsFromAssets(String fileName) {
        try {
            AssetManager assetManager = requireContext().getAssets();
            BufferedReader reader = new BufferedReader(new InputStreamReader(assetManager.open(fileName)));
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmedLine = line.trim();
                if (!trimmedLine.isEmpty()) {
                    if (fileName.equals("video_urls.txt")) {
                        videoUrlList.add(trimmedLine);
                    } else {
                        urlList.add(trimmedLine);
                    }
                }
            }
            reader.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String getRandomUrl() {
        if (urlList.isEmpty()) {
            return "";
        }
        Random random = new Random();
        return urlList.get(random.nextInt(urlList.size()));
    }

    private String getRandomVideoUrl() {
        if (videoUrlList.isEmpty()) {
            return "";
        }
        Random random = new Random();
        return videoUrlList.get(random.nextInt(videoUrlList.size()));
    }

    private void loadInitialData() {
        List<ForumItem> initialData = generateMockData(10);
        itemList.addAll(initialData);
        adapter.notifyDataSetChanged();
    }

    private void loadMoreData() {
        isLoading = true;
        recyclerView.postDelayed(() -> {
            List<ForumItem> moreData = generateMockData(10);
            itemList.addAll(moreData);
            adapter.notifyDataSetChanged();
            isLoading = false;
        }, 1000);
    }

    private List<ForumItem> generateMockData(int count) {
        List<ForumItem> data = new ArrayList<>();
        Random random = new Random();
        for (int i = 0; i < count; i++) {
            ContentType type = ContentType.values()[random.nextInt(ContentType.values().length)];
            switch (type) {
                case VIDEO:
                    if (!videoContents.isEmpty()) {
                        int videoIndex = random.nextInt(videoContents.size());
                        ContentData videoContent = videoContents.get(videoIndex);
                        data.add(new VideoItem(videoContent.getTitle(), getRandomVideoUrl()));
                    }
                    break;
                case TEXT:
                    if (!textContents.isEmpty()) {
                        int textIndex = random.nextInt(textContents.size());
                        ContentData textContent = textContents.get(textIndex);
                        data.add(new TextItem(
                                textContent.getTitle(),
                                textContent.getContent(),
                                getRandomUrl()
                        ));
                    }
                    break;
                case IMAGE:
                    if (!imageContents.isEmpty()) {
                        int imageIndex = random.nextInt(imageContents.size());
                        ContentData imageContent = imageContents.get(imageIndex);
                        data.add(new ImageItem(
                                imageContent.getTitle(),
                                getRandomUrl(),
                                getRandomUrl(),
                                getRandomUrl()
                        ));
                    }
                    break;
            }
        }
        return data;
    }
}
