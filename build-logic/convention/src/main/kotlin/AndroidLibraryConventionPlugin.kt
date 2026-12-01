import com.android.build.api.dsl.LibraryExtension
import io.github.sebaseliens.phonedoctor.buildlogic.configureAndroidUnitTests
import io.github.sebaseliens.phonedoctor.buildlogic.configureKotlinAndroid
import io.github.sebaseliens.phonedoctor.buildlogic.configureStaticAnalysis
import io.github.sebaseliens.phonedoctor.buildlogic.libs
import io.github.sebaseliens.phonedoctor.buildlogic.pluginId
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) =
        with(target) {
            pluginManager.apply(libs.pluginId("android-library"))
            extensions.configure<LibraryExtension> {
                configureKotlinAndroid(this)
            }
            configureAndroidUnitTests()
            configureStaticAnalysis()
        }
}
