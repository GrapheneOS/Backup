package app.grapheneos.backup.buildlogic

import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType

/** The version catalog, `gradle/libs.versions.toml`, as the plugins of build-logic read it. */
internal val Project.versionCatalog: VersionCatalog
    get() {
        return extensions.getByType<VersionCatalogsExtension>().named("libs")
    }

/** A version of the catalog that is a whole number, such as an Android API level. */
internal fun Project.versionNumber(alias: String): Int {
    return versionCatalog.findVersion(alias).get().requiredVersion.toInt()
}
