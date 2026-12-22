plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// Optional build lock: ./gradlew assembleDebug -PallowedSource=tjbiegner.com
// When set, the app only uses that source and the Source selector is hidden.
// Valid values: tjbiegner.com, local. Leave unset to allow switching.
val allowedSource: String = (project.findProperty("allowedSource") as String?)?.trim().orEmpty()
require(allowedSource in listOf("", "tjbiegner.com", "local")) {
    "allowedSource must be 'tjbiegner.com', 'local', or unset (was '$allowedSource')"
}

android {
    namespace = "com.tj.kareoke"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.tj.kareoke"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        buildConfigField("String", "ALLOWED_SOURCE", "\"$allowedSource\"")

    }

    buildTypes {
        release {
            // Sideloaded onto our own TVs, so the debug key is used. It lets a release
            // build update an installed debug build in place. Use a real keystore
            // before publishing anywhere (e.g. Play Store).
            signingConfig = signingConfigs.getByName("debug")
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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        buildConfig = true
        compose = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.tv.foundation)
    implementation(libs.androidx.tv.material)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.material3.android)
    implementation("androidx.media3:media3-exoplayer:1.3.1")
    implementation("androidx.media3:media3-ui:1.3.1")
    implementation("androidx.media3:media3-exoplayer-rtsp:1.3.1")
    implementation("org.videolan.android:libvlc-all:3.5.1")
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    // ExoPlayer (legacy, can be removed if migration to media3 is complete)
    // implementation("com.google.android.exoplayer:exoplayer:2.19.1")
    // implementation("com.google.android.exoplayer:exoplayer-ui:2.19.1")
    // implementation("com.google.android.exoplayer:extension-rtsp:2.19.1")
    implementation("com.github.alexeyvasilyev:rtsp-client-android:5.3.5")
    implementation("io.socket:socket.io-client:2.1.1")
    implementation("com.google.zxing:core:3.5.3")
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
