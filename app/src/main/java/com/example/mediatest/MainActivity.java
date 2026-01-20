package com.example.mediatest;
import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.ExperimentalGetImage;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.media3.common.util.UnstableApi;

import com.bumptech.glide.Glide;
import com.example.mediatest.ui.activity.CameraActivity;
import com.example.mediatest.ui.activity.LoginActivity;
import com.example.mediatest.ui.activity.ScanActivity;
import com.example.mediatest.ui.activity.SettingsActivity;
import com.example.mediatest.ui.model.OtherUserModel;
import com.example.mediatest.ui.page1.MainFragment;
import com.example.mediatest.ui.page2.ForumFragment;
import com.example.mediatest.ui.page3.FriendFragment;
import com.example.mediatest.ui.page4.HomeFragment;
import com.example.mediatest.ui.page4.adapter.HomeOtherAdapter;
import com.example.mediatest.ui.loader.OtherUserLoader;
import com.example.mediatest.utils.WeatherUtils;
import com.google.android.material.navigation.NavigationView;
import android.content.Context;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
@RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
public class MainActivity extends AppCompatActivity implements RadioGroup.OnCheckedChangeListener {
    private RadioGroup rg_tab_bar;
    private RadioButton rb_main;
    private RadioButton rb_home;
    @UnstableApi
    private MainFragment fg1;
    private ForumFragment fg2;
    private FriendFragment fg3;
    private HomeFragment fg4;
    private FragmentManager fManager;
    private DrawerLayout drawerLayout;
    private ActionBarDrawerToggle toggle;
    private NavigationView navigationView;
    private TextView weatherText;
    private TextView locationText;
    private ExecutorService executorService;
    private boolean isDrawerInitialized = false;
    private boolean isRightDrawerInitialized = false;
    private View mainContent;
    private final String[] requiredPermissions = new String[] {
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.CAMERA,
            Manifest.permission.INTERNET,
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.POST_NOTIFICATIONS,
            Manifest.permission.ACCESS_BACKGROUND_LOCATION
    };
    private static final int PERMISSION_REQUEST_CODE = 1001;
    @Override
    @SuppressLint("MissingInflatedId")
    @UnstableApi
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(R.style.Theme_MediaTest);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        fManager = getSupportFragmentManager();
        
        if (savedInstanceState != null) {
            fg1 = (MainFragment) fManager.findFragmentByTag("fg1");
            fg2 = (ForumFragment) fManager.findFragmentByTag("fg2");
            fg3 = (FriendFragment) fManager.findFragmentByTag("fg3");
            fg4 = (HomeFragment) fManager.findFragmentByTag("fg4");
        }
        
        drawerLayout = findViewById(R.id.drawer_layout);
        
        rg_tab_bar = findViewById(R.id.rg_tab_bar);
        rg_tab_bar.setOnCheckedChangeListener(this);
        rb_main = findViewById(R.id.rb_main);
        rb_home = findViewById(R.id.rb_home);
        rb_main.setChecked(true);
        ImageView centerIcon = findViewById(R.id.center_icon);
        centerIcon.setOnClickListener(v -> {
            if (fg1 != null) {
                fg1.pauseCurrentVideo();
            }
            Intent intent = new Intent(this, CameraActivity.class);
            startActivity(intent);
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
        });
        executorService = Executors.newSingleThreadExecutor();
        initializeDrawer();
        initializeRightDrawer();
        requestPermissions();
    }
    private void requestPermissions() {
        boolean allPermissionsGranted = true;
        for (String permission : requiredPermissions) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                allPermissionsGranted = false;
                break;
            }
        }
        if (!allPermissionsGranted) {
            ActivityCompat.requestPermissions(this, requiredPermissions, PERMISSION_REQUEST_CODE);
        } else {
            Toast.makeText(this, "所有权限已授予", Toast.LENGTH_SHORT).show();
        }
    }
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            if (allGranted) {
                Toast.makeText(this, "所有权限已授予", Toast.LENGTH_SHORT).show();
            } else {
                onPermissionsDenied(permissions, grantResults);
            }
        }
    }
    private void onPermissionsDenied(String[] permissions, int[] grantResults) {
        StringBuilder deniedPermissions = new StringBuilder();
        for (int i = 0; i < permissions.length; i++) {
            if (grantResults[i] != PackageManager.PERMISSION_GRANTED) {
                deniedPermissions.append(permissions[i]).append(" ");
            }
        }
        Toast.makeText(this, "权限被拒绝: " + deniedPermissions.toString(), Toast.LENGTH_LONG).show();
    }
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        drawerLayout.closeDrawers();
        if (item.getItemId() == R.id.nav_home) {
            // 切换到 fg_home 页面
            FragmentTransaction fTransaction = fManager.beginTransaction();
            hideAllFragment(fTransaction);
            if (fg4 == null) {
                fg4 = HomeFragment.newInstance();
                fTransaction.add(R.id.ly_content, fg4, "fg4");
            } else {
                fTransaction.show(fg4);
            }
            fTransaction.commit();
            rb_main.setChecked(false);
            rb_home.setChecked(true);
        } else if (item.getItemId() == R.id.nav_item1) {
            Toast.makeText(MainActivity.this, "点击了选项1", Toast.LENGTH_SHORT).show();
        } else if (item.getItemId() == R.id.nav_item2) {
            Toast.makeText(MainActivity.this, "点击了选项2", Toast.LENGTH_SHORT).show();
        } else if (item.getItemId() == R.id.nav_item3) {
            Toast.makeText(MainActivity.this, "点击了选项3", Toast.LENGTH_SHORT).show();
        } else if (item.getItemId() == R.id.nav_item4) {
            Toast.makeText(MainActivity.this, "点击了选项4", Toast.LENGTH_SHORT).show();
        } else if (item.getItemId() == R.id.nav_settings) {
            Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
            startActivity(intent);
        }
        return true;
    }

    private void initializeDrawer() {
        if (isDrawerInitialized) return;
        
        isDrawerInitialized = true;
        
        mainContent = findViewById(R.id.main_content);
        
        FrameLayout navContainer = findViewById(R.id.nav_view_container);
        if (navigationView == null) {
            navigationView = new NavigationView(this);
            navigationView.setId(View.generateViewId());
            navigationView.inflateHeaderView(R.layout.nav_header);
            navigationView.inflateMenu(R.menu.drawer_menu);
            
            ViewGroup.LayoutParams existingParams = navContainer.getLayoutParams();
            DrawerLayout.LayoutParams containerParams;
            if (existingParams instanceof DrawerLayout.LayoutParams) {
                containerParams = (DrawerLayout.LayoutParams) existingParams;
                containerParams.width = (int) (getResources().getDisplayMetrics().widthPixels * (2.0 / 3.0));
            } else {
                containerParams = new DrawerLayout.LayoutParams(
                        (int) (getResources().getDisplayMetrics().widthPixels * (2.0 / 3.0)),
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        GravityCompat.START
                );
            }
            navContainer.setLayoutParams(containerParams);
            
            FrameLayout.LayoutParams navParams = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            );
            navigationView.setLayoutParams(navParams);
            
            navContainer.addView(navigationView);
        }
        
        toggle = new ActionBarDrawerToggle(this, drawerLayout, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        navigationView.setNavigationItemSelectedListener(this::onNavigationItemSelected);
        drawerLayout.addDrawerListener(new DrawerLayout.DrawerListener() {
            @Override
            public void onDrawerSlide(@NonNull View drawerView, float slideOffset) {
                // 获取滑栏的布局参数，判断是左侧还是右侧滑栏
                DrawerLayout.LayoutParams params = (DrawerLayout.LayoutParams) drawerView.getLayoutParams();
                if (params.gravity == GravityCompat.START) {
                    // 左侧滑栏滑动时移动 mainContent
                    mainContent.setTranslationX(drawerView.getWidth() * slideOffset);
                } else if (params.gravity == GravityCompat.END) {
                    // 右侧滑栏滑动时，主页慢慢退出（效果参考左边侧滑栏）
                    mainContent.setTranslationX(-drawerView.getWidth() * slideOffset);
                    // 添加透明度效果，使主页逐渐淡出
                    mainContent.setAlpha(1f - slideOffset * 0.7f);
                }
            }
            @Override
            public void onDrawerOpened(@NonNull View drawerView) {}
            @Override
            public void onDrawerClosed(@NonNull View drawerView) {
                // 重置 mainContent 位置和透明度
                mainContent.setTranslationX(0);
                mainContent.setAlpha(1f);
            }
            @Override
            public void onDrawerStateChanged(int newState) {}
        });
        View headerView = navigationView.getHeaderView(0);
        weatherText = headerView.findViewById(R.id.nav_header_weather);
        locationText = headerView.findViewById(R.id.nav_header_loc);
        weatherText.setOnClickListener(v -> {
            Toast.makeText(this, "发起定位", Toast.LENGTH_SHORT).show();
            WeatherUtils.queryWeather(this, weatherText, locationText);
        });
        Button scanButton = headerView.findViewById(R.id.nav_header_scan);
        scanButton.setOnClickListener(v -> {
            @OptIn(markerClass = ExperimentalGetImage.class)
            Intent intent = new Intent(MainActivity.this, ScanActivity.class);
            startActivity(intent);
        });
    }
    
    private View rightUserLayout;
    private ImageView ivOtherAvatar;
    private TextView tvOtherUsername;
    private TextView tvOtherUserId;
    private TextView tvOtherLikes;
    private TextView tvOtherFriends;
    private TextView tvOtherFollows;
    private TextView tvOtherFollowers;
    private TextView tvOtherBio;
    private Button btnFollow;
    private Button btnMessage;
    private ImageView ivOtherBackground;
    private RecyclerView rvOtherUserPosts;
    private void initializeRightDrawer() {
        if (isRightDrawerInitialized) return;
        
        isRightDrawerInitialized = true;
        
        mainContent = findViewById(R.id.main_content);
        
        FrameLayout rightNavContainer = findViewById(R.id.right_nav_view_container);
        
        // 设置右侧滑栏为全屏宽度
        ViewGroup.LayoutParams existingParams = rightNavContainer.getLayoutParams();
        DrawerLayout.LayoutParams containerParams;
        int screenWidth = getResources().getDisplayMetrics().widthPixels;
        if (existingParams instanceof DrawerLayout.LayoutParams) {
            containerParams = (DrawerLayout.LayoutParams) existingParams;
            containerParams.width = screenWidth;
        } else {
            containerParams = new DrawerLayout.LayoutParams(
                    screenWidth,
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    GravityCompat.END
            );
        }
        rightNavContainer.setLayoutParams(containerParams);
        
        // 清空右侧滑栏容器
        rightNavContainer.removeAllViews();
        
        // 加载 fg_other_user.xml 布局
        LayoutInflater inflater = LayoutInflater.from(this);
        rightUserLayout = inflater.inflate(R.layout.fg_other_user, null, false);
        
        // 确保右侧滑栏全屏
        FrameLayout.LayoutParams userLayoutParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        );
        rightUserLayout.setLayoutParams(userLayoutParams);
        
        // 初始化布局元素
        ivOtherBackground = rightUserLayout.findViewById(R.id.iv_background);
        ivOtherAvatar = rightUserLayout.findViewById(R.id.iv_avatar);
        tvOtherUsername = rightUserLayout.findViewById(R.id.tv_username);
        tvOtherUserId = rightUserLayout.findViewById(R.id.tv_user_id);
        tvOtherLikes = rightUserLayout.findViewById(R.id.tv_likes);
        tvOtherFriends = rightUserLayout.findViewById(R.id.tv_friends);
        tvOtherFollows = rightUserLayout.findViewById(R.id.tv_follows);
        tvOtherFollowers = rightUserLayout.findViewById(R.id.tv_followers);
        tvOtherBio = rightUserLayout.findViewById(R.id.tv_bio);
        btnFollow = rightUserLayout.findViewById(R.id.btn_follow);
        btnMessage = rightUserLayout.findViewById(R.id.btn_message);
        rvOtherUserPosts = rightUserLayout.findViewById(R.id.recycler_view_cards);
        
        // 初始化 RecyclerView
        if (rvOtherUserPosts != null) {
            GridLayoutManager layoutManager = new GridLayoutManager(this, 3);
            rvOtherUserPosts.setLayoutManager(layoutManager);
        }
        
        // 确保右侧滑栏容器的布局参数正确
        rightNavContainer.removeAllViews();
        // 确保 rightUserLayout 没有父视图
        if (rightUserLayout.getParent() != null) {
            ((ViewGroup) rightUserLayout.getParent()).removeView(rightUserLayout);
        }
        rightNavContainer.addView(rightUserLayout);
        
        // 设置关注按钮点击事件
        btnFollow.setOnClickListener(v -> {
            String text = btnFollow.getText().toString();
            if (text.equals("关注")) {
                btnFollow.setText("已关注");
                btnFollow.setBackgroundColor(getResources().getColor(R.color.div_white));
                Toast.makeText(MainActivity.this, "已关注", Toast.LENGTH_SHORT).show();
            } else {
                btnFollow.setText("关注");
                btnFollow.setBackgroundColor(getResources().getColor(R.color.div_white));
                Toast.makeText(MainActivity.this, "取消关注", Toast.LENGTH_SHORT).show();
            }
        });
        
        // 设置发消息按钮点击事件
        btnMessage.setOnClickListener(v -> {
            Toast.makeText(MainActivity.this, "发消息功能", Toast.LENGTH_SHORT).show();
        });
    }
    public void openDrawer() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            initializeDrawer();
            drawerLayout.openDrawer(GravityCompat.START);
        }
    }
    
    public void openRightDrawer(String videoUrl) {
        if (drawerLayout.isDrawerOpen(GravityCompat.END)) {
            drawerLayout.closeDrawer(GravityCompat.END);
        } else {
            initializeRightDrawer();
            // 根据视频URL更新右侧滑栏的用户数据
            updateRightUserLayout(videoUrl);
            drawerLayout.openDrawer(GravityCompat.END);
        }
    }
    
    private OtherUserLoader otherUserLoader;
    
    private void updateRightUserLayout(String videoUrl) {
        if (rightUserLayout == null) return;
        
        // 初始化 OtherUserLoader
        if (otherUserLoader == null) {
            otherUserLoader = OtherUserLoader.getInstance(this);
        }
        
        // 加载图片URLs
        otherUserLoader.loadImageUrls();
        
        // 获取或生成用户数据
        OtherUserModel userModel = otherUserLoader.getUserData(videoUrl);
        
        // 更新布局元素
        if (tvOtherUsername != null) {
            tvOtherUsername.setText(userModel.getUsername());
        }
        if (tvOtherUserId != null) {
            tvOtherUserId.setText(userModel.getUserId());
        }
        if (tvOtherLikes != null) {
            tvOtherLikes.setText(String.valueOf(userModel.getLikes()));
        }
        if (tvOtherFriends != null) {
            tvOtherFriends.setText(String.valueOf(userModel.getFriends()));
        }
        if (tvOtherFollows != null) {
            tvOtherFollows.setText(String.valueOf(userModel.getFollows()));
        }
        if (tvOtherFollowers != null) {
            tvOtherFollowers.setText(String.valueOf(userModel.getFollowers()));
        }
        if (tvOtherBio != null) {
            tvOtherBio.setText(userModel.getBio());
        }
        if (btnFollow != null) {
            btnFollow.setText(userModel.isFollowing() ? "已关注" : "关注");
        }
        
        // 更新图片
        if (ivOtherAvatar != null) {
            otherUserLoader.loadUserAvatar(userModel, ivOtherAvatar);
        }
        if (ivOtherBackground != null) {
            otherUserLoader.loadUserBackground(userModel, ivOtherBackground);
        }
        
        // 设置 RecyclerView 适配器
        if (rvOtherUserPosts != null) {
            HomeOtherAdapter adapter = new HomeOtherAdapter(this);
            rvOtherUserPosts.setAdapter(adapter);
        }
    }
    

    @Override
    @UnstableApi
    public void onCheckedChanged(RadioGroup group, int checkedId) {
        FragmentTransaction fTransaction = fManager.beginTransaction();
        SharedPreferences prefs = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);
        if (checkedId == R.id.rb_main) {
            hideAllFragment(fTransaction);
            if (fg1 == null) {
                fg1 = MainFragment.newInstance();
                fTransaction.add(R.id.ly_content, fg1, "fg1");
            } else {
                fTransaction.show(fg1);
            }
        } else if (checkedId == R.id.rb_home) {
            if (!isLoggedIn) {
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivityForResult(intent, 1);
                overridePendingTransition(R.anim.slide_in_bottom, R.anim.slide_out_top);
                rg_tab_bar.clearCheck();
                return;
            }
            hideAllFragment(fTransaction);
            if (fg4 == null) {
                fg4 = HomeFragment.newInstance();
                fTransaction.add(R.id.ly_content, fg4, "fg4");
            } else {
                fTransaction.show(fg4);
            }
        } else {
            hideAllFragment(fTransaction);
            if (checkedId == R.id.rb_status) {
                if (fg2 == null) {
                    fg2 = new ForumFragment();
                    fTransaction.add(R.id.ly_content, fg2, "fg2");
                } else {
                    fTransaction.show(fg2);
                }
            } else if (checkedId == R.id.rb_message) {
                if (fg3 == null) {
                    fg3 = FriendFragment.newInstance();
                    fTransaction.add(R.id.ly_content, fg3, "fg3");
                } else {
                    fTransaction.show(fg3);
                }
            }
        }
        fTransaction.commit();
    }
    @UnstableApi
    private void hideAllFragment(FragmentTransaction fragmentTransaction) {
        if (fg1 != null) fragmentTransaction.hide(fg1);
        if (fg2 != null) fragmentTransaction.hide(fg2);
        if (fg3 != null) fragmentTransaction.hide(fg3);
        if (fg4 != null) fragmentTransaction.hide(fg4);
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1) {
            if (resultCode == RESULT_OK) {
                SharedPreferences prefs = getSharedPreferences("MyPrefs", MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putBoolean("isLoggedIn", true);
                editor.apply();
            } else {
                rg_tab_bar.check(R.id.rb_main);
            }
        }
    }
    @Override
    public void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
}
