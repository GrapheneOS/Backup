package app.grapheneos.backup.buildlogic

import org.gradle.api.Project

/**
 * The root package of a module's code, derived from its path: `:ui` has
 * `app.grapheneos.backup.ui`.
 */
internal val Project.modulePackage: String
    get() {
        return "app.grapheneos.backup${path.replace(oldChar = ':', newChar = '.')}"
    }
