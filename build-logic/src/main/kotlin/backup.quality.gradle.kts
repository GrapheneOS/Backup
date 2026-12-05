// ktlint and detekt, configured the same way in every module.

import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektExtension
import org.jlleitschuh.gradle.ktlint.KtlintExtension

plugins {
    base
    id("dev.detekt")
    id("org.jlleitschuh.gradle.ktlint")
}

private val versionCatalog: VersionCatalog = the<VersionCatalogsExtension>().named("libs")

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
}

// The plain `detekt` task looks only into `src/main` and `src/test`, so a multiplatform module
// would pass it without being read. The gate is every detekt task instead: one per compilation,
// with type resolution, where detekt supports the target (JVM and Android), and one per source
// set, without it, for the rest (Wasm).
tasks.named("check") {
    dependsOn(tasks.withType<Detekt>())
}

// Generated code is not ours to restyle. A task with type resolution still sees it, as compiled
// classes on its classpath.
tasks.withType<Detekt>().configureEach {
    exclude { element -> element.file.invariantSeparatorsPath.contains("/build/") }
}
