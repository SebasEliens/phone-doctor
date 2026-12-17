plugins {
    alias(libs.plugins.phonedoctor.android.compose.library)
}

android {
    namespace = "io.github.sebaseliens.phonedoctor.core.ui"
}

dependencies {
    implementation(projects.core.model)
}
