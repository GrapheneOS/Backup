// The Android app module: the application plugin, the lint policy and the shared quality gates.

import org.grapheneos.backup.buildlogic.applyLintPolicy

plugins {
    id("com.android.application")
    id("backup.quality")
}

android {
    lint {
        applyLintPolicy()
    }
}
