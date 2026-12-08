plugins {
    // Applied here so that the root build scripts are linted too, and so that every module
    // gets the Gradle plugins of build-logic from one class loader.
    id("backup.quality")
}

tasks.named("ktlintCheck") {
    dependsOn(gradle.includedBuild("build-logic").task(":ktlintCheck"))
}

// `check` does not run the `ktlintCheck` above, so it needs its own link to build-logic.
tasks.named("check") {
    dependsOn(gradle.includedBuild("build-logic").task(":ktlintCheck"))
}

tasks.named("ktlintFormat") {
    dependsOn(gradle.includedBuild("build-logic").task(":ktlintFormat"))
}
