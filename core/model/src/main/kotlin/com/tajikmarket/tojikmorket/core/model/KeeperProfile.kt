package com.tajikmarket.tojikmorket.core.model

data class KeeperProfile(
    val id: String,
    val fullName: String,
    val shopName: String,
    val phone: String,
    val address: String,
    val isActive: Boolean,
    val createdAt: String,
)
