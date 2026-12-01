plugins {
    alias(libs.plugins.phonedoctor.android.library)
    alias(libs.plugins.phonedoctor.android.hilt)
    alias(libs.plugins.phonedoctor.android.room)
}

android {
    namespace = "io.github.sebaseliens.phonedoctor.core.data"
}

dependencies {
    api(projects.core.model)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.coroutines.android)
}
