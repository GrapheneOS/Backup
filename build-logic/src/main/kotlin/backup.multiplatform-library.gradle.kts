// Shared libraries target Android and web (Wasm) with explicit API mode and the project
// quality checks. Document any single-target library in README.md.

import app.grapheneos.backup.buildlogic.applyLintPolicy
import app.grapheneos.backup.buildlogic.modulePackage
import app.grapheneos.backup.buildlogic.versionCatalog
import app.grapheneos.backup.buildlogic.versionNumber
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.kotlin.multiplatform.library")
    // Without this plugin the Android library plugin has lint tasks for the host tests only, and
    // `check` lints none of the module's main code. With it `check` runs `lint`, which covers
    // the Android and the JVM compilation. Each of the two has its own settings: see the two
    // `lint` blocks below.
    id("com.android.lint")
    id("backup.coverage")
    id("backup.quality")
}

kotlin {
    explicitApi()

    wasmJs {
        browser()
    }

    android {
        namespace = modulePackage
        compileSdk {
            version = release(versionNumber("android-compile-sdk")) {
                minorApiLevel = versionNumber("android-compile-sdk-minor")
            }
        }
        minSdk = versionNumber("android-min-sdk")

        compilerOptions {
            jvmTarget = JvmTarget.JVM_11
        }

        withHostTest {
            // Robolectric reads the SDK version to emulate from the merged manifest.
            isIncludeAndroidResources = true
        }

        // Android lint: the Android compilation and its host tests.
        lint {
            applyLintPolicy()
        }
    }

    sourceSets {
        commonTest.dependencies {
            implementation(versionCatalog.findLibrary("kotlin-test").get())
        }
    }
}

// JVM lint, which `com.android.lint` adds: the JVM compilation and its tests.
lint {
    applyLintPolicy()
}
