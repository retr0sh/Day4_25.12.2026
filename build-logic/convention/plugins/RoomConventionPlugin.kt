package com.finpulse.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class RoomConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.google.devtools.ksp")

            dependencies {

                add("api", libs.library("androidx-room-runtime"))
                add("api", libs.library("androidx-room-ktx"))
                add("api", libs.library("androidx-room-paging"))
                add("ksp", libs.library("androidx-room-compiler"))
            }
        }
    }
}
