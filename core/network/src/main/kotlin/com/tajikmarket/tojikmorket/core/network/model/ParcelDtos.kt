package com.tajikmarket.tojikmorket.core.network.model

import kotlinx.serialization.Serializable

@Serializable
data class ParcelResponse(
    val id: String,
    val trackingCode: String,
    val title: String? = null,
    val senderName: String,
    val senderPhone: String,
    val receiverName: String,
    val receiverPhone: String,
    val imageUrl: String,
    val status: String,
    val notes: String? = null,
    val failedPickupAttempts: Int = 0,
    val storageDays: Int = 1,
    val dailyStorageFee: Double = 0.0,
    val totalStorageCost: Double = 0.0,
    val currency: String = "TJS",
    val createdAt: String,
    val updatedAt: String,
    val deliveredAt: String? = null,
)

@Serializable
data class PaginatedParcelsResponse(
    val items: List<ParcelResponse>,
    val page: Int,
    val size: Int,
    val totalItems: Int,
    val totalPages: Int,
)

@Serializable
data class ParcelStatsResponse(
    val heldCount: Int,
    val deliveredTodayCount: Int,
    val dailyStorageFee: Double,
    val currency: String,
    val deliveredTodayRevenue: Double,
)

@Serializable
data class SmsLogResponse(
    val id: Long,
    val recipientPhone: String,
    val smsType: String,
    val status: String,
    val retryCount: Int = 0,
    val createdAt: String,
)

@Serializable
data class ParcelDetailResponse(
    val parcel: ParcelResponse,
    val smsLogs: List<SmsLogResponse> = emptyList(),
)

@Serializable
data class DeliverParcelRequest(
    val pickupCode: String,
)

@Serializable
data class ResendOtpResponse(
    val message: String,
    val parcelId: String,
    val recipientPhone: String,
)

@Serializable
data class ApiErrorResponse(
    val code: String = "UNKNOWN_ERROR",
    val message: String = "",
)
