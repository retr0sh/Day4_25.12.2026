plugins {
    id("finpulse.android.library")
    id("finpulse.hilt")
}

android {
    namespace = "com.finpulse.core.datastore"
}

dependencies {
    api(project(":core:model"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.coroutines.android)
}
