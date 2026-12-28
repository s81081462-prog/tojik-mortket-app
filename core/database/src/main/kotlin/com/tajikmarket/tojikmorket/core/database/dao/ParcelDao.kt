package com.tajikmarket.tojikmorket.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.tajikmarket.tojikmorket.core.database.entity.ParcelEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ParcelDao {
    @Query("SELECT * FROM parcels WHERE status = :status ORDER BY created_at DESC")
    fun observeActiveParcels(status: String = "HELD"): Flow<List<ParcelEntity>>

    @Query("SELECT * FROM parcels WHERE status = :status ORDER BY delivered_at DESC, updated_at DESC")
    fun observeDeliveredParcels(status: String = "DELIVERED"): Flow<List<ParcelEntity>>

    @Upsert
    suspend fun upsertParcels(parcels: List<ParcelEntity>)

    @Upsert
    suspend fun upsertParcel(parcel: ParcelEntity)

    @Query("DELETE FROM parcels WHERE status = :status")
    suspend fun deleteByStatus(status: String)

    @Transaction
    suspend fun replaceByStatus(
        status: String,
        parcels: List<ParcelEntity>,
    ) {
        deleteByStatus(status)
        upsertParcels(parcels)
    }

    @Query("DELETE FROM parcels")
    suspend fun deleteAll()
}
