// File build cấp project. Cấu hình riêng của app nằm trong app/build.gradle.kts
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.google.services) apply false
}
