package com.example.mediatest.ui.page1.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import com.example.mediatest.ui.page1.fragment.VideoFragment;
import java.util.List;

public class VideoPagerAdapter extends FragmentStateAdapter {

    private final List<String> videoUrls;

    public VideoPagerAdapter(@NonNull Fragment fragment, List<String> videoUrls) {
        super(fragment);
        this.videoUrls = videoUrls;
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return VideoFragment.newInstance(
                videoUrls.get(position)
        );
    }

    @Override
    public int getItemCount() {
        return videoUrls.size();
    }
}
