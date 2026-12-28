import com.diffplug.gradle.spotless.SpotlessExtension
import com.tajikmarket.tojikmorket.libs
import dev.detekt.gradle.extensions.DetektExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure

class QualityConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            apply(plugin = "com.diffplug.spotless")
            apply(plugin = "dev.detekt")

            val ktlintVersion = libs.findVersion("ktlint").get().requiredVersion
            val editorConfigFile = rootProject.file(".editorconfig")

            extensions.configure<SpotlessExtension> {
                kotlin {
                    target("src/**/*.kt")
                    targetExclude("**/build/**/*.kt")
                    ktlint(ktlintVersion).setEditorConfigPath(editorConfigFile)
                }
                kotlinGradle {
                    target("*.gradle.kts")
                    targetExclude("**/build/**/*.kts")
                    ktlint(ktlintVersion).setEditorConfigPath(editorConfigFile)
                }
                format("xml") {
                    target("src/**/*.xml")
                    targetExclude("**/build/**/*.xml")
                    trimTrailingWhitespace()
                    endWithNewline()
                }
            }

            extensions.configure<DetektExtension> {
                buildUponDefaultConfig.set(true)
                allRules.set(false)
                parallel.set(true)
                config.setFrom(rootProject.files("config/detekt/detekt.yml"))
            }
        }
    }
}
