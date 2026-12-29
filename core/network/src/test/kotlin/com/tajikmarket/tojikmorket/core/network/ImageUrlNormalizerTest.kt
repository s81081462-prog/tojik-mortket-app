package com.tajikmarket.tojikmorket.core.network

import org.junit.Assert.assertEquals
import org.junit.Test

class ImageUrlNormalizerTest {
    @Test
    fun rewritesLoopbackHostsToEmulatorHostWhenConfigured() {
        assertEquals(
            "http://10.0.2.2:8080/uploads/a.jpg",
            ImageUrlNormalizer.normalize(
                url = "http://localhost:8080/uploads/a.jpg",
                rewriteLocalhost = true,
                apiBaseUrl = "http://10.0.2.2:8080/",
            ),
        )
        assertEquals(
            "http://10.0.2.2:8080/uploads/b.jpg",
            ImageUrlNormalizer.normalize(
                url = "http://127.0.0.1:8080/uploads/b.jpg",
                rewriteLocalhost = true,
                apiBaseUrl = "http://10.0.2.2:8080/",
            ),
        )
        assertEquals(
            "http://10.0.2.2:8080/uploads/c.jpg",
            ImageUrlNormalizer.normalize(
                url = "http://0.0.0.0:8080/uploads/c.jpg",
                rewriteLocalhost = true,
                apiBaseUrl = "http://10.0.2.2:8080/",
            ),
        )
    }

    @Test
    fun rewritesLoopbackHostsToLanHostWhenConfigured() {
        assertEquals(
            "http://192.168.1.3:8080/uploads/a.jpg",
            ImageUrlNormalizer.normalize(
                url = "http://localhost:8080/uploads/a.jpg",
                rewriteLocalhost = true,
                apiBaseUrl = "http://192.168.1.3:8080/",
            ),
        )
        assertEquals(
            "http://192.168.1.3:8080/uploads/b.jpg",
            ImageUrlNormalizer.normalize(
                url = "http://127.0.0.1:8080/uploads/b.jpg",
                rewriteLocalhost = true,
                apiBaseUrl = "http://192.168.1.3:8080/",
            ),
        )
        assertEquals(
            "http://192.168.1.3:8080/uploads/c.jpg",
            ImageUrlNormalizer.normalize(
                url = "http://0.0.0.0:8080/uploads/c.jpg",
                rewriteLocalhost = true,
                apiBaseUrl = "http://192.168.1.3:8080/",
            ),
        )
    }

    @Test
    fun leavesUrlsUnchangedWhenDisabledOrRemote() {
        assertEquals(
            "http://localhost:8080/uploads/a.jpg",
            ImageUrlNormalizer.normalize(
                url = "http://localhost:8080/uploads/a.jpg",
                rewriteLocalhost = false,
                apiBaseUrl = "http://192.168.1.3:8080/",
            ),
        )
        assertEquals(
            "https://api.tojikmorket.tj/uploads/a.jpg",
            ImageUrlNormalizer.normalize(
                url = "https://api.tojikmorket.tj/uploads/a.jpg",
                rewriteLocalhost = true,
                apiBaseUrl = "http://192.168.1.3:8080/",
            ),
        )
    }
}
