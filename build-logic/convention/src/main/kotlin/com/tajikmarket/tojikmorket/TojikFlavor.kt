package com.tajikmarket.tojikmorket

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.LibraryExtension

@Suppress("EnumEntryName")
enum class FlavorDimension {
    contentType,
}

@Suppress("EnumEntryName")
enum class TojikFlavor(
    val dimension: FlavorDimension,
    val applicationIdSuffix: String? = null,
    val versionNameSuffix: String? = null,
) {
    demo(
        dimension = FlavorDimension.contentType,
        applicationIdSuffix = ".demo",
        versionNameSuffix = "-demo",
    ),
    prod(
        dimension = FlavorDimension.contentType,
    ),
}

internal fun configureApplicationFlavors(extension: ApplicationExtension) {
    extension.apply {
        flavorDimensions += FlavorDimension.contentType.name
        productFlavors {
            TojikFlavor.entries.forEach { flavor ->
                create(flavor.name) {
                    dimension = flavor.dimension.name
                    if (flavor.applicationIdSuffix != null) {
                        applicationIdSuffix = flavor.applicationIdSuffix
                    }
                    if (flavor.versionNameSuffix != null) {
                        versionNameSuffix = flavor.versionNameSuffix
                    }
                }
            }
        }
    }
}

internal fun configureLibraryFlavors(extension: LibraryExtension) {
    extension.apply {
        flavorDimensions += FlavorDimension.contentType.name
        productFlavors {
            TojikFlavor.entries.forEach { flavor ->
                create(flavor.name) {
                    dimension = flavor.dimension.name
                }
            }
        }
    }
}
