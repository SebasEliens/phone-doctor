package io.github.sebaseliens.phonedoctor.buildlogic

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinJvmCompile

/**
 * Shared Android + Kotlin settings for every Android module (app and libraries).
 * AGP 9 compiles Kotlin itself ("built-in Kotlin"), so no kotlin-android plugin is applied.
 */
internal fun Project.configureKotlinAndroid(android: CommonExtension) {
    val javaTarget = libs.version("javaTarget")
    android.apply {
        compileSdk {
            version =
                release(libs.version("compileSdk").toInt()) {
                    minorApiLevel = libs.version("compileSdkMinor").toInt()
                }
        }
        defaultConfig.minSdk = libs.version("minSdk").toInt()
        compileOptions.sourceCompatibility = JavaVersion.toVersion(javaTarget)
        compileOptions.targetCompatibility = JavaVersion.toVersion(javaTarget)
        lint.apply {
            abortOnError = true
            warningsAsErrors = false
            checkDependencies = false
            xmlReport = true
            sarifReport = true
        }
        testOptions.unitTests.isIncludeAndroidResources = true
        testOptions.unitTests.isReturnDefaultValues = true
    }
    configureKotlinCompile()
}

internal fun Project.configureKotlinCompile() {
    val target = JvmTarget.fromTarget(libs.version("javaTarget"))
    tasks.withType<KotlinJvmCompile>().configureEach {
        compilerOptions {
            jvmTarget.set(target)
            allWarningsAsErrors.set(providers.gradleProperty("warningsAsErrors").map(String::toBoolean).orElse(false))
            freeCompilerArgs.add("-Xjsr305=strict")
        }
    }
}
