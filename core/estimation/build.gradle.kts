plugins {
    alias(libs.plugins.phonedoctor.jvm.library)
}

// Pure Kotlin/JVM on purpose: no Android dependencies may be added here (see AGENTS.md).
dependencies {
    implementation(projects.core.model)
}
