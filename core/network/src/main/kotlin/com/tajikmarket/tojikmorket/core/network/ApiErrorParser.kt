package com.tajikmarket.tojikmorket.core.network

import com.tajikmarket.tojikmorket.core.model.AppError
import com.tajikmarket.tojikmorket.core.network.model.ApiErrorResponse
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import retrofit2.Response
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private const val HTTP_UNAUTHORIZED = 401

@Singleton
class ApiErrorParser
    @Inject
    constructor(
        private val json: Json,
    ) {
        fun parseHttpError(response: Response<*>): AppError {
            val status = response.code()
            val rawBody = runCatching { response.errorBody()?.string() }.getOrNull()
            return parse(httpStatus = status, rawErrorBody = rawBody, fallbackMessage = response.message())
        }

        fun parse(
            httpStatus: Int,
            rawErrorBody: String?,
            fallbackMessage: String = "",
        ): AppError {
            val parsed =
                rawErrorBody
                    ?.takeIf { it.isNotBlank() }
                    ?.let { body ->
                        try {
                            json.decodeFromString<ApiErrorResponse>(body)
                        } catch (_: SerializationException) {
                            null
                        }
                    }
            val code = parsed?.code ?: "HTTP_$httpStatus"
            val message =
                parsed?.message?.takeIf { it.isNotBlank() }
                    ?: fallbackMessage.ifBlank { "Request failed ($httpStatus)" }

            return if (httpStatus == HTTP_UNAUTHORIZED && code == "HTTP_401") {
                AppError.Unauthorized(message = message)
            } else {
                AppError.ApiError(
                    httpStatus = httpStatus,
                    code = code,
                    message = message,
                )
            }
        }

        fun parseThrowable(throwable: Throwable): AppError =
            when (throwable) {
                is IOException -> AppError.NetworkError(throwable.message ?: "Network error. Please try again.")
                else -> AppError.Unknown(throwable.message ?: "Something went wrong.")
            }
    }
