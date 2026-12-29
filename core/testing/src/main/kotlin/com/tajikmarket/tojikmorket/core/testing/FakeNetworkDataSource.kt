package com.tajikmarket.tojikmorket.core.testing

import com.tajikmarket.tojikmorket.core.model.AppError
import com.tajikmarket.tojikmorket.core.model.AppResult
import com.tajikmarket.tojikmorket.core.network.TojikMorketNetworkDataSource
import com.tajikmarket.tojikmorket.core.network.model.AuthTokenResponse
import com.tajikmarket.tojikmorket.core.network.model.KeeperProfileResponse
import com.tajikmarket.tojikmorket.core.network.model.PaginatedParcelsResponse
import com.tajikmarket.tojikmorket.core.network.model.ParcelDetailResponse
import com.tajikmarket.tojikmorket.core.network.model.ParcelResponse
import com.tajikmarket.tojikmorket.core.network.model.ParcelStatsResponse
import com.tajikmarket.tojikmorket.core.network.model.ResendOtpResponse
import java.io.File

class FakeNetworkDataSource : TojikMorketNetworkDataSource {
    var loginResult: AppResult<AuthTokenResponse> =
        AppResult.Success(
            AuthTokenResponse(
                accessToken = "fake-access-token",
                refreshToken = "fake-refresh-token",
            ),
        )
    var meResult: AppResult<KeeperProfileResponse> =
        AppResult.Success(
            KeeperProfileResponse(
                id = TestFixtures.sampleKeeperProfile.id,
                fullName = TestFixtures.sampleKeeperProfile.fullName,
                shopName = TestFixtures.sampleKeeperProfile.shopName,
                phone = TestFixtures.sampleKeeperProfile.phone,
                address = TestFixtures.sampleKeeperProfile.address,
                isActive = TestFixtures.sampleKeeperProfile.isActive,
                createdAt = TestFixtures.sampleKeeperProfile.createdAt,
            ),
        )
    var parcelsResult: AppResult<PaginatedParcelsResponse> =
        AppResult.Success(
            PaginatedParcelsResponse(
                items = emptyList(),
                page = 1,
                size = 20,
                totalItems = 0,
                totalPages = 1,
            ),
        )
    var statsResult: AppResult<ParcelStatsResponse> =
        AppResult.Success(
            ParcelStatsResponse(
                heldCount = 2,
                deliveredTodayCount = 1,
                dailyStorageFee = TestFixtures.DEFAULT_DAILY_FEE,
                currency = TestFixtures.DEFAULT_CURRENCY,
                deliveredTodayRevenue = 20.0,
            ),
        )
    var detailResult: AppResult<ParcelDetailResponse> =
        AppResult.Error(AppError.Unknown("Not configured"))
    var createParcelResult: AppResult<ParcelResponse> =
        AppResult.Error(AppError.Unknown("Not configured"))
    var deliverParcelResult: AppResult<ParcelDetailResponse> =
        AppResult.Error(AppError.Unknown("Not configured"))
    var resendOtpResult: AppResult<ResendOtpResponse> =
        AppResult.Success(
            ResendOtpResponse(
                message = "Sent",
                parcelId = "parcel-1",
                recipientPhone = "+992935551122",
            ),
        )

    override suspend fun login(
        phone: String,
        password: String,
    ): AppResult<AuthTokenResponse> = loginResult

    override suspend fun getMe(): AppResult<KeeperProfileResponse> = meResult

    override suspend fun getParcels(
        status: String,
        query: String?,
        page: Int,
        size: Int,
    ): AppResult<PaginatedParcelsResponse> = parcelsResult

    override suspend fun getParcelStats(): AppResult<ParcelStatsResponse> = statsResult

    override suspend fun getParcelDetail(id: String): AppResult<ParcelDetailResponse> = detailResult

    override suspend fun createParcel(
        idempotencyKey: String,
        title: String?,
        senderName: String,
        senderPhone: String,
        receiverName: String,
        receiverPhone: String,
        notes: String?,
        imageFile: File,
    ): AppResult<ParcelResponse> = createParcelResult

    override suspend fun deliverParcel(
        id: String,
        pickupCode: String,
    ): AppResult<ParcelDetailResponse> = deliverParcelResult

    override suspend fun resendOtp(id: String): AppResult<ResendOtpResponse> = resendOtpResult
}
