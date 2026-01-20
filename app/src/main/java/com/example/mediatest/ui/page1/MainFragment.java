package com.example.mediatest.ui.page1;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.media3.common.util.UnstableApi;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;
import com.example.mediatest.MainActivity;
import com.example.mediatest.R;
import com.example.mediatest.ui.activity.SearchActivity;
import com.example.mediatest.ui.page1.adapter.TabAdapter;
import com.example.mediatest.ui.page1.fragment.VideoFragment;
import com.example.mediatest.ui.viewmodel.VideoViewModel;
import androidx.lifecycle.ViewModelProvider;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
@UnstableApi
public class MainFragment extends Fragment {
    private ViewPager2 videoViewPager;
    private ViewPager2 tabContentViewPager;
    private RecyclerView recyclerViewTabs;
    private List<String> videoUrls;
    private VideoPagerAdapter pagerAdapter;
    private int currentTabIndex = 0;
    
    private VideoViewModel viewModel;
    public static MainFragment newInstance() {
        return new MainFragment();
    }
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fg_main, container, false);
        
        viewModel = new ViewModelProvider(this).get(VideoViewModel.class);
        
        viewModel.getVideoUrls().observe(getViewLifecycleOwner(), urls -> {
            if (urls != null && !urls.isEmpty()) {
                videoUrls = new ArrayList<>(urls);
                if (pagerAdapter != null) {
                    pagerAdapter.notifyDataSetChanged();
                }
            }
        });
        
        viewModel.isLoading().observe(getViewLifecycleOwner(), isLoading -> {
        });
        
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
            }
        });
        recyclerViewTabs = view.findViewById(R.id.recyclerViewTabs);
        LinearLayoutManager tabLayoutManager = new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, true);
        tabLayoutManager.setStackFromEnd(true);
        recyclerViewTabs.setLayoutManager(tabLayoutManager);
        List<String> tabNames = Arrays.asList("推荐", "关注", "本地", "商城", "团购", "直播", "热点");
        TabAdapter tabAdapter = new TabAdapter(tabNames, getContext());
        recyclerViewTabs.setAdapter(tabAdapter);
        
        recyclerViewTabs.post(() -> {
            recyclerViewTabs.scrollToPosition(0);
        });
        
        tabAdapter.setOnTabClickListener(position -> {
            currentTabIndex = position;
            if (viewModel != null) {
                viewModel.switchTab(position);
            }
            if (tabContentViewPager != null) {
                tabContentViewPager.setCurrentItem(position, true);
            }
        });
        videoViewPager = view.findViewById(R.id.videoViewPager);
        videoViewPager.setOrientation(ViewPager2.ORIENTATION_VERTICAL);
        
        videoViewPager.setUserInputEnabled(true);
        RecyclerView recyclerView = (RecyclerView) videoViewPager.getChildAt(0);
        recyclerView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        
        videoViewPager.setOffscreenPageLimit(1);
        Objects.requireNonNull(recyclerView.getLayoutManager()).setItemPrefetchEnabled(true);
        
        videoViewPager.setPageTransformer((page, position) -> {
            page.setAlpha(1 - Math.abs(position));
            float scale = 1 - Math.abs(position) * 0.1f;
            page.setScaleX(scale);
            page.setScaleY(scale);
        });
        videoUrls = new ArrayList<>();
        viewModel.loadVideoUrls(true);
        pagerAdapter = new VideoPagerAdapter(this);
        videoViewPager.setAdapter(pagerAdapter);
        videoViewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            private int currentPlayingPosition = -1;
            
            @Override
            public void onPageScrollStateChanged(int state) {
                super.onPageScrollStateChanged(state);
                
                if (state == ViewPager2.SCROLL_STATE_DRAGGING) {
                    pauseAllVideosImmediately();
                } else if (state == ViewPager2.SCROLL_STATE_IDLE) {
                    int position = videoViewPager.getCurrentItem();
                    playVideoAtPosition(position);
                }
            }
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                pauseAllVideosImmediately();
                currentPlayingPosition = position;
            }
        });
        return view;
    }
    private class VideoPagerAdapter extends FragmentStateAdapter {
        public VideoPagerAdapter(@NonNull Fragment fragment) {
            super(fragment);
        }
        @NonNull
        @Override
        public Fragment createFragment(int position) {
            boolean isFirstVideo = (position == 0);
            VideoFragment fragment = VideoFragment.newInstance(videoUrls.get(position), isFirstVideo);
            
            fragment.setTabSwipeListener(new VideoFragment.OnTabSwipeListener() {
                @Override
                public void onSwipeLeft() {
                    handleTabSwipeLeft();
                }
                @Override
                public void onSwipeRight() {
                    handleTabSwipeRight();
                }
            });
            
            return fragment;
        }
        @Override
        public int getItemCount() {
            return videoUrls.size();
        }
    }
    private VideoFragment getCurrentVideoFragment() {
        return (VideoFragment) getChildFragmentManager().findFragmentByTag("f" + videoViewPager.getCurrentItem());
    }
    private VideoFragment getVideoFragmentAt(int position) {
        return (VideoFragment) getChildFragmentManager().findFragmentByTag("f" + position);
    }
    private void cleanupInvisibleFragments() {
    }
    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ImageView btnMenu = view.findViewById(R.id.btn_menu);
        btnMenu.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openDrawer();
            }
        });
        ImageView btnSearch = view.findViewById(R.id.btn_search);
        btnSearch.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), SearchActivity.class);
            startActivity(intent);
        });
    }
    @Override
    public void onPause() {
        super.onPause();
        pauseCurrentVideo();
    }
    public void pauseCurrentVideo() {
        int currentItem = videoViewPager.getCurrentItem();
        VideoFragment fragment = getVideoFragmentAt(currentItem);
        if (fragment != null) {
            fragment.pauseVideo();
        }
    }
    
    private void pauseAllVideos() {
        for (int i = 0; i < videoUrls.size(); i++) {
            VideoFragment fragment = getVideoFragmentAt(i);
            if (fragment != null) {
                fragment.pauseVideo();
            }
        }
    }
    
    private void pauseAllVideosImmediately() {
        int currentItem = videoViewPager.getCurrentItem();
        for (int i = 0; i < pagerAdapter.getItemCount(); i++) {
            VideoFragment fragment = getVideoFragmentAt(i);
            if (fragment != null && fragment.isAdded()) {
                fragment.pauseVideo();
                fragment.stopProgressUpdate();
            }
        }
    }
    
    private void playVideoAtPosition(int position) {
        pauseAllVideosImmediately();
        
        VideoFragment fragment = getVideoFragmentAt(position);
        if (fragment != null && fragment.isAdded() && fragment.isVisible()) {
            fragment.getView().postDelayed(() -> {
                if (fragment.isAdded() && fragment.isVisible() && !fragment.isDetached()) {
                    fragment.resumeVideo();
                }
            },10);
        }
    }
    
    public void handleTabSwipeLeft() {
        List<String> tabNames = Arrays.asList("推荐", "关注", "本地", "商城", "团购", "直播", "热点");
        if (currentTabIndex < tabNames.size() - 1) {
            currentTabIndex++;
            updateTabSelection(currentTabIndex);
            Toast.makeText(getContext(), "切换到: " + tabNames.get(currentTabIndex), Toast.LENGTH_SHORT).show();
        }
    }
    
    public void handleTabSwipeRight() {
        List<String> tabNames = Arrays.asList("推荐", "关注", "本地", "商城", "团购", "直播", "热点");
        if (currentTabIndex > 0) {
            currentTabIndex--;
            updateTabSelection(currentTabIndex);
            Toast.makeText(getContext(), "切换到: " + tabNames.get(currentTabIndex), Toast.LENGTH_SHORT).show();
        }
    }
    
    private void updateTabSelection(int position) {
        if (recyclerViewTabs != null && recyclerViewTabs.getAdapter() instanceof TabAdapter) {
            ((TabAdapter) recyclerViewTabs.getAdapter()).setSelectedPosition(position);
            recyclerViewTabs.smoothScrollToPosition(position);
        }
    }
}
