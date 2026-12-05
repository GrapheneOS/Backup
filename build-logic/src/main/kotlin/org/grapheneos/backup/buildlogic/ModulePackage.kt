package org.grapheneos.backup.buildlogic

import org.gradle.api.Project

/**
 * The root package of a module's code, derived from its path: `:app:android` has
 * `org.grapheneos.backup.app.android`.
 */
internal val Project.modulePackage: String
    get() {
        return "org.grapheneos.backup${path.replace(oldChar = ':', newChar = '.')}"
    }
