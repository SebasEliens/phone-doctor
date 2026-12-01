import androidx.room3.gradle.RoomExtension
import io.github.sebaseliens.phonedoctor.buildlogic.lib
import io.github.sebaseliens.phonedoctor.buildlogic.libs
import io.github.sebaseliens.phonedoctor.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

/** Room 3 (androidx.room3) with exported schemas, so migrations can be tested. */
class AndroidRoomConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) =
        with(target) {
            pluginManager.apply(libs.pluginId("ksp"))
            pluginManager.apply(libs.pluginId("room3"))
            extensions.configure<RoomExtension> {
                schemaDirectory("$projectDir/schemas")
            }
            dependencies {
                add("implementation", libs.lib("androidx-room3-runtime"))
                add("implementation", libs.lib("androidx-sqlite-framework"))
                add("ksp", libs.lib("androidx-room3-compiler"))
                add("testImplementation", libs.lib("androidx-room3-testing"))
            }
        }
}
