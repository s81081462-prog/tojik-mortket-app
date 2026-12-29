import com.tajikmarket.tojikmorket.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.dependencies

class AndroidFeatureConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            apply(plugin = "tojik.android.library")
            apply(plugin = "tojik.android.compose")
            apply(plugin = "tojik.android.hilt")
            apply(plugin = "tojik.android.flavors")
            apply(plugin = "org.jetbrains.kotlin.plugin.serialization")

            dependencies {
                "implementation"(project(":core:ui"))
                "implementation"(project(":core:designsystem"))
                "implementation"(project(":core:model"))
                "implementation"(project(":core:common"))

                "implementation"(libs.findLibrary("androidx-hilt-navigation-compose").get())
                "implementation"(libs.findLibrary("androidx-lifecycle-runtime-compose").get())
                "implementation"(libs.findLibrary("androidx-lifecycle-viewmodel-compose").get())
                "implementation"(libs.findLibrary("androidx-navigation-compose").get())
                "implementation"(libs.findLibrary("androidx-navigationevent").get())
                "implementation"(libs.findLibrary("androidx-navigationevent-compose").get())
                "implementation"(libs.findLibrary("kotlinx-serialization-json").get())

                "testImplementation"(project(":core:testing"))
            }
        }
    }
}
