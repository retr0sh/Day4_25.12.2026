plugins {
    id("finpulse.android.library")
    id("finpulse.room")
}

android {
    namespace = "com.finpulse.core.database"
}

dependencies {
    implementation(project(":core:model"))
    implementation(libs.kotlinx.coroutines.android)
}
