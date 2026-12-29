package com.tajikmarket.tojikmorket.core.model

data class SmsLog(
    val id: Long,
    val recipientPhone: String,
    val smsType: String,
    val status: String,
    val retryCount: Int,
    val createdAt: String,
)
