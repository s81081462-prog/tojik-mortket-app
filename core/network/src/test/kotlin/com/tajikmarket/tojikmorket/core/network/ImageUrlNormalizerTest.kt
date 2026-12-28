package com.tajikmarket.tojikmorket.core.network

import org.junit.Assert.assertEquals
import org.junit.Test

class ImageUrlNormalizerTest {
    @Test
    fun rewritesLocalhostAndLoopbackWhenEnabled() {
        assertEquals(
            "http://10.0.2.2:8080/uploads/a.jpg",
            ImageUrlNormalizer.normalize("http://localhost:8080/uploads/a.jpg", rewriteLocalhost = true),
        )
        assertEquals(
            "http://10.0.2.2:8080/uploads/b.jpg",
            ImageUrlNormalizer.normalize("http://127.0.0.1:8080/uploads/b.jpg", rewriteLocalhost = true),
        )
    }

    @Test
    fun leavesUrlsUnchangedWhenDisabledOrRemote() {
        assertEquals(
            "http://localhost:8080/uploads/a.jpg",
            ImageUrlNormalizer.normalize("http://localhost:8080/uploads/a.jpg", rewriteLocalhost = false),
        )
        assertEquals(
            "https://api.tojikmorket.tj/uploads/a.jpg",
            ImageUrlNormalizer.normalize("https://api.tojikmorket.tj/uploads/a.jpg", rewriteLocalhost = true),
        )
    }
}
