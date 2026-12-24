plugins {
    `kotlin-dsl`
}

group = "com.finpulse.buildlogic"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
    sourceSets.getByName("main").kotlin.setSrcDirs(listOf("plugins"))
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.ksp.gradlePlugin)
    compileOnly(libs.hilt.gradlePlugin)
    compileOnly(libs.compose.compiler.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "finpulse.android.application"
            implementationClass = "com.finpulse.buildlogic.AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = "finpulse.android.library"
            implementationClass = "com.finpulse.buildlogic.AndroidLibraryConventionPlugin"
        }
        register("jvmLibrary") {
            id = "finpulse.jvm.library"
            implementationClass = "com.finpulse.buildlogic.JvmLibraryConventionPlugin"
        }
        register("compose") {
            id = "finpulse.compose"
            implementationClass = "com.finpulse.buildlogic.ComposeConventionPlugin"
        }
        register("hilt") {
            id = "finpulse.hilt"
            implementationClass = "com.finpulse.buildlogic.HiltConventionPlugin"
        }
        register("room") {
            id = "finpulse.room"
            implementationClass = "com.finpulse.buildlogic.RoomConventionPlugin"
        }
        register("feature") {
            id = "finpulse.feature"
            implementationClass = "com.finpulse.buildlogic.FeatureConventionPlugin"
        }
    }
}
