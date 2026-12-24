plugins {
    id("finpulse.android.library")
    id("finpulse.compose")
}

android {
    namespace = "com.finpulse.core.ui"
}

dependencies {
    implementation(project(":core:model"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.kotlinx.coroutines.android)
}
