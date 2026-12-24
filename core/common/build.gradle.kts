plugins {
    id("finpulse.android.library")
    id("finpulse.hilt")
}

android {
    namespace = "com.finpulse.core.common"
}

dependencies {
    api(project(":core:model"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.kotlinx.coroutines.android)
}
