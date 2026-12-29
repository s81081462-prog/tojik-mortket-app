package com.tajikmarket.tojikmorket.core.data.repository

import app.cash.turbine.test
import com.tajikmarket.tojikmorket.core.database.dao.ParcelDao
import com.tajikmarket.tojikmorket.core.database.entity.ParcelEntity
import com.tajikmarket.tojikmorket.core.datastore.SessionPreferencesDataSource
import com.tajikmarket.tojikmorket.core.model.AppError
import com.tajikmarket.tojikmorket.core.model.AppLanguage
import com.tajikmarket.tojikmorket.core.model.AppResult
import com.tajikmarket.tojikmorket.core.model.KeeperProfile
import com.tajikmarket.tojikmorket.core.model.ParcelStatus
import com.tajikmarket.tojikmorket.core.model.ThemeMode
import com.tajikmarket.tojikmorket.core.model.UserSession
import com.tajikmarket.tojikmorket.core.network.TojikMorketNetworkDataSource
import com.tajikmarket.tojikmorket.core.network.model.AuthTokenResponse
import com.tajikmarket.tojikmorket.core.network.model.KeeperProfileResponse
import com.tajikmarket.tojikmorket.core.network.model.PaginatedParcelsResponse
import com.tajikmarket.tojikmorket.core.network.model.ParcelDetailResponse
import com.tajikmarket.tojikmorket.core.network.model.ParcelResponse
import com.tajikmarket.tojikmorket.core.network.model.ParcelStatsResponse
import com.tajikmarket.tojikmorket.core.network.model.ResendOtpResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class OfflineFirstParcelRepositoryTest {
    @Test
    fun syncPage1ReplacesStatusAndPage2Appends() =
        runTest {
            val dao = FakeParcelDao()
            val sessionStore = FakeSessionStore()
            val network =
                StubNetworkDataSource().apply {
                    nextParcelsResponse =
                        PaginatedParcelsResponse(
                            items = listOf(parcelDto("p1", "HELD", "2026-12-27T10:00:00Z")),
                            page = 1,
                            size = 20,
                            totalItems = 2,
                            totalPages = 2,
                        )
                }
            val repository = OfflineFirstParcelRepository(network, dao, sessionStore)

            repository.observeParcels(ParcelStatus.HELD).test {
                assertEquals(emptyList<String>(), awaitItem().map { it.id })

                repository.syncParcels(ParcelStatus.HELD, page = 1)
                assertEquals(listOf("p1"), awaitItem().map { it.id })

                network.nextParcelsResponse =
                    PaginatedParcelsResponse(
                        items = listOf(parcelDto("p2", "HELD", "2026-12-26T10:00:00Z")),
                        page = 2,
                        size = 20,
                        totalItems = 2,
                        totalPages = 2,
                    )
                repository.syncParcels(ParcelStatus.HELD, page = 2)
                assertEquals(listOf("p1", "p2"), awaitItem().map { it.id })

                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun createParcelInsertsReturnedParcelImmediatelyAndDeliverMovesToDelivered() =
        runTest {
            val dao = FakeParcelDao()
            val sessionStore = FakeSessionStore()
            val createdDto = parcelDto("p-new", "HELD", "2026-12-28T10:00:00Z")
            val deliveredDto =
                createdDto.copy(
                    status = "DELIVERED",
                    deliveredAt = "2026-12-28T12:00:00Z",
                    totalStorageCost = 10.0,
                )
            val network =
                StubNetworkDataSource().apply {
                    nextCreateResponse = createdDto
                    nextDeliverResponse = ParcelDetailResponse(parcel = deliveredDto)
                }
            val repository = OfflineFirstParcelRepository(network, dao, sessionStore)

            val tempFile = File.createTempFile("test_parcel_", ".jpg")
            try {
                val createResult =
                    repository.createParcel(
                        idempotencyKey = "idem-1",
                        title = "MacBook Air",
                        senderName = "Sender",
                        senderPhone = "+992900000010",
                        receiverName = "Receiver",
                        receiverPhone = "+992900000020",
                        notes = null,
                        imageFile = tempFile,
                    )
                assertTrue(createResult is AppResult.Success)
                assertEquals("idem-1", network.lastIdempotencyKey)

                val deliverResult = repository.deliverParcel("p-new", "1234")
                assertTrue(deliverResult is AppResult.Success)

                repository.observeParcels(ParcelStatus.HELD).test {
                    assertTrue(awaitItem().isEmpty())
                    cancelAndIgnoreRemainingEvents()
                }
                repository.observeParcels(ParcelStatus.DELIVERED).test {
                    val items = awaitItem()
                    assertEquals(1, items.size)
                    assertEquals("2026-12-28T12:00:00Z", items.first().deliveredAt)
                    assertEquals(10.0, items.first().totalStorageCost, 0.001)
                    cancelAndIgnoreRemainingEvents()
                }
            } finally {
                tempFile.delete()
            }
        }

    @Test
    fun getParcelStatsCachesDailyRateInDataStore() =
        runTest {
            val dao = FakeParcelDao()
            val sessionStore = FakeSessionStore()
            val network = StubNetworkDataSource()
            val repository = OfflineFirstParcelRepository(network, dao, sessionStore)

            val result = repository.getParcelStats()
            assertTrue(result is AppResult.Success)
            assertEquals(10.0, sessionStore.savedDailyFee ?: 0.0, 0.001)
            assertEquals("TJS", sessionStore.savedCurrency)
        }

    @Test
    fun authLoginSavesTokensAndProfileAndLogoutClearsRoomAndSession() =
        runTest {
            val dao = FakeParcelDao()
            dao.upsertParcel(
                parcelDto("p1", "HELD", "2026-12-28T10:00:00Z").let { dto ->
                    ParcelEntity(
                        id = dto.id,
                        trackingCode = dto.trackingCode,
                        title = dto.title,
                        senderName = dto.senderName,
                        senderPhone = dto.senderPhone,
                        receiverName = dto.receiverName,
                        receiverPhone = dto.receiverPhone,
                        imageUrl = dto.imageUrl,
                        status = dto.status,
                        notes = dto.notes,
                        failedPickupAttempts = dto.failedPickupAttempts,
                        storageDays = dto.storageDays,
                        dailyStorageFee = dto.dailyStorageFee,
                        totalStorageCost = dto.totalStorageCost,
                        currency = dto.currency,
                        createdAt = dto.createdAt,
                        updatedAt = dto.updatedAt,
                        deliveredAt = dto.deliveredAt,
                    )
                },
            )
            val sessionStore = FakeSessionStore()
            val network = StubNetworkDataSource()
            val authRepo = DefaultAuthRepository(network, sessionStore, dao)

            val loginResult = authRepo.login("992900000001", "secret")
            assertTrue(loginResult is AppResult.Success)
            assertEquals("access-1", sessionStore.accessToken)
            assertEquals("refresh-1", sessionStore.refreshToken)
            assertEquals("Alisher", sessionStore.savedProfile?.fullName)

            authRepo.logout()
            assertEquals(null, sessionStore.accessToken)
            assertEquals(null, sessionStore.refreshToken)
            assertEquals(1, dao.deleteAllCount)
        }

    private fun parcelDto(
        id: String,
        status: String,
        createdAt: String,
    ): ParcelResponse =
        ParcelResponse(
            id = id,
            trackingCode = "PK-$id",
            title = "Test Item",
            senderName = "Sender",
            senderPhone = "+992900000010",
            receiverName = "Receiver",
            receiverPhone = "+992900000020",
            imageUrl = "http://10.0.2.2:8080/uploads/$id.jpg",
            status = status,
            notes = null,
            failedPickupAttempts = 0,
            storageDays = 1,
            dailyStorageFee = 10.0,
            totalStorageCost = 10.0,
            currency = "TJS",
            createdAt = createdAt,
            updatedAt = createdAt,
            deliveredAt = null,
        )
}

private class FakeParcelDao : ParcelDao {
    private val rows = MutableStateFlow<Map<String, ParcelEntity>>(emptyMap())
    var deleteAllCount: Int = 0

    override fun observeActiveParcels(status: String): Flow<List<ParcelEntity>> =
        rows.map { map ->
            map.values
                .filter { it.status == status }
                .sortedByDescending { it.createdAt }
        }

    override fun observeDeliveredParcels(status: String): Flow<List<ParcelEntity>> =
        rows.map { map ->
            map.values
                .filter { it.status == status }
                .sortedByDescending { it.deliveredAt ?: it.updatedAt }
        }

    override suspend fun upsertParcels(parcels: List<ParcelEntity>) {
        rows.value = rows.value + parcels.associateBy { it.id }
    }

    override suspend fun upsertParcel(parcel: ParcelEntity) {
        rows.value = rows.value + (parcel.id to parcel)
    }

    override suspend fun deleteByStatus(status: String) {
        rows.value = rows.value.filterValues { it.status != status }
    }

    override suspend fun deleteAll() {
        deleteAllCount++
        rows.value = emptyMap()
    }
}

private class FakeSessionStore : SessionPreferencesDataSource {
    private val session =
        MutableStateFlow(
            UserSession(
                isAuthenticated = false,
                keeperProfile = null,
                themeMode = ThemeMode.SYSTEM,
                cachedDailyStorageFee = null,
                cachedCurrency = null,
            ),
        )
    private val theme = MutableStateFlow(ThemeMode.SYSTEM)
    private val language = MutableStateFlow(AppLanguage.TAJIK)
    var accessToken: String? = null
    var refreshToken: String? = null
    var savedProfile: KeeperProfile? = null
    var savedDailyFee: Double? = null
    var savedCurrency: String? = null

    override val userSessionFlow: Flow<UserSession> = session
    override val themeModeFlow: Flow<ThemeMode> = theme
    override val appLanguageFlow: Flow<AppLanguage> = language

    override suspend fun getAccessToken(): String? = accessToken

    override suspend fun getRefreshToken(): String? = refreshToken

    override suspend fun saveTokens(
        accessToken: String,
        refreshToken: String,
    ) {
        this.accessToken = accessToken
        this.refreshToken = refreshToken
    }

    override suspend fun saveKeeperProfile(profile: KeeperProfile) {
        savedProfile = profile
    }

    override suspend fun saveDailyRate(
        dailyStorageFee: Double,
        currency: String,
    ) {
        savedDailyFee = dailyStorageFee
        savedCurrency = currency
    }

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        theme.value = themeMode
    }

    override suspend fun setAppLanguage(language: AppLanguage) {
        this.language.value = language
    }

    override suspend fun clearAuthSession() {
        accessToken = null
        refreshToken = null
        savedProfile = null
        savedDailyFee = null
        savedCurrency = null
    }
}

private class StubNetworkDataSource : TojikMorketNetworkDataSource {
    var nextParcelsResponse: PaginatedParcelsResponse =
        PaginatedParcelsResponse(emptyList(), 1, 20, 0, 1)
    var nextCreateResponse: ParcelResponse? = null
    var nextDeliverResponse: ParcelDetailResponse? = null
    var lastIdempotencyKey: String? = null

    override suspend fun login(
        phone: String,
        password: String,
    ): AppResult<AuthTokenResponse> = AppResult.Success(AuthTokenResponse("access-1", "refresh-1"))

    override suspend fun getMe(): AppResult<KeeperProfileResponse> =
        AppResult.Success(
            KeeperProfileResponse(
                id = "k-1",
                fullName = "Alisher",
                shopName = "Tojik morket Shop 1",
                phone = "+992900000001",
            ),
        )

    override suspend fun getParcels(
        status: String,
        query: String?,
        page: Int,
        size: Int,
    ): AppResult<PaginatedParcelsResponse> = AppResult.Success(nextParcelsResponse)

    override suspend fun getParcelStats(): AppResult<ParcelStatsResponse> =
        AppResult.Success(
            ParcelStatsResponse(
                heldCount = 1,
                deliveredTodayCount = 1,
                dailyStorageFee = 10.0,
                currency = "TJS",
                deliveredTodayRevenue = 10.0,
            ),
        )

    override suspend fun getParcelDetail(id: String): AppResult<ParcelDetailResponse> =
        AppResult.Error(AppError.Unknown("Unused"))

    override suspend fun createParcel(
        idempotencyKey: String,
        title: String?,
        senderName: String,
        senderPhone: String,
        receiverName: String,
        receiverPhone: String,
        notes: String?,
        imageFile: File,
    ): AppResult<ParcelResponse> {
        lastIdempotencyKey = idempotencyKey
        return nextCreateResponse?.let { AppResult.Success(it) }
            ?: AppResult.Error(AppError.Unknown("Not configured"))
    }

    override suspend fun deliverParcel(
        id: String,
        pickupCode: String,
    ): AppResult<ParcelDetailResponse> =
        nextDeliverResponse?.let { AppResult.Success(it) }
            ?: AppResult.Error(AppError.Unknown("Not configured"))

    override suspend fun resendOtp(id: String): AppResult<ResendOtpResponse> =
        AppResult.Success(ResendOtpResponse("Sent", id, "+992900000020"))
}
