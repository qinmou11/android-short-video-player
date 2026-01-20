# MediaTest 项目

MediaTest 是一个基于 Android 平台的多媒体测试应用，主要功能包括视频播放、图片展示、论坛浏览和社交聊天等。

## 项目结构

```
app/
├── src/
│   ├── main/
│   │   ├── java/com/example/mediatest/
│   │   │   ├── cache/           # 缓存管理
│   │   │   ├── data/            # 数据模型
│   │   │   ├── db/              # 数据库
│   │   │   ├── manager/         # 管理器
│   │   │   ├── network/         # 网络请求
│   │   │   ├── service/         # 服务
│   │   │   ├── ui/              # UI 组件
│   │   │   ├── utils/           # 工具类
│   │   │   ├── worker/          # 工作线程
│   │   │   ├── MainActivity.java   # 主活动
│   │   │   └── MyApplication.java  # 应用入口
│   │   ├── res/                 # 资源文件
│   │   └── assets/              # 静态资源
│   └── test/                    # 测试代码
└── build.gradle.kts             # 构建配置
```

## 主要功能

### 1. 视频播放（Page 1）
- 垂直滑动视频列表
- 自动播放功能
- 视频暂停/播放控制
- 视频进度条
- 手势控制（双击暂停/播放，长按2倍速）

### 2. 论坛浏览（Page 2）
- 文字、图片、视频内容展示
- 模拟今日头条风格的假搜索框
- 视频播放功能

### 3. 社交聊天（Page 3）
- 好友列表
- 聊天界面
- 随机生成的聊天内容

### 4. 首页（Page 4）
- 瀑布流图片展示
- CoordinatorLayout 布局
- CollapsingToolbarLayout 效果

### 5. 设置页面
- 微信风格的设置界面
- 自定义点击效果
- 退出登录功能

## 技术栈

- **语言**：Java + Kotlin
- **UI 框架**：Android 原生 + Jetpack Compose
- **视频播放**：ExoPlayer + SurfaceView + MediaPlayer
- **图片加载**：Glide
- **网络请求**：Retrofit
- **数据库**：Room
- **缓存**：自定义缓存管理器
- **其他**：ViewPager2、RecyclerView、CoordinatorLayout

## 如何运行

### 前置条件
- Android Studio Arctic Fox 或更高版本
- Android SDK 31 或更高版本
- Java 8 或更高版本
- Kotlin 1.5.0 或更高版本

### 步骤
1. 克隆项目到本地
2. 在 Android Studio 中打开项目
3. 等待 Gradle 同步完成
4. 连接 Android 设备或启动模拟器
5. 点击 "Run" 按钮运行应用

## 测试账号

- 用户名：test
- 密码：123456

## 注意事项

1. 应用使用了网络图片和视频资源，请确保设备连接网络
2. 首次运行时可能会加载较慢，因为需要缓存图片和视频
3. 部分功能需要相机、存储等权限，请在运行时授予

## 项目特点

- 模块化设计，代码结构清晰
- 支持多种多媒体格式
- 优化的视频播放性能
- 流畅的用户界面
- 响应式布局，适配不同屏幕尺寸

## 贡献

欢迎提交 Issue 和 Pull Request 来帮助改进这个项目！

## 许可证

MIT License
