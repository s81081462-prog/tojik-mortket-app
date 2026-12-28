package com.tajikmarket.tojikmorket.core.network

interface SessionInvalidator {
    suspend fun onSessionExpired()
}
