package com.tajikmarket.tojikmorket.core.network

import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

object ImageUrlNormalizer {
    private val LOOPBACK_HOSTS = setOf("localhost", "127.0.0.1", "0.0.0.0")

    fun normalize(
        url: String,
        rewriteLocalhost: Boolean = BuildConfig.REWRITE_LOCALHOST_IMAGES,
        apiBaseUrl: String = BuildConfig.API_BASE_URL,
    ): String {
        val parsedUrl = url.takeIf { rewriteLocalhost }?.toHttpUrlOrNull()
        val targetHost = apiBaseUrl.toHttpUrlOrNull()?.host
        return if (parsedUrl != null && targetHost != null && parsedUrl.host in LOOPBACK_HOSTS) {
            parsedUrl
                .newBuilder()
                .host(targetHost)
                .build()
                .toString()
        } else {
            url
        }
    }
}
