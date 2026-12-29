package com.tajikmarket.tojikmorket.core.data.repository

import com.tajikmarket.tojikmorket.core.data.mapper.asEntity
import com.tajikmarket.tojikmorket.core.data.mapper.asExternalModel
import com.tajikmarket.tojikmorket.core.database.dao.ParcelDao
import com.tajikmarket.tojikmorket.core.datastore.SessionPreferencesDataSource
import com.tajikmarket.tojikmorket.core.model.AppResult
import com.tajikmarket.tojikmorket.core.model.PaginatedResult
import com.tajikmarket.tojikmorket.core.model.Parcel
import com.tajikmarket.tojikmorket.core.model.ParcelStats
import com.tajikmarket.tojikmorket.core.model.ParcelStatus
import com.tajikmarket.tojikmorket.core.model.ResendOtpResult
import com.tajikmarket.tojikmorket.core.network.TojikMorketNetworkDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

interface ParcelRepository {
    fun observeParcels(status: ParcelStatus): Flow<List<Parcel>>

    suspend fun syncParcels(
        status: ParcelStatus,
        page: Int = 1,
        size: Int = DEFAULT_PAGE_SIZE,
    ): AppResult<PaginatedResult<Parcel>>

    suspend fun getParcelStats(): AppResult<ParcelStats>

    suspend fun createParcel(
        idempotencyKey: String,
        title: String?,
        senderName: String,
        senderPhone: String,
        receiverName: String,
        receiverPhone: String,
        notes: String?,
        imageFile: File,
    ): AppResult<Parcel>

    suspend fun deliverParcel(
        id: String,
        pickupCode: String,
    ): AppResult<Parcel>

    suspend fun resendOtp(id: String): AppResult<ResendOtpResult>

    companion object {
        const val DEFAULT_PAGE_SIZE = 20
    }
}

@Singleton
internal class OfflineFirstParcelRepository
    @Inject
    constructor(
        private val networkDataSource: TojikMorketNetworkDataSource,
        private val parcelDao: ParcelDao,
        private val sessionPreferencesDataSource: SessionPreferencesDataSource,
    ) : ParcelRepository {
        override fun observeParcels(status: ParcelStatus): Flow<List<Parcel>> {
            val entityFlow =
                if (status == ParcelStatus.DELIVERED) {
                    parcelDao.observeDeliveredParcels(status.name)
                } else {
                    parcelDao.observeActiveParcels(status.name)
                }
            return entityFlow.map { entities -> entities.map { it.asExternalModel() } }
        }

        override suspend fun syncParcels(
            status: ParcelStatus,
            page: Int,
            size: Int,
        ): AppResult<PaginatedResult<Parcel>> =
            when (
                val result =
                    networkDataSource.getParcels(
                        status = status.name,
                        query = null,
                        page = page,
                        size = size,
                    )
            ) {
                is AppResult.Error -> {
                    result
                }

                is AppResult.Success -> {
                    val response = result.data
                    val entities = response.items.map { it.asEntity() }
                    if (page <= 1) {
                        parcelDao.replaceByStatus(status = status.name, parcels = entities)
                    } else {
                        parcelDao.upsertParcels(entities)
                    }
                    AppResult.Success(
                        PaginatedResult(
                            items = entities.map { it.asExternalModel() },
                            page = response.page,
                            size = response.size,
                            totalItems = response.totalItems,
                            totalPages = response.totalPages,
                        ),
                    )
                }
            }

        override suspend fun getParcelStats(): AppResult<ParcelStats> =
            when (val result = networkDataSource.getParcelStats()) {
                is AppResult.Error -> {
                    result
                }

                is AppResult.Success -> {
                    val stats = result.data.asExternalModel()
                    sessionPreferencesDataSource.saveDailyRate(
                        dailyStorageFee = stats.dailyStorageFee,
                        currency = stats.currency,
                    )
                    AppResult.Success(stats)
                }
            }

        override suspend fun createParcel(
            idempotencyKey: String,
            title: String?,
            senderName: String,
            senderPhone: String,
            receiverName: String,
            receiverPhone: String,
            notes: String?,
            imageFile: File,
        ): AppResult<Parcel> =
            when (
                val result =
                    networkDataSource.createParcel(
                        idempotencyKey = idempotencyKey,
                        title = title,
                        senderName = senderName,
                        senderPhone = senderPhone,
                        receiverName = receiverName,
                        receiverPhone = receiverPhone,
                        notes = notes,
                        imageFile = imageFile,
                    )
            ) {
                is AppResult.Error -> {
                    result
                }

                is AppResult.Success -> {
                    val entity = result.data.asEntity()
                    parcelDao.upsertParcel(entity)
                    AppResult.Success(entity.asExternalModel())
                }
            }

        override suspend fun deliverParcel(
            id: String,
            pickupCode: String,
        ): AppResult<Parcel> =
            when (val result = networkDataSource.deliverParcel(id = id, pickupCode = pickupCode)) {
                is AppResult.Error -> {
                    result
                }

                is AppResult.Success -> {
                    val entity = result.data.parcel.asEntity()
                    parcelDao.upsertParcel(entity)
                    AppResult.Success(entity.asExternalModel())
                }
            }

        override suspend fun resendOtp(id: String): AppResult<ResendOtpResult> =
            when (val result = networkDataSource.resendOtp(id)) {
                is AppResult.Error -> result
                is AppResult.Success -> AppResult.Success(result.data.asExternalModel())
            }
    }
