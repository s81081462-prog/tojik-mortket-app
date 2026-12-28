package com.tajikmarket.tojikmorket.core.model

data class SmsLog(
    val id: String,
    val parcelId: String,
    val recipientPhone: String,
    val type: String,
    val status: String,
    val message: String,
    val createdAt: String,
)
