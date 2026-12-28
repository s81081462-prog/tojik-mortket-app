plugins {
    alias(libs.plugins.tojik.android.feature)
}

android {
    namespace = "com.tajikmarket.tojikmorket.feature.auth"
}

dependencies {
    implementation(projects.core.data)
}
