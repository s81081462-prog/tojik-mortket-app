package com.tajikmarket.tojikmorket.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "parcels")
data class ParcelEntity(
    @PrimaryKey
    val id: String,
    @ColumnInfo(name = "tracking_code")
    val trackingCode: String,
    val title: String?,
    @ColumnInfo(name = "sender_name")
    val senderName: String,
    @ColumnInfo(name = "sender_phone")
    val senderPhone: String,
    @ColumnInfo(name = "receiver_name")
    val receiverName: String,
    @ColumnInfo(name = "receiver_phone")
    val receiverPhone: String,
    @ColumnInfo(name = "image_url")
    val imageUrl: String,
    val status: String,
    val notes: String?,
    @ColumnInfo(name = "failed_pickup_attempts")
    val failedPickupAttempts: Int,
    @ColumnInfo(name = "storage_days")
    val storageDays: Int,
    @ColumnInfo(name = "daily_storage_fee")
    val dailyStorageFee: Double,
    @ColumnInfo(name = "total_storage_cost")
    val totalStorageCost: Double,
    val currency: String,
    @ColumnInfo(name = "created_at")
    val createdAt: String,
    @ColumnInfo(name = "updated_at")
    val updatedAt: String,
    @ColumnInfo(name = "delivered_at")
    val deliveredAt: String?,
)
