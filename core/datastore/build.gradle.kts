plugins {
    alias(libs.plugins.tojik.android.library)
    alias(libs.plugins.tojik.android.hilt)
}

android {
    namespace = "com.tajikmarket.tojikmorket.core.datastore"

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

dependencies {
    api(projects.core.datastoreProto)
    implementation(projects.core.model)
    implementation(projects.core.common)
    implementation(libs.androidx.datastore)
    implementation(libs.tink.android)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
}
