plugins {
    alias(libs.plugins.tojik.android.library)
    alias(libs.plugins.tojik.android.hilt)
    alias(libs.plugins.tojik.android.flavors)
}

android {
    namespace = "com.tajikmarket.tojikmorket.core.testing"
}

dependencies {
    api(libs.junit)
    api(libs.kotlinx.coroutines.test)
    api(libs.turbine)
    api(libs.hilt.android.testing)

    implementation(projects.core.common)
    implementation(projects.core.data)
    implementation(projects.core.model)
    implementation(projects.core.network)
    implementation(projects.core.media)
}
