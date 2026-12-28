import com.android.build.api.dsl.LibraryExtension
import com.tajikmarket.tojikmorket.TARGET_SDK
import com.tajikmarket.tojikmorket.configureKotlinAndroid
import com.tajikmarket.tojikmorket.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            apply(plugin = "com.android.library")
            apply(plugin = "tojik.quality")

            extensions.configure<LibraryExtension> {
                configureKotlinAndroid(this)
                defaultConfig.testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                testOptions.targetSdk = TARGET_SDK
                lint.targetSdk = TARGET_SDK
                testOptions.animationsDisabled = true
            }

            dependencies {
                "testImplementation"(libs.findLibrary("junit").get())
            }
        }
    }
}
