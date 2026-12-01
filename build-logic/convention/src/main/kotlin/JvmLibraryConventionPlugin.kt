import io.github.sebaseliens.phonedoctor.buildlogic.configureJupiter
import io.github.sebaseliens.phonedoctor.buildlogic.configureKotlinCompile
import io.github.sebaseliens.phonedoctor.buildlogic.configureStaticAnalysis
import io.github.sebaseliens.phonedoctor.buildlogic.libs
import io.github.sebaseliens.phonedoctor.buildlogic.pluginId
import io.github.sebaseliens.phonedoctor.buildlogic.version
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.kotlin.dsl.configure

/** Pure Kotlin/JVM module: no Android dependencies, fast unit tests. */
class JvmLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) =
        with(target) {
            pluginManager.apply(libs.pluginId("kotlin-jvm"))
            extensions.configure<JavaPluginExtension> {
                sourceCompatibility = JavaVersion.toVersion(libs.version("javaTarget"))
                targetCompatibility = JavaVersion.toVersion(libs.version("javaTarget"))
            }
            configureKotlinCompile()
            configureJupiter()
            configureStaticAnalysis()
        }
}
