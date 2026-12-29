package com.tajikmarket.tojikmorket.core.data.mapper

import com.tajikmarket.tojikmorket.core.database.entity.ParcelEntity
import com.tajikmarket.tojikmorket.core.model.KeeperProfile
import com.tajikmarket.tojikmorket.core.model.Parcel
import com.tajikmarket.tojikmorket.core.model.ParcelStats
import com.tajikmarket.tojikmorket.core.model.ParcelStatus
import com.tajikmarket.tojikmorket.core.model.ResendOtpResult
import com.tajikmarket.tojikmorket.core.network.model.KeeperProfileResponse
import com.tajikmarket.tojikmorket.core.network.model.ParcelResponse
import com.tajikmarket.tojikmorket.core.network.model.ParcelStatsResponse
import com.tajikmarket.tojikmorket.core.network.model.ResendOtpResponse

fun ParcelResponse.asEntity(): ParcelEntity =
    ParcelEntity(
        id = id,
        trackingCode = trackingCode,
        title = title,
        senderName = senderName,
        senderPhone = senderPhone,
        receiverName = receiverName,
        receiverPhone = receiverPhone,
        imageUrl = imageUrl,
        status = ParcelStatus.fromValue(status).name,
        notes = notes,
        failedPickupAttempts = failedPickupAttempts,
        storageDays = storageDays,
        dailyStorageFee = dailyStorageFee,
        totalStorageCost = totalStorageCost,
        currency = currency,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deliveredAt = deliveredAt,
    )

fun ParcelEntity.asExternalModel(): Parcel =
    Parcel(
        id = id,
        trackingCode = trackingCode,
        title = title,
        senderName = senderName,
        senderPhone = senderPhone,
        receiverName = receiverName,
        receiverPhone = receiverPhone,
        imageUrl = imageUrl,
        status = ParcelStatus.fromValue(status),
        notes = notes,
        failedPickupAttempts = failedPickupAttempts,
        storageDays = storageDays,
        dailyStorageFee = dailyStorageFee,
        totalStorageCost = totalStorageCost,
        currency = currency,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deliveredAt = deliveredAt,
    )

fun ParcelResponse.asExternalModel(): Parcel = asEntity().asExternalModel()

fun KeeperProfileResponse.asExternalModel(): KeeperProfile =
    KeeperProfile(
        id = id,
        fullName = fullName,
        shopName = shopName,
        phone = phone,
        address = address,
        isActive = isActive,
        createdAt = createdAt,
    )

fun ParcelStatsResponse.asExternalModel(): ParcelStats =
    ParcelStats(
        heldCount = heldCount,
        deliveredTodayCount = deliveredTodayCount,
        dailyStorageFee = dailyStorageFee,
        currency = currency,
        deliveredTodayRevenue = deliveredTodayRevenue,
    )

fun ResendOtpResponse.asExternalModel(): ResendOtpResult =
    ResendOtpResult(
        message = message,
        parcelId = parcelId,
        recipientPhone = recipientPhone,
    )
