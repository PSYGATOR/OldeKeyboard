plugins {
    id("com.android.application")
}

android {
    namespace = "com.oldespeak.keyboard"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.oldespeak.keyboard"
        minSdk = 28
        targetSdk = 34
        versionCode = 3
        versionName = "1.2"
    }

    // Fixed signing key so updates install over the previous version.
    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
