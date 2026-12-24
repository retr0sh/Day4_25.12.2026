package com.finpulse.buildlogic

import org.gradle.api.Project
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType

internal val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

internal fun VersionCatalog.library(alias: String): MinimalExternalModuleDependency =
    findLibrary(alias).get().get()

private val nonSourceDirNames = setOf("build", "res", "test", "src", "kotlin", "assets")

internal fun Project.roleSourceDirs(): List<String> =
    projectDir.listFiles { file ->
        file.isDirectory && !file.name.startsWith(".") && file.name !in nonSourceDirNames
    }?.map { it.name }?.sorted().orEmpty()
