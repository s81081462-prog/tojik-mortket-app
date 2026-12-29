package com.tajikmarket.tojikmorket.core.testing

import com.tajikmarket.tojikmorket.core.model.KeeperProfile
import com.tajikmarket.tojikmorket.core.model.Parcel
import com.tajikmarket.tojikmorket.core.model.ParcelStats
import com.tajikmarket.tojikmorket.core.model.ParcelStatus

object TestFixtures {
    const val DEFAULT_DAILY_FEE = 10.0
    const val DEFAULT_CURRENCY = "TJS"

    val sampleKeeperProfile =
        KeeperProfile(
            id = "keeper-1",
            fullName = "Alisher Karimov",
            shopName = "Tojik morket Shop 1",
            phone = "+992900000001",
            address = "Korvon Market, Stall 14, Dushanbe",
            isActive = true,
            createdAt = "2026-10-01T08:00:00Z",
        )

    val sampleStats =
        ParcelStats(
            heldCount = 2,
            deliveredTodayCount = 1,
            dailyStorageFee = DEFAULT_DAILY_FEE,
            currency = DEFAULT_CURRENCY,
            deliveredTodayRevenue = 20.0,
        )

    val activeParcel3Days =
        Parcel(
            id = "parcel-1",
            trackingCode = "PK-74291038",
            title = "iPhone 15 Pro",
            senderName = "Farrukh Rahimov",
            senderPhone = "+992901234567",
            receiverName = "Madina Saidova",
            receiverPhone = "+992935551122",
            imageUrl = "http://10.0.2.2:8080/uploads/parcel-1.jpg",
            status = ParcelStatus.HELD,
            notes = "Fragile box",
            failedPickupAttempts = 0,
            storageDays = 3,
            dailyStorageFee = DEFAULT_DAILY_FEE,
            totalStorageCost = 30.0,
            currency = DEFAULT_CURRENCY,
            createdAt = "2026-12-25T09:30:00Z",
            updatedAt = "2026-12-28T09:30:00Z",
            deliveredAt = null,
        )

    val activeParcel1Day =
        Parcel(
            id = "parcel-2",
            trackingCode = "PK-88104512",
            title = "MacBook Air",
            senderName = "Rustam Nazarov",
            senderPhone = "+992918884433",
            receiverName = "Dilshod Sharifov",
            receiverPhone = "+992987654321",
            imageUrl = "http://10.0.2.2:8080/uploads/parcel-2.jpg",
            status = ParcelStatus.HELD,
            notes = null,
            failedPickupAttempts = 0,
            storageDays = 1,
            dailyStorageFee = DEFAULT_DAILY_FEE,
            totalStorageCost = 10.0,
            currency = DEFAULT_CURRENCY,
            createdAt = "2026-12-27T14:15:00Z",
            updatedAt = "2026-12-28T08:00:00Z",
            deliveredAt = null,
        )

    val deliveredParcel =
        Parcel(
            id = "parcel-3",
            trackingCode = "PK-31048291",
            title = "Coffee grinder",
            senderName = "Sohib Kurbonov",
            senderPhone = "+992901112233",
            receiverName = "Nilufar Odinaeva",
            receiverPhone = "+992939990011",
            imageUrl = "http://10.0.2.2:8080/uploads/parcel-3.jpg",
            status = ParcelStatus.DELIVERED,
            notes = "Paid in cash.",
            failedPickupAttempts = 0,
            storageDays = 2,
            dailyStorageFee = DEFAULT_DAILY_FEE,
            totalStorageCost = 20.0,
            currency = DEFAULT_CURRENCY,
            createdAt = "2026-12-24T10:00:00Z",
            updatedAt = "2026-12-26T16:45:00Z",
            deliveredAt = "2026-12-26T16:45:00Z",
        )
}
