plugins {
    alias(libs.plugins.tojik.android.library)
    alias(libs.plugins.tojik.android.hilt)
    alias(libs.plugins.tojik.android.flavors)
}

android {
    namespace = "com.tajikmarket.tojikmorket.core.data"
}

dependencies {
    implementation(projects.core.common)
    implementation(projects.core.model)
    implementation(projects.core.database)
    implementation(projects.core.datastore)
    implementation(projects.core.network)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
}
