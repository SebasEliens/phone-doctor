import com.android.build.api.dsl.LibraryExtension
import io.github.sebaseliens.phonedoctor.buildlogic.configureCompose
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/** An Android library with Compose UI, used by core/ui and every feature/ module. */
class AndroidComposeLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) =
        with(target) {
            pluginManager.apply("phonedoctor.android.library")
            extensions.configure<LibraryExtension> { configureCompose(this) }
        }
}
