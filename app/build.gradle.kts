plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.yesunggpt.app"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.yesunggpt.app.diagnostic"
        minSdk = 26
        targetSdk = 35
        versionCode = 5
        versionName = "0.3.5-diagnostic"
        ndk {
            abiFilters += "arm64-v8a"
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    packaging {
        jniLibs {
            useLegacyPackaging = true
        }
    }
}
dependencies {
    implementation("com.google.ai.edge.litertlm:litertlm-android:0.21.0")
    // Versioned Qualcomm dispatch ABI matching LiteRT 2.5.0.
    implementation("com.google.ai.edge.litert:litert-npu-runtime-qualcomm:2.5.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
}
