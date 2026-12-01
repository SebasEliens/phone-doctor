package io.github.sebaseliens.phonedoctor.buildlogic

import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.jlleitschuh.gradle.ktlint.KtlintExtension

/** ktlint (formatting) and detekt (code smells), applied to every Kotlin module. */
internal fun Project.configureStaticAnalysis() {
    pluginManager.apply(libs.pluginId("ktlint"))
    extensions.configure<KtlintExtension> {
        version.set(libs.version("ktlint"))
        android.set(false)
        filter { exclude { it.file.path.contains("/build/") } }
    }

    pluginManager.apply(libs.pluginId("detekt"))
    extensions.configure<DetektExtension> {
        buildUponDefaultConfig = true
        parallel = true
        config.setFrom(rootProject.file("config/detekt/detekt.yml"))
        source.setFrom("src/main/kotlin", "src/test/kotlin", "src/androidTest/kotlin")
    }
    // detekt 1.23.x embeds the Kotlin 2.0 compiler; keep the project's newer Kotlin off its classpath.
    configurations.matching { it.name == "detekt" }.configureEach {
        resolutionStrategy.eachDependency {
            if (requested.group == "org.jetbrains.kotlin") useVersion(DETEKT_KOTLIN_VERSION)
        }
    }
}

private const val DETEKT_KOTLIN_VERSION = "2.0.21"
