import io.github.sebaseliens.phonedoctor.buildlogic.lib
import io.github.sebaseliens.phonedoctor.buildlogic.libs
import io.github.sebaseliens.phonedoctor.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.project

/** A feature/ module: Compose UI + Hilt ViewModels + a Navigation 3 key. */
class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) =
        with(target) {
            pluginManager.apply("phonedoctor.android.compose.library")
            pluginManager.apply("phonedoctor.android.hilt")
            pluginManager.apply(libs.pluginId("kotlin-serialization"))
            dependencies {
                add("implementation", project(":core:model"))
                add("implementation", project(":core:data"))
                add("implementation", project(":core:ui"))
                add("implementation", libs.lib("androidx-navigation3-runtime"))
                add("implementation", libs.lib("kotlinx-serialization-core"))
                add("implementation", libs.lib("androidx-lifecycle-runtime-compose"))
                add("implementation", libs.lib("androidx-lifecycle-viewmodel-compose"))
                add("implementation", libs.lib("androidx-hilt-lifecycle-viewmodel-compose"))
            }
        }
}
