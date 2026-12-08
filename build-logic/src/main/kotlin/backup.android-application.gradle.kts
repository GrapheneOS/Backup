// The Android app module: the application plugin, the SDK levels of the version catalog, the lint
// policy and the shared quality gates.

import app.grapheneos.backup.buildlogic.applyLintPolicy
import app.grapheneos.backup.buildlogic.versionNumber

plugins {
    id("com.android.application")
    id("backup.quality")
}

android {
    compileSdk {
        version = release(versionNumber("android-compile-sdk")) {
            minorApiLevel = versionNumber("android-compile-sdk-minor")
        }
    }

    defaultConfig {
        minSdk = versionNumber("android-min-sdk")
        targetSdk = versionNumber("android-target-sdk")
    }

    lint {
        applyLintPolicy()
    }
}
