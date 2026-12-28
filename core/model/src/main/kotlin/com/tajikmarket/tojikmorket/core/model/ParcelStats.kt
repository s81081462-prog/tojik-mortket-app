package com.tajikmarket.tojikmorket.core.model

data class ParcelStats(
    val heldCount: Int,
    val deliveredTodayCount: Int,
    val dailyStorageFee: Double,
    val currency: String,
    val deliveredTodayRevenue: Double,
)
