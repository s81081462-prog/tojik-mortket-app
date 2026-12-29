package com.tajikmarket.tojikmorket.core.testing

import com.tajikmarket.tojikmorket.core.data.repository.ParcelRepository
import com.tajikmarket.tojikmorket.core.model.AppError
import com.tajikmarket.tojikmorket.core.model.AppResult
import com.tajikmarket.tojikmorket.core.model.PaginatedResult
import com.tajikmarket.tojikmorket.core.model.Parcel
import com.tajikmarket.tojikmorket.core.model.ParcelStats
import com.tajikmarket.tojikmorket.core.model.ParcelStatus
import com.tajikmarket.tojikmorket.core.model.ResendOtpResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.io.File

class FakeParcelRepository(
    initialParcels: List<Parcel> = emptyList(),
) : ParcelRepository {
    private val parcelsState = MutableStateFlow(initialParcels)

    var statsResult: AppResult<ParcelStats> = AppResult.Success(TestFixtures.sampleStats)
    var syncError: AppError? = null
    var createParcelError: AppError? = null
    var deliverError: AppError? = null
    var resendOtpError: AppError? = null

    val recordedIdempotencyKeys = mutableListOf<String>()
    var syncCallCount: Int = 0
    var deliverCallCount: Int = 0
    var resendOtpCallCount: Int = 0
    var lastSyncPage: Int = 0
    var nextCreatedTrackingCode: String = "PK-99001122"

    fun setParcels(parcels: List<Parcel>) {
        parcelsState.value = parcels
    }

    override fun observeParcels(status: ParcelStatus): Flow<List<Parcel>> =
        parcelsState.map { list ->
            list.filter { it.status == status }
        }

    override suspend fun syncParcels(
        status: ParcelStatus,
        page: Int,
        size: Int,
    ): AppResult<PaginatedResult<Parcel>> {
        syncCallCount++
        lastSyncPage = page
        syncError?.let { return AppResult.Error(it) }
        val filtered = parcelsState.value.filter { it.status == status }
        return AppResult.Success(
            PaginatedResult(
                items = filtered,
                page = page,
                size = size,
                totalItems = filtered.size,
                totalPages = 1,
            ),
        )
    }

    override suspend fun getParcelStats(): AppResult<ParcelStats> = statsResult

    override suspend fun createParcel(
        idempotencyKey: String,
        title: String?,
        senderName: String,
        senderPhone: String,
        receiverName: String,
        receiverPhone: String,
        notes: String?,
        imageFile: File,
    ): AppResult<Parcel> {
        recordedIdempotencyKeys += idempotencyKey
        createParcelError?.let { return AppResult.Error(it) }
        val created =
            Parcel(
                id = "created-${recordedIdempotencyKeys.size}",
                trackingCode = nextCreatedTrackingCode,
                title = title?.takeIf { it.isNotBlank() },
                senderName = senderName,
                senderPhone = senderPhone,
                receiverName = receiverName,
                receiverPhone = receiverPhone,
                imageUrl = imageFile.toURI().toString(),
                status = ParcelStatus.HELD,
                notes = notes?.takeIf { it.isNotBlank() },
                failedPickupAttempts = 0,
                storageDays = 1,
                dailyStorageFee = TestFixtures.DEFAULT_DAILY_FEE,
                totalStorageCost = TestFixtures.DEFAULT_DAILY_FEE,
                currency = TestFixtures.DEFAULT_CURRENCY,
                createdAt = "2026-12-28T12:00:00Z",
                updatedAt = "2026-12-28T12:00:00Z",
                deliveredAt = null,
            )
        parcelsState.update { listOf(created) + it }
        return AppResult.Success(created)
    }

    override suspend fun deliverParcel(
        id: String,
        pickupCode: String,
    ): AppResult<Parcel> {
        deliverCallCount++
        val configuredError = deliverError
        val target = parcelsState.value.firstOrNull { it.id == id }
        return when {
            configuredError != null -> {
                AppResult.Error(configuredError)
            }

            target == null -> {
                AppResult.Error(
                    AppError.ApiError(
                        httpStatus = 404,
                        code = "PARCEL_NOT_FOUND",
                        message = "Parcel not found.",
                    ),
                )
            }

            else -> {
                val delivered =
                    target.copy(
                        status = ParcelStatus.DELIVERED,
                        deliveredAt = "2026-12-28T15:00:00Z",
                        updatedAt = "2026-12-28T15:00:00Z",
                    )
                parcelsState.update { list -> list.map { if (it.id == id) delivered else it } }
                AppResult.Success(delivered)
            }
        }
    }

    override suspend fun resendOtp(id: String): AppResult<ResendOtpResult> {
        resendOtpCallCount++
        resendOtpError?.let { return AppResult.Error(it) }
        val receiverPhone =
            parcelsState.value.firstOrNull { it.id == id }?.receiverPhone ?: "+992900000000"
        return AppResult.Success(
            ResendOtpResult(
                message = "Pickup code sent to receiver.",
                parcelId = id,
                recipientPhone = receiverPhone,
            ),
        )
    }
}
