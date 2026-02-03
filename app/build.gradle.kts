plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.arosiclair.tvlimiter"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.arosiclair.tvlimiter"
        minSdk = 21
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.leanback)
    implementation(libs.glide)
    // Force newer vectordrawable versions for AGP 9.0 compatibility
    implementation(libs.androidx.vectordrawable)
    implementation(libs.androidx.vectordrawable.animated)
}