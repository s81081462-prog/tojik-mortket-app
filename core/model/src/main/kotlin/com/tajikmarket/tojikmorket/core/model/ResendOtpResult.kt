package com.tajikmarket.tojikmorket.core.model

data class ResendOtpResult(
    val message: String,
    val parcelId: String,
    val recipientPhone: String,
)
