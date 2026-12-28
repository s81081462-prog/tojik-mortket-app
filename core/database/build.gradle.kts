plugins {
    alias(libs.plugins.tojik.android.library)
    alias(libs.plugins.tojik.android.hilt)
    alias(libs.plugins.tojik.android.room)
}

android {
    namespace = "com.tajikmarket.tojikmorket.core.database"
}

dependencies {
    implementation(projects.core.model)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.datetime)
}
