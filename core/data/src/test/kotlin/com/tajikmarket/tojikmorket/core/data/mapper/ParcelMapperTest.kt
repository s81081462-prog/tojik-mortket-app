package com.tajikmarket.tojikmorket.core.data.mapper

import com.tajikmarket.tojikmorket.core.model.ParcelStatus
import com.tajikmarket.tojikmorket.core.network.model.ParcelResponse
import org.junit.Assert.assertEquals
import org.junit.Test

class ParcelMapperTest {
    @Test
    fun mapsDtoToEntityAndExternalModelPreservingAllFields() {
        val dto =
            ParcelResponse(
                id = "id-1",
                trackingCode = "PK-12345678",
                title = "MacBook Air",
                senderName = "Sender",
                senderPhone = "+992901112233",
                receiverName = "Receiver",
                receiverPhone = "+992904445566",
                imageUrl = "http://10.0.2.2:8080/uploads/img.jpg",
                status = "DELIVERED",
                notes = "Handle with care",
                failedPickupAttempts = 2,
                storageDays = 4,
                dailyStorageFee = 12.5,
                totalStorageCost = 50.0,
                currency = "TJS",
                createdAt = "2026-12-20T09:00:00Z",
                updatedAt = "2026-12-24T11:30:00Z",
                deliveredAt = "2026-12-24T11:30:00Z",
            )

        val entity = dto.asEntity()
        val model = entity.asExternalModel()

        assertEquals("id-1", model.id)
        assertEquals("PK-12345678", model.trackingCode)
        assertEquals("MacBook Air", model.title)
        assertEquals("Sender", model.senderName)
        assertEquals("+992901112233", model.senderPhone)
        assertEquals("Receiver", model.receiverName)
        assertEquals("+992904445566", model.receiverPhone)
        assertEquals(ParcelStatus.DELIVERED, model.status)
        assertEquals("Handle with care", model.notes)
        assertEquals(2, model.failedPickupAttempts)
        assertEquals(4, model.storageDays)
        assertEquals(12.5, model.dailyStorageFee, 0.001)
        assertEquals(50.0, model.totalStorageCost, 0.001)
        assertEquals("TJS", model.currency)
        assertEquals("2026-12-24T11:30:00Z", model.deliveredAt)
    }
}
