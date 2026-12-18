plugins {
    alias(libs.plugins.android.application)
}

// Plugin google-services chỉ bật khi đã có file app/google-services.json
// (tải từ Firebase Console). Nhờ vậy project vẫn build được trước khi cấu hình Firebase.
if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
}

android {
    namespace = "com.nhom7.library"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.nhom7.library"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.material)

    // Firebase: đăng nhập + cơ sở dữ liệu Firestore
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.firebase.firestore)

    // Tải ảnh bìa sách từ link
    implementation(libs.glide)

    testImplementation(libs.junit)
}
