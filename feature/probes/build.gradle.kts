plugins {
    alias(libs.plugins.phonedoctor.android.feature)
}

android {
    namespace = "io.github.sebaseliens.phonedoctor.feature.probes"
}

dependencies {
    // BackHandler, so a running check-up asks before it is abandoned. Already used by :app.
    implementation(libs.androidx.activity.compose)
}
