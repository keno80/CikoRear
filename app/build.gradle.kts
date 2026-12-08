plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.ck.cikorear"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.ck.cikorear"
        minSdk = 34
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0-alpha01"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("debug")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions {
        unitTests.isIncludeAndroidResources = false
    }

}

dependencies {
    // Provided by the LSPosed/Xposed runtime at load time, never bundled.
    compileOnly(libs.xposed.api)

    testImplementation("junit:junit:4.13.2")
    // Real org.json on the unit-test classpath; android.jar only ships stubs.
    testImplementation("org.json:json:20231013")
}
