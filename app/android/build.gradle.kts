plugins {
    id("backup.android-application")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "app.grapheneos.backup"

    defaultConfig {
        applicationId = "app.grapheneos.backup"
        versionCode = 1
        versionName = versionCode.toString()
    }

    buildTypes {
        debug {
            // A debug build installs beside the system app instead of replacing it.
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }

        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(project(":ui"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.koin.android)
    implementation(libs.kotlinx.coroutines.core)
}
