plugins {
    alias(libs.plugins.tojik.android.library)
    alias(libs.plugins.tojik.android.hilt)
}

android {
    namespace = "com.tajikmarket.tojikmorket.core.media"

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

dependencies {
    implementation(projects.core.common)
    implementation(libs.androidx.exifinterface)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.robolectric)
    testImplementation(libs.kotlinx.coroutines.test)
}
