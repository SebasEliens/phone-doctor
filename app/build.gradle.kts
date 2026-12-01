plugins {
    alias(libs.plugins.phonedoctor.android.application)
    alias(libs.plugins.phonedoctor.android.hilt)
}

android {
    namespace = "io.github.sebaseliens.phonedoctor"

    defaultConfig {
        applicationId = "io.github.sebaseliens.phonedoctor"
        versionCode = 1
        versionName = "0.0.1"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}

dependencies {
    implementation(projects.core.model)
    implementation(projects.core.data)
    implementation(projects.core.sensing)
    implementation(projects.feature.dashboard)
    implementation(projects.feature.battery)
    implementation(projects.feature.probes)
    implementation(projects.feature.report)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.kotlinx.serialization.core)
}
