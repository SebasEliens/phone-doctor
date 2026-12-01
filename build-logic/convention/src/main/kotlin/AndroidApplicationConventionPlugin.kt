import com.android.build.api.dsl.ApplicationExtension
import io.github.sebaseliens.phonedoctor.buildlogic.configureAndroidUnitTests
import io.github.sebaseliens.phonedoctor.buildlogic.configureCompose
import io.github.sebaseliens.phonedoctor.buildlogic.configureKotlinAndroid
import io.github.sebaseliens.phonedoctor.buildlogic.configureStaticAnalysis
import io.github.sebaseliens.phonedoctor.buildlogic.libs
import io.github.sebaseliens.phonedoctor.buildlogic.pluginId
import io.github.sebaseliens.phonedoctor.buildlogic.version
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) =
        with(target) {
            pluginManager.apply(libs.pluginId("android-application"))
            extensions.configure<ApplicationExtension> {
                configureKotlinAndroid(this)
                configureCompose(this)
                defaultConfig.targetSdk = libs.version("targetSdk").toInt()
            }
            configureAndroidUnitTests()
            configureStaticAnalysis()
        }
}
