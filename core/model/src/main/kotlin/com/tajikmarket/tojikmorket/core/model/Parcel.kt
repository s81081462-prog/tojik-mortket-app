package com.tajikmarket.tojikmorket.core.model

data class Parcel(
    val id: String,
    val trackingCode: String,
    val sellerName: String,
    val sellerPhone: String,
    val receiverName: String,
    val receiverPhone: String,
    val imageUrl: String,
    val status: ParcelStatus,
    val notes: String?,
    val failedPickupAttempts: Int,
    val storageDays: Int,
    val dailyStorageFee: Double,
    val totalStorageCost: Double,
    val currency: String,
    val createdAt: String,
    val updatedAt: String,
    val deliveredAt: String?,
)
