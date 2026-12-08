// ktlint and detekt, configured the same way in every module.

import app.grapheneos.backup.buildlogic.versionCatalog
import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektExtension
import org.jlleitschuh.gradle.ktlint.KtlintExtension

plugins {
    base
    id("dev.detekt")
    id("org.jlleitschuh.gradle.ktlint")
}

/**
 * The detekt tasks of an Android app that repeat another one: the tasks of its source sets, which
 * the tasks of its variants read with type resolution, and the tasks of the release build, which
 * has the same sources as the debug build.
 */
private val androidAppRepeatedDetektTask: Regex =
    Regex(pattern = "detekt(Release\\w*|\\w+SourceSet)")

/**
 * The detekt tasks of a multiplatform module that repeat the tasks of its Android target, which
 * read the common and Android source sets with type resolution.
 */
private val androidTargetRepeatedDetektTask: Regex =
    Regex(pattern = "detekt(Common|Android)\\w+SourceSet")

configure<KtlintExtension> {
    version.set(versionCatalog.findVersion("ktlint").get().requiredVersion)

    filter {
        exclude { element -> element.file.invariantSeparatorsPath.contains("/build/") }
    }
}

dependencies {
    // Compose rules for detekt: modifier parameters, stable parameter types, state hoisting.
    add("detektPlugins", versionCatalog.findLibrary("compose-rules-detekt").get())
}

configure<DetektExtension> {
    basePath.set(rootDir)
    buildUponDefaultConfig.set(true)
    config.setFrom(rootProject.file("config/detekt/detekt.yml"))
    parallel.set(true)
    // `detektMain` and `detektTest` skip the release build, which has the same sources as the
    // debug build. `check` leaves out the release tasks by name, below.
    ignoredBuildTypes.set(listOf("release"))
    // The plain `detekt` task, which the plugin adds to `check`, would read `src/main` and
    // `src/test` once more without type resolution.
    source.setFrom()
}

// `check` runs every detekt task that doesn't repeat another, so the source sets of a new target
// are read without a change here.
tasks.named("check") {
    dependsOn(tasks.withType<Detekt>().named { name -> !isRepeatedDetektTask(name = name) })
}

// Generated code is not ours to restyle. A task with type resolution still sees it, as compiled
// classes on its classpath.
tasks.withType<Detekt>().configureEach {
    exclude { element -> element.file.invariantSeparatorsPath.contains("/build/") }
}

private fun isRepeatedDetektTask(name: String): Boolean {
    return when {
        pluginManager.hasPlugin("com.android.application") -> {
            androidAppRepeatedDetektTask.matches(name)
        }

        pluginManager.hasPlugin("com.android.kotlin.multiplatform.library") -> {
            androidTargetRepeatedDetektTask.matches(name)
        }

        else -> false
    }
}
