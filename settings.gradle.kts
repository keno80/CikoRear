pluginManagement {
    repositories {
        // Mirrors first: direct repo1.maven.org is unreliable behind this machine's proxy.
        maven("https://maven.aliyun.com/repository/google")
        maven("https://maven.aliyun.com/repository/public")
        maven("https://maven.aliyun.com/repository/gradle-plugin")
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven("https://maven.aliyun.com/repository/google")
        maven("https://maven.aliyun.com/repository/public")
        google()
        mavenCentral()
        // Canonical Xposed API home; unreachable on some networks, so it stays last.
        maven("https://api.xposed.info/")
    }
}

rootProject.name = "CikoRear"
include(":app")
