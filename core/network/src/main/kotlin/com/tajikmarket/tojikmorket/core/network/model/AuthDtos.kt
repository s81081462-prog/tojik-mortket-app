package com.tajikmarket.tojikmorket.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val phone: String,
    val password: String,
)

@Serializable
data class RefreshRequest(
    val refreshToken: String,
)

@Serializable
data class SendOtpRequest(
    val phone: String,
)

@Serializable
data class VerifyOtpRequest(
    val phone: String,
    val code: String,
)

@Serializable
data class AuthTokenResponse(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String = "Bearer",
    val expiresInSeconds: Long = 3600L,
)

@Serializable
data class KeeperProfileResponse(
    val id: String,
    val fullName: String,
    val shopName: String,
    val phone: String,
    val address: String = "",
    val isActive: Boolean = true,
    val createdAt: String = "",
)
