package com.tajikmarket.tojikmorket.core.network

import com.tajikmarket.tojikmorket.core.model.AppError
import com.tajikmarket.tojikmorket.core.model.isPickupLocked
import com.tajikmarket.tojikmorket.core.model.isRateLimited
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class ApiErrorParserTest {
    private val parser = ApiErrorParser(Json { ignoreUnknownKeys = true })

    @Test
    fun parsesStandardKtorErrorPayload() {
        val error =
            parser.parse(
                httpStatus = 429,
                rawErrorBody = """{"code":"PICKUP_LOCKED","message":"Locked after 5 failed attempts"}""",
            )
        assertTrue(error is AppError.ApiError)
        assertTrue(error.isPickupLocked)
        assertTrue(error.isRateLimited)
        assertEquals("Locked after 5 failed attempts", error.message)
    }

    @Test
    fun mapsMalformedBodyToFallbackError() {
        val error = parser.parse(httpStatus = 401, rawErrorBody = "not-json", fallbackMessage = "Unauthorized")
        assertTrue(error is AppError.Unauthorized)
        assertEquals("Unauthorized", error.message)
    }

    @Test
    fun mapsIoExceptionToNetworkError() {
        val error = parser.parseThrowable(IOException("Connection reset"))
        assertTrue(error is AppError.NetworkError)
        assertEquals("Connection reset", error.message)
    }
}
