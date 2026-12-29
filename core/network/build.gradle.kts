import com.android.build.api.variant.BuildConfigField

plugins {
    alias(libs.plugins.tojik.android.library)
    alias(libs.plugins.tojik.android.hilt)
    alias(libs.plugins.tojik.android.flavors)
    alias(libs.plugins.kotlin.serialization)
}

val prodDebugApiBaseUrl =
    providers
        .gradleProperty("TOJIK_DEBUG_API_BASE_URL")
        .orElse("http://10.0.2.2:8080/")
        .get()
        .let { if (it.endsWith("/")) it else "$it/" }

val prodApiBaseUrl =
    providers
        .gradleProperty("TOJIK_PROD_API_BASE_URL")
        .orElse("https://api.tojikmorket.tj/")
        .get()
        .let { if (it.endsWith("/")) it else "$it/" }

android {
    namespace = "com.tajikmarket.tojikmorket.core.network"

    defaultConfig {
        consumerProguardFiles("consumer-rules.pro")
    }

    buildFeatures {
        buildConfig = true
    }
}

androidComponents {
    onVariants { variant ->
        val flavor = variant.flavorName
        val buildType = variant.buildType
        val isProdDebug = flavor == "prod" && buildType == "debug"
        val isProdRelease = flavor == "prod" && buildType == "release"

        val baseUrl =
            when {
                isProdDebug -> prodDebugApiBaseUrl
                isProdRelease -> prodApiBaseUrl
                else -> "https://demo.local/"
            }
        val rewriteLocalhost = isProdDebug

        variant.buildConfigFields?.put(
            "API_BASE_URL",
            BuildConfigField("String", "\"$baseUrl\"", "Backend API base URL"),
        )
        variant.buildConfigFields?.put(
            "REWRITE_LOCALHOST_IMAGES",
            BuildConfigField(
                "Boolean",
                rewriteLocalhost.toString(),
                "Rewrite localhost image URLs to configured debug API host",
            ),
        )
    }
}

dependencies {
    implementation(projects.core.common)
    implementation(projects.core.model)
    implementation(projects.core.datastore)

    implementation(platform(libs.okhttp.bom))
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.retrofit.core)
    implementation(libs.retrofit.kotlin.serialization)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.datetime)

    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
}
