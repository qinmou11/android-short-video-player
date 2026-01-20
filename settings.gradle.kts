pluginManagement {
    repositories {

//        maven ("https://maven.aliyun.com/nexus/content/groups/public")
//        maven ("https://repo1.maven.org/maven2/")
//        maven ("https://maven.aliyun.com/repository/central")
//        maven ("https://maven.aliyun.com/repository/jcenter")
//        maven ("https://maven.aliyun.com/repository/google")
//        maven ("https://maven.aliyun.com/repository/gradle-plugin")
//        maven ("https://maven.aliyun.com/repository/public")

//        maven { url "https://maven.aliyun.com/nexus/content/groups/public"}
//        maven { url "https://repo1.maven.org/maven2/"}
//        maven { url "https://maven.aliyun.com/repository/central"}
//        maven { url "https://maven.aliyun.com/repository/jcenter"}
//        maven { url "https://maven.aliyun.com/repository/google"}
//        maven { url "https://maven.aliyun.com/repository/gradle-plugin"}
//        maven { url "https://maven.aliyun.com/repository/public"}

        maven ("https://jitpack.io")
        mavenCentral()
        google()
        mavenLocal()
        gradlePluginPortal()


    }
}
dependencyResolutionManagement {
//    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {

//        maven ("https://maven.aliyun.com/nexus/content/groups/public")
//        maven ("https://repo1.maven.org/maven2/")
//        maven ("https://maven.aliyun.com/repository/central")
//        maven ("https://maven.aliyun.com/repository/jcenter")
//        maven ("https://maven.aliyun.com/repository/google")
//        maven ("https://maven.aliyun.com/repository/gradle-plugin")
//        maven ("https://maven.aliyun.com/repository/public")
//        maven ("https://jitpack.io")
        mavenCentral()
        google()
        mavenLocal()
        gradlePluginPortal()
    }
}

rootProject.name = "MediaTest"
include(":app")