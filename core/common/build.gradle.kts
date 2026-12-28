plugins {
    alias(libs.plugins.tojik.jvm.library)
    alias(libs.plugins.tojik.android.hilt)
}

dependencies {
    implementation(projects.core.model)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.datetime)

    testImplementation(libs.junit)
}
