// The coverage gate: Kover measures what the unit tests of a module run on the JVM and on the
// Android host, and `check` fails below the thresholds. A class that no test loads counts as not
// covered. Tests that run in Wasm are not measured.

import kotlinx.kover.gradle.plugin.dsl.CoverageUnit
import org.grapheneos.backup.buildlogic.modulePackage

plugins {
    id("org.jetbrains.kotlinx.kover")
}

kover {
    reports {
        filters {
            excludes {
                // A unit test doesn't run a composable. What it does on screen is for UI tests,
                // and the branches the Compose compiler adds to it can't be reached from a test.
                annotatedBy("androidx.compose.runtime.Composable")

                // Data holders: every `model` package inside the module.
                packages("$modulePackage.model", "$modulePackage.*.model")

                // Generated code: the holders of composable lambdas, the serializers of
                // kotlinx.serialization and the accessors of Compose resources.
                classes("*ComposableSingletons*", "*\$\$serializer")
                packages("$modulePackage.resources")
            }
        }

        total {
            verify {
                rule {
                    minBound(minValue = 80, coverageUnits = CoverageUnit.INSTRUCTION)
                    minBound(minValue = 60, coverageUnits = CoverageUnit.BRANCH)
                }
            }
        }
    }
}
