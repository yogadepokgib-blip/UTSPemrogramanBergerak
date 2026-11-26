// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    // Plugin KSP untuk Room (versi harus cocok dengan Kotlin di template)
    id("com.google.devtools.ksp") version "2.2.10-2.0.2" apply false
    // Plugin Room 2.7+ (diperlukan untuk konfigurasi schema export)
    alias(libs.plugins.androidx.room) apply false
}
