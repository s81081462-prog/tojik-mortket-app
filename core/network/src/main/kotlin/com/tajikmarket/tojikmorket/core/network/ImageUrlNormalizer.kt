package com.tajikmarket.tojikmorket.core.network

object ImageUrlNormalizer {
    private const val LOCALHOST_PREFIX = "http://localhost:"
    private const val LOOPBACK_PREFIX = "http://127.0.0.1:"
    private const val EMULATOR_HOST_PREFIX = "http://10.0.2.2:"

    fun normalize(
        url: String,
        rewriteLocalhost: Boolean = BuildConfig.REWRITE_LOCALHOST_IMAGES,
    ): String {
        if (!rewriteLocalhost) {
            return url
        }
        return when {
            url.startsWith(LOCALHOST_PREFIX) -> url.replaceFirst(LOCALHOST_PREFIX, EMULATOR_HOST_PREFIX)
            url.startsWith(LOOPBACK_PREFIX) -> url.replaceFirst(LOOPBACK_PREFIX, EMULATOR_HOST_PREFIX)
            else -> url
        }
    }
}
