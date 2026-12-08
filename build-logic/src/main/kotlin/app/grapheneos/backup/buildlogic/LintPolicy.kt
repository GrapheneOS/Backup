package app.grapheneos.backup.buildlogic

import com.android.build.api.dsl.Lint

/**
 * The checks that say nothing about the code: they report that a newer version of a dependency,
 * of the Android Gradle plugin or of Gradle exists. With them a build would start to fail on the
 * day somebody else makes a release. `GradleDependency` also depends on what the local Gradle
 * cache holds, and `NewerVersionAvailable`, by its own description, connects to Maven Central on
 * every run. Updates are made by hand, each with its regenerated dependency verification metadata;
 * Dependabot opens only security updates.
 */
private val UPDATE_NOTICE_CHECKS: Set<String> = setOf(
    "AndroidGradlePluginVersion",
    "GradleDependency",
    "NewerVersionAvailable",
)

/**
 * The Android lint policy of every module: a warning fails the build, as it does in detekt.
 *
 * A module has one [Lint] object for each lint that runs in it, and each of them gets the
 * policy: the Android one of an app or of a library, and the JVM one of a library.
 */
internal fun Lint.applyLintPolicy() {
    abortOnError = true
    warningsAsErrors = true
    disable += UPDATE_NOTICE_CHECKS
}
