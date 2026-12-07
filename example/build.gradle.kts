plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

// Push alerts: put your Firebase project's google-services.json (for
// com.useletterbox.demo) in this folder. Without it the app works, alerts off.
if (file("google-services.json").exists()) apply(plugin = "com.google.gms.google-services")

android {
    namespace = "com.useletterbox.demo"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.useletterbox.demo"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        // Set with -PletterboxAppKey=... and -PletterboxBaseUrl=... (for a
        // local server: `adb reverse tcp:3001 tcp:3001`, then http://localhost:3001).
        buildConfigField("String", "LETTERBOX_APP_KEY", "\"${project.findProperty("letterboxAppKey") ?: ""}\"")
        buildConfigField("String", "LETTERBOX_BASE_URL", "\"${project.findProperty("letterboxBaseUrl") ?: "https://www.useletterbox.com"}\"")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(project(":letterbox"))
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.material3)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)
}
