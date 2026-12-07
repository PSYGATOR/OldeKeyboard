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
        versionCode = 2
        versionName = "1.1"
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
