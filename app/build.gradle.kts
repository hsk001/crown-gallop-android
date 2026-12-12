plugins {
    id("com.android.application")
}

android {
    namespace = "com.crowngallop.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.crowngallop.app"
        minSdk = 24
        targetSdk = 35
        versionCode = 3
        versionName = "8.9"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            // Placeholder: replace with your own release keystore before publishing.
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("androidx.webkit:webkit:1.12.1")
}
