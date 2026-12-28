plugins {
    alias(libs.plugins.tojik.android.feature)
}

android {
    namespace = "com.tajikmarket.tojikmorket.feature.additem"
}

dependencies {
    implementation(projects.core.data)
    implementation(projects.core.media)
    implementation(libs.coil.kt.compose)
}
