plugins {
    id("finpulse.android.library")
    id("finpulse.hilt")
}

android {
    namespace = "com.finpulse.core.data"
}

dependencies {
    api(project(":core:model"))
    api(project(":core:datastore"))
    implementation(project(":core:common"))
    implementation(project(":core:database"))
    implementation(project(":core:network"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.hilt.work)
    implementation(libs.androidx.paging.runtime)
    implementation(libs.retrofit)
}
