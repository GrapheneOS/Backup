plugins {
    id("backup.multiplatform-library")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(libs.kotlinx.coroutines.core)
        }

        getByName("androidHostTest") {
            languageSettings.optIn("kotlinx.coroutines.ExperimentalCoroutinesApi")

            dependencies {
                implementation(libs.mockk)
                implementation(libs.robolectric)
                implementation(libs.turbine)
            }
        }

        commonTest.dependencies {
            implementation(libs.kotlinx.coroutines.test)
        }
    }
}
