plugins {
    alias(libs.plugins.phonedoctor.android.feature)
}

android {
    namespace = "io.github.sebaseliens.phonedoctor.feature.battery"
}

dependencies {
    implementation(libs.vico.compose.m3)
}
