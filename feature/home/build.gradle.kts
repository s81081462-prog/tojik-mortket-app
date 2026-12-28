plugins {
    alias(libs.plugins.tojik.android.feature)
}

android {
    namespace = "com.tajikmarket.tojikmorket.feature.home"
}

dependencies {
    implementation(projects.core.data)
}
