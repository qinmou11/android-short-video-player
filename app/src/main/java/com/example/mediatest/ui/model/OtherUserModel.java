package com.example.mediatest.ui.model;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class OtherUserModel {
    private String username;
    private String userId;
    private String avatarUrl;
    private String backgroundUrl;
    private int likes;
    private int friends;
    private int follows;
    private int followers;
    private String bio;
    private boolean isFollowing;
    
    // 缓存机制，根据视频URL生成唯一的用户数据
    private static final Map<String, OtherUserModel> userCache = new HashMap<>();
    private static final Random random = new Random();
    
    // 随机用户名列表
    private static final String[] USER_NAMES = {
        "用户123456", "创作者小明", "摄影师小李", "音乐人小张", "舞者小王",
        "旅行家小刘", "美食家小陈", "健身教练小赵", "时尚达人小周", "科技博主小吴",
        "游戏玩家小郑", "生活记录者小孙", "艺术爱好者小林", "教育工作者小杨", "职场达人小朱"
    };
    
    // 随机个人简介列表
    private static final String[] BIOS = {
        "记录美好生活", "分享精彩瞬间", "传递正能量", "追逐梦想的路上",
        "热爱生活，热爱分享", "用镜头捕捉美好", "用音乐表达情感", "用舞蹈诠释生命",
        "世界那么大，我想去看看", "美食是最好的治愈", "健身改变生活", "时尚是一种态度",
        "科技改变未来", "游戏人生，快乐至上", "生活需要仪式感", "艺术源于生活",
        "教育是心灵的对话", "职场如战场，勇者胜"
    };
    
    // 构造方法
    public OtherUserModel(String username, String userId, String avatarUrl, String backgroundUrl,
                         int likes, int friends, int follows, int followers, String bio, boolean isFollowing) {
        this.username = username;
        this.userId = userId;
        this.avatarUrl = avatarUrl;
        this.backgroundUrl = backgroundUrl;
        this.likes = likes;
        this.friends = friends;
        this.follows = follows;
        this.followers = followers;
        this.bio = bio;
        this.isFollowing = isFollowing;
    }
    
    // 根据视频URL获取或生成用户数据
    public static OtherUserModel getByVideoUrl(String videoUrl) {
        if (userCache.containsKey(videoUrl)) {
            return userCache.get(videoUrl);
        }
        
        // 根据视频URL生成种子，确保相同视频URL生成相同的用户数据
        long seed = videoUrl.hashCode();
        random.setSeed(seed);
        
        // 生成随机用户数据
        String username = USER_NAMES[random.nextInt(USER_NAMES.length)];
        String userId = "ID:" + (100000 + random.nextInt(900000));
        String avatarUrl = "avatar_" + (random.nextInt(6) + 1); // 假设有6个头像
        String backgroundUrl = "background_" + (random.nextInt(6) + 1); // 假设有6个背景
        int likes = 1000 + random.nextInt(99000);
        int friends = 50 + random.nextInt(950);
        int follows = 100 + random.nextInt(900);
        int followers = 500 + random.nextInt(99500);
        String bio = BIOS[random.nextInt(BIOS.length)];
        boolean isFollowing = random.nextBoolean();
        
        OtherUserModel userModel = new OtherUserModel(
                username, userId, avatarUrl, backgroundUrl,
                likes, friends, follows, followers, bio, isFollowing
        );
        
        // 缓存用户数据
        userCache.put(videoUrl, userModel);
        
        return userModel;
    }
    
    // 清除缓存
    public static void clearCache() {
        userCache.clear();
    }
    
    // Getter 和 Setter 方法
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public String getAvatarUrl() {
        return avatarUrl;
    }
    
    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }
    
    public String getBackgroundUrl() {
        return backgroundUrl;
    }
    
    public void setBackgroundUrl(String backgroundUrl) {
        this.backgroundUrl = backgroundUrl;
    }
    
    public int getLikes() {
        return likes;
    }
    
    public void setLikes(int likes) {
        this.likes = likes;
    }
    
    public int getFriends() {
        return friends;
    }
    
    public void setFriends(int friends) {
        this.friends = friends;
    }
    
    public int getFollows() {
        return follows;
    }
    
    public void setFollows(int follows) {
        this.follows = follows;
    }
    
    public int getFollowers() {
        return followers;
    }
    
    public void setFollowers(int followers) {
        this.followers = followers;
    }
    
    public String getBio() {
        return bio;
    }
    
    public void setBio(String bio) {
        this.bio = bio;
    }
    
    public boolean isFollowing() {
        return isFollowing;
    }
    
    public void setFollowing(boolean following) {
        isFollowing = following;
    }
}