package io.github.sebaseliens.phonedoctor.buildlogic

import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType

/** Pure-JVM modules: JUnit Jupiter (parameterized tests on synthetic data). */
internal fun Project.configureJupiter() {
    dependencies {
        add("testImplementation", platform(libs.lib("junit-jupiter-bom")))
        add("testImplementation", libs.lib("junit-jupiter"))
        add("testImplementation", libs.lib("truth"))
        add("testRuntimeOnly", libs.lib("junit-platform-launcher"))
    }
    tasks.withType<Test>().configureEach { useJUnitPlatform() }
    failOnlyWhenOwnTestsAreMissing()
}

/** Android modules: JUnit 4, because Robolectric only runs on the JUnit 4 runner. */
internal fun Project.configureAndroidUnitTests() {
    dependencies {
        add("testImplementation", libs.lib("junit4"))
        add("testImplementation", libs.lib("truth"))
        add("testImplementation", libs.lib("turbine"))
        add("testImplementation", libs.lib("kotlinx-coroutines-test"))
        add("testImplementation", libs.lib("robolectric"))
    }
    failOnlyWhenOwnTestsAreMissing()
}

/**
 * Gradle 9 fails a test task that finds no tests. Keep that guard for modules with hand-written
 * tests, but not for modules whose only "test sources" are generated (e.g. by Hilt) so far.
 */
private fun Project.failOnlyWhenOwnTestsAreMissing() {
    val hasOwnTests = file("src/test").exists()
    tasks.withType<Test>().configureEach { failOnNoDiscoveredTests.set(hasOwnTests) }
}
