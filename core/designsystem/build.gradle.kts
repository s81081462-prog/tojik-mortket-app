plugins {
    alias(libs.plugins.tojik.android.library)
    alias(libs.plugins.tojik.android.compose)
}

android {
    namespace = "com.tajikmarket.tojikmorket.core.designsystem"
}

dependencies {
    implementation(projects.core.model)
    api(libs.androidx.compose.material3)
    api(libs.androidx.compose.ui)
    api(libs.androidx.compose.ui.graphics)
    api(libs.androidx.compose.material.icons.extended)
}
