package com.example.mediatest.ui.page4;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.mediatest.R;
import com.example.mediatest.ui.model.UserProfile;
import com.example.mediatest.ui.activity.SettingsActivity;
import com.example.mediatest.ui.page4.adapter.HomeAdapter;
import com.example.mediatest.utils.ThreadPoolManager;
import com.example.mediatest.utils.ToastUtils;
import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private ImageView ivAvatar;
    private ImageView ivBackground;
    private ImageView ivSetting;
    private TextView tvBio;
    private RecyclerView recyclerViewCards;

    public static HomeFragment newInstance() {
        HomeFragment fragment = new HomeFragment();
        return fragment;
    }
    private TextView tvLikes, tvFriends, tvFollows, tvFollowers;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fg_home, container, false);
        ivAvatar = view.findViewById(R.id.iv_avatar);
        ivBackground = view.findViewById(R.id.iv_background);
        ivSetting = view.findViewById(R.id.image_set);
        tvBio = view.findViewById(R.id.tv_bio);
        recyclerViewCards = view.findViewById(R.id.recycler_view_cards);
        tvLikes = view.findViewById(R.id.tv_likes);
        tvFriends = view.findViewById(R.id.tv_friends);
        tvFollows = view.findViewById(R.id.tv_follows);
        tvFollowers = view.findViewById(R.id.tv_followers);
        ivSetting.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ToastUtils.showCustomToast(getContext(), "这是一个自定义 Toast");
                Intent intent = new Intent(getContext(), SettingsActivity.class);
                startActivity(intent);
            }
        });
        ivAvatar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(getContext(), "头像点击", Toast.LENGTH_SHORT).show();
            }
        });
        tvBio.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(getContext(), "编辑资料点击", Toast.LENGTH_SHORT).show();
            }
        });
        GridLayoutManager layoutManager = new GridLayoutManager(getContext(), 3);
        recyclerViewCards.setLayoutManager(layoutManager);
        view.post(new Runnable() {
            @Override
            public void run() {
                com.example.mediatest.utils.ThreadPoolManager.getInstance().executeIO(new Runnable() {
                    @Override
                    public void run() {
                        final int likes = 1000 + (int) (Math.random() * 9000);
                        final int friends = 50 + (int) (Math.random() * 200);
                        final int follows = 30 + (int) (Math.random() * 150);
                        final int followers = 800 + (int) (Math.random() * 5000);
                        com.example.mediatest.utils.ThreadPoolManager.getInstance().runOnMainThread(new Runnable() {
                            @Override
                            public void run() {
                                if (tvLikes != null) {
                                    tvLikes.setText(formatNumber(likes));
                                }
                                if (tvFriends != null) {
                                    tvFriends.setText(formatNumber(friends));
                                }
                                if (tvFollows != null) {
                                    tvFollows.setText(formatNumber(follows));
                                }
                                if (tvFollowers != null) {
                                    tvFollowers.setText(formatNumber(followers));
                                }
                                if (tvBio != null) {
                                    tvBio.setText("编辑你的个人信息");
                                }
                                setupRecyclerView();
                                loadUserProfile();
                            }
                        });
                    }
                });
            }
        });
        return view;
    }

    private void loadUserProfile() {
        UserProfile userProfile = new UserProfile(
                1,
                "用户名",
                "https://picsum.photos/id/64/200/200",
                "https://picsum.photos/id/1015/800/400",
                "编辑你的个人信息"
        );
        if (isAdded()) {
            Glide.with(this)
                    .load(userProfile.getAvatarUrl())
                    .placeholder(R.drawable.image3)
                    .into(ivAvatar);
            Glide.with(this)
                    .load(userProfile.getBackgroundUrl())
                    .placeholder(R.drawable.image6)
                    .into(ivBackground);
        }
    }

    private String formatNumber(int number) {
        if (number >= 10000) {
            return (number / 10000) + "w";
        } else if (number >= 1000) {
            return (number / 1000) + "k";
        }
        return String.valueOf(number);
    }

    private void setupRecyclerView() {
        ThreadPoolManager.getInstance().executeIO(() -> {
            final HomeAdapter adapter = new HomeAdapter(getContext());
            ThreadPoolManager.getInstance().runOnMainThread(() -> recyclerViewCards.setAdapter(adapter));
        });
    }
}
