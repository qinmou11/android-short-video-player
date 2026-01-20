import java.util.Properties

plugins {
    id("com.google.devtools.ksp")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("kotlin-parcelize")

//    id("com.apollographql.android")



}

// 初始化设置
val localProperties = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localProperties.load(localPropertiesFile.inputStream())
} else {
    throw GradleException("local.properties file not found!")
}

// 获取密钥值
val heApiKey: String = localProperties.getProperty("HE_API_KEY") ?: ""
val heSecretKey: String = localProperties.getProperty("HE_SECRET_KEY") ?: ""
val pexelsApiKey: String = localProperties.getProperty("Pexels_API_KEY") ?: ""


android {
    namespace = "com.example.mediatest"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.mediatest"
        minSdk = 31
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"



        buildConfigField("String", "HE_API_KEY", "\"$heApiKey\"")
        buildConfigField("String", "HE_SECRET_KEY", "\"$heSecretKey\"")
        buildConfigField("String", "Pexels_API_KEY", "\"$pexelsApiKey\"")
    }
    signingConfigs {
        create("release") {
            storeFile = file(rootProject.file("my-release-key.jks"))
            storePassword = ""
            keyAlias = "my-key-alias"
            keyPassword = ""
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
//            signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }


    buildFeatures {
        compose = true  // 启用 Compose
        buildConfig = true
        viewBinding = true
        aidl = true
    }
    composeOptions {
//        kotlinCompilerExtensionVersion = "1.6.0"  // 使用 Compose Compiler
//        suppressKotlinVersionCompatibilityCheck = true  // 禁用版本兼容性检查
    }
//    realm {
//        syncEnable = true
//    }
}

configurations.all {
    resolutionStrategy.force ("androidx.annotation:annotation-jvm:1.8.2")
}


dependencies {



//    implementation("com.squareup.moshi:moshi:1.15.2")

    implementation(files("libs\\QWeather_Public_Android_V4.17.jar"))
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.1")
    implementation(platform("androidx.compose:compose-bom:2024.09.00"))
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity:1.8.0")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.09.00"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling:1.7.4")

//    implementation ("com.danikula:videocache:2.7.1")
    implementation ("androidx.work:work-runtime:2.8.0")

    // RxJava 异步
    implementation ("io.reactivex.rxjava3:rxjava:3.1.8")
    implementation ("io.reactivex.rxjava3:rxandroid:3.0.2")


//    implementation ("com.github.NodeMedia:NodeMediaClient-Android:3.2.9")
//    implementation ("com.github.wseemann:FFmpegMediaMetadataRetriever:2.0.0")
    
//    implementation ("com.arthenica:ffmpeg-kit-full:6.0-2.LTS")
//    implementation ("com.arthenica:ffmpeg-kit-full-gpl:6.0-2.LTS")

    implementation ("com.tencent:mmkv:2.2.2")
//    implementation("io.realm.kotlin:library-base:1.9.0")
//    implementation ("io.realm:realm-android-library:10.19.0")
//    implementation ("io.realm:realm-gradle-plugin:10.19.0")

    implementation("androidx.room:room-runtime:2.6.1")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    ksp("androidx.room:room-compiler:2.6.1")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.8.3")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.3")


    implementation ("com.journeyapps:zxing-android-embedded:4.3.0")
    implementation ("com.google.zxing:core:3.4.1")
    implementation ("com.google.mlkit:barcode-scanning:17.3.0")

    // 官方对 camera 的支持
    // The following line is optional, as the core library is included indirectly by camera-camera2
    implementation("androidx.camera:camera-core:1.5.0-alpha01")
    implementation("androidx.camera:camera-camera2:1.5.0-alpha01")
    implementation("androidx.camera:camera-lifecycle:1.5.0-alpha01")// If you want to additionally use the CameraX Lifecycle library
    implementation("androidx.camera:camera-video:1.5.0-alpha01")// If you want to additionally use the CameraX VideoCapture library
    implementation("androidx.camera:camera-view:1.5.0-alpha01") // If you want to additionally use the CameraX View class
    implementation("androidx.camera:camera-mlkit-vision:1.5.0-alpha01")// If you want to additionally add CameraX ML Kit Vision Integration
    implementation("androidx.camera:camera-extensions:1.5.0-alpha01")// If you want to additionally use the CameraX Extensions library

    implementation("androidx.compose.ui:ui:1.7.4")
    implementation("androidx.compose.material:material:1.7.4")
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation("androidx.compose.ui:ui-tooling-preview:1.7.4")
    implementation("androidx.compose.compiler:compiler:1.5.14")
    implementation("androidx.compose.material:material-icons-extended:1.7.4")

    implementation ("io.coil-kt:coil:2.7.0")


    implementation ("androidx.viewpager2:viewpager2:1.0.0")

//    implementation ("com.google.android.exoplayer:exoplayer:2.18.5")
    implementation ("androidx.media3:media3-exoplayer:1.6.1")
    implementation ("androidx.media3:media3-ui:1.6.1")

    implementation ("com.github.bumptech.glide:glide:4.15.1")

    implementation ("com.squareup.picasso:picasso:2.71828")
    implementation ("com.squareup.retrofit2:retrofit:2.9.0")
    implementation ("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation ("com.squareup.okhttp3:logging-interceptor:4.12.0")
    implementation ("com.squareup.okhttp3:okhttp:4.12.0")
    implementation ("com.jakewharton.picasso:picasso2-okhttp3-downloader:1.1.0")
//    implementation ("com.apollographql.apollo3:apollo-runtime:3.6.0")

//    implementation ("androidx.fragment:fragment:1.6.1")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.annotation:annotation-jvm:1.9.1")
    implementation ("androidx.annotation:annotation:1.9.1")
    implementation("com.google.firebase:firebase-firestore:25.1.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    debugImplementation("com.squareup.leakcanary:leakcanary-android:2.12")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}
