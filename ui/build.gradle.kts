import com.android.build.api.dsl.KotlinMultiplatformAndroidHostTestCompilation

plugins {
    id("backup.multiplatform-library")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
    // Mocks for commonTest, which also runs on Wasm, where MockK can't go.
    id("dev.mokkery")
}

kotlin {
    compilerOptions {
        // subclassesOfSealed registers the back stack keys.
        optIn.add("kotlinx.serialization.ExperimentalSerializationApi")
    }

    android {
        androidResources {
            enable = true
        }
        compilations.withType<KotlinMultiplatformAndroidHostTestCompilation>().configureEach {
            isIncludeAndroidResources = true
        }
    }

    wasmJs {
        // A library has nothing to execute, but the Compose plugin fails the build without it:
        // webpack bundles the Skiko runtime into the browser tests only for an executable
        // (CMP-4906).
        binaries.executable()
    }

    sourceSets {
        // Only commonTest uses these APIs, but its code compiles inside the platform test
        // compilations, which read the settings of their own source sets.
        matching { sourceSet -> sourceSet.name in setOf("androidHostTest", "wasmJsTest") }
            .configureEach {
                languageSettings.optIn("kotlinx.coroutines.ExperimentalCoroutinesApi")
            }

        getByName("androidHostTest") {
            languageSettings.optIn("androidx.compose.ui.test.ExperimentalTestApi")
        }

        androidMain.dependencies {
            implementation(libs.androidx.adaptive)
            implementation(libs.koin.compose.viewmodel)
        }

        commonMain.dependencies {
            api(libs.compose.runtime)
            api(libs.compose.ui)
            api(libs.koin.core)

            implementation(project(":source:d2d"))
            implementation(libs.androidx.lifecycle.viewmodel.navigation3)
            implementation(libs.androidx.navigation3.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui.tooling.preview)
            implementation(libs.koin.core.viewmodel)
            implementation(libs.kotlinx.collections.immutable)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.core)
        }

        getByName("androidHostTest").dependencies {
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.compose.ui.test)
            implementation(libs.androidx.compose.ui.test.manifest)
            implementation(libs.mockk)
            implementation(libs.robolectric)
        }

        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.turbine)
        }

        wasmJsTest.dependencies {
            implementation(libs.compose.ui.test)
        }
    }
}

composeCompiler {
    stabilityConfigurationFiles.add(layout.projectDirectory.file("compose-stability.conf"))
}

compose.resources {
    packageOfResClass = "app.grapheneos.backup.ui.resources"
}

dependencies {
    // Renders previews of common composables in the IDE without shipping the tooling.
    androidRuntimeClasspath(libs.compose.ui.tooling)
}
