package com.finpulse.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class FeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("finpulse.android.library")
                apply("finpulse.compose")
                apply("finpulse.hilt")
                apply("org.jetbrains.kotlin.plugin.serialization")
            }

            dependencies {
                add("implementation", project(":core:model"))
                add("implementation", project(":core:common"))
                add("implementation", project(":core:ui"))
                add("implementation", project(":core:data"))

                add("implementation", libs.library("androidx-core-ktx"))
                add("implementation", libs.library("androidx-activity-compose"))
                add("implementation", libs.library("androidx-lifecycle-runtime-compose"))
                add("implementation", libs.library("androidx-lifecycle-viewmodel-compose"))
                add("implementation", libs.library("androidx-hilt-navigation-compose"))
                add("implementation", libs.library("androidx-navigation-compose"))
                add("implementation", libs.library("androidx-paging-runtime"))
                add("implementation", libs.library("androidx-paging-compose"))
                add("implementation", libs.library("kotlinx-coroutines-android"))
                add("implementation", libs.library("kotlinx-serialization-json"))

                add("testImplementation", libs.library("junit"))
            }
        }
    }
}
