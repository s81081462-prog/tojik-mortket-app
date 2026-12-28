package com.tajikmarket.tojikmorket.core.model

sealed interface AppError {
    val message: String

    data class ApiError(
        val httpStatus: Int,
        val code: String,
        override val message: String,
    ) : AppError

    data class NetworkError(
        override val message: String,
    ) : AppError

    data class Unauthorized(
        override val message: String,
    ) : AppError

    data class Unknown(
        override val message: String,
    ) : AppError
}

private const val HTTP_TOO_MANY_REQUESTS = 429
private const val PICKUP_LOCKED_CODE = "PICKUP_LOCKED"

val AppError.isPickupLocked: Boolean
    get() =
        this is AppError.ApiError &&
            httpStatus == HTTP_TOO_MANY_REQUESTS &&
            code == PICKUP_LOCKED_CODE

val AppError.isRateLimited: Boolean
    get() = this is AppError.ApiError && httpStatus == HTTP_TOO_MANY_REQUESTS
