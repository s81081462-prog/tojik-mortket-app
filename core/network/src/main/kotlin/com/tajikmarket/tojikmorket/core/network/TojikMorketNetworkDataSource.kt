package com.tajikmarket.tojikmorket.core.network

import com.tajikmarket.tojikmorket.core.model.AppResult
import com.tajikmarket.tojikmorket.core.network.model.AuthTokenResponse
import com.tajikmarket.tojikmorket.core.network.model.KeeperProfileResponse
import com.tajikmarket.tojikmorket.core.network.model.PaginatedParcelsResponse
import com.tajikmarket.tojikmorket.core.network.model.ParcelDetailResponse
import com.tajikmarket.tojikmorket.core.network.model.ParcelResponse
import com.tajikmarket.tojikmorket.core.network.model.ParcelStatsResponse
import com.tajikmarket.tojikmorket.core.network.model.ResendOtpResponse
import java.io.File

interface TojikMorketNetworkDataSource {
    suspend fun login(
        phone: String,
        password: String,
    ): AppResult<AuthTokenResponse>

    suspend fun getMe(): AppResult<KeeperProfileResponse>

    suspend fun getParcels(
        status: String,
        query: String? = null,
        page: Int = 1,
        size: Int = 20,
    ): AppResult<PaginatedParcelsResponse>

    suspend fun getParcelStats(): AppResult<ParcelStatsResponse>

    suspend fun getParcelDetail(id: String): AppResult<ParcelDetailResponse>

    suspend fun createParcel(
        idempotencyKey: String,
        title: String?,
        senderName: String,
        senderPhone: String,
        receiverName: String,
        receiverPhone: String,
        notes: String?,
        imageFile: File,
    ): AppResult<ParcelResponse>

    suspend fun deliverParcel(
        id: String,
        pickupCode: String,
    ): AppResult<ParcelDetailResponse>

    suspend fun resendOtp(id: String): AppResult<ResendOtpResponse>
}
