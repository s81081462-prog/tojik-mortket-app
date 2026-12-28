plugins {
    alias(libs.plugins.tojik.android.library)
    alias(libs.plugins.tojik.android.compose)
}

android {
    namespace = "com.tajikmarket.tojikmorket.core.ui"
}

dependencies {
    api(projects.core.designsystem)
    implementation(projects.core.model)
    implementation(projects.core.common)
    implementation(libs.coil.kt.compose)
    implementation(libs.coil.kt.network.okhttp)
}
