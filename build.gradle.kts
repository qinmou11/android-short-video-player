
// Top-level build file where you can add configuration options common to all sub-projects/modules.

buildscript {

    repositories {
//        maven { url = uri("https://oss.sonatype.org/content/repositories/snapshots/") }
//        maven { url = uri("https://jcenter.bintray.com/com/") }
        mavenCentral()
        google()
    }
    dependencies {
        classpath ("io.realm:realm-gradle-plugin:10.19.0")
//        classpath ("com.apollographql.apollo:apollo-gradle-plugin:1.0.1")
        classpath ("org.jetbrains.kotlin:kotlin-gradle-plugin:2.1.20")
        classpath ("com.google.protobuf:protobuf-gradle-plugin:0.8.17")
    }
}



plugins {
    id("com.android.application") version "8.9.2" apply false
    id("com.android.library") version "8.9.2" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.1.20" apply false
    id("org.jetbrains.kotlin.android") version "2.1.20" apply false

    id("com.google.devtools.ksp") version "2.1.20-2.0.0" apply false
//    id ("org.jetbrains.kotlin.jvm") version "1.7.1" apply false
}

