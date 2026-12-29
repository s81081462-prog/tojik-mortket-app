package com.tajikmarket.tojikmorket.core.network

import android.content.Context
import com.tajikmarket.tojikmorket.core.model.AppError
import com.tajikmarket.tojikmorket.core.model.AppResult
import com.tajikmarket.tojikmorket.core.network.model.AuthTokenResponse
import com.tajikmarket.tojikmorket.core.network.model.KeeperProfileResponse
import com.tajikmarket.tojikmorket.core.network.model.PaginatedParcelsResponse
import com.tajikmarket.tojikmorket.core.network.model.ParcelDetailResponse
import com.tajikmarket.tojikmorket.core.network.model.ParcelResponse
import com.tajikmarket.tojikmorket.core.network.model.ParcelStatsResponse
import com.tajikmarket.tojikmorket.core.network.model.ResendOtpResponse
import com.tajikmarket.tojikmorket.core.network.model.SmsLogResponse
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.datetime.Clock
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.ceil
import kotlin.math.max

private const val DEMO_DELAY_MS = 250L
private const val DEMO_DAILY_FEE = 10.0
private const val DEMO_CURRENCY = "TJS"
private const val DEMO_VALID_PICKUP_CODE = "1234"
private const val DEMO_MAX_PICKUP_ATTEMPTS = 5
private const val DEMO_RESEND_COOLDOWN_MS = 120_000L
private const val HTTP_BAD_REQUEST = 400
private const val HTTP_UNAUTHORIZED = 401
private const val HTTP_NOT_FOUND = 404
private const val HTTP_TOO_MANY_REQUESTS = 429
private const val SECONDS_PER_HOUR = 3600L

@Singleton
internal class DemoNetworkDataSource
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : TojikMorketNetworkDataSource {
        private val mutex = Mutex()
        private val parcelsById = LinkedHashMap<String, ParcelResponse>()
        private val idempotencyCache = mutableMapOf<String, ParcelResponse>()
        private val resendTimestampsMs = mutableMapOf<String, Long>()
        private var trackingSequence = 104

        init {
            seedFixtures().forEach { parcel ->
                parcelsById[parcel.id] = parcel
            }
        }

        override suspend fun login(
            phone: String,
            password: String,
        ): AppResult<AuthTokenResponse> {
            delay(DEMO_DELAY_MS)
            if (password == "wrong" || password.isBlank()) {
                return AppResult.Error(
                    AppError.ApiError(
                        httpStatus = HTTP_UNAUTHORIZED,
                        code = "INVALID_CREDENTIALS",
                        message = "Invalid phone number or password.",
                    ),
                )
            }
            return AppResult.Success(
                AuthTokenResponse(
                    accessToken = "demo-access-token-${UUID.randomUUID()}",
                    refreshToken = "demo-refresh-token-${UUID.randomUUID()}",
                    tokenType = "Bearer",
                    expiresInSeconds = SECONDS_PER_HOUR,
                ),
            )
        }

        override suspend fun getMe(): AppResult<KeeperProfileResponse> {
            delay(DEMO_DELAY_MS)
            return AppResult.Success(
                KeeperProfileResponse(
                    id = "keeper-demo-1",
                    fullName = "Alisher Karimov",
                    shopName = "Tojik morket Shop 1",
                    phone = "+992900000001",
                    address = "Korvon Market, Stall 14, Dushanbe",
                    isActive = true,
                    createdAt = "2026-10-01T08:00:00Z",
                ),
            )
        }

        override suspend fun getParcels(
            status: String,
            query: String?,
            page: Int,
            size: Int,
        ): AppResult<PaginatedParcelsResponse> {
            delay(DEMO_DELAY_MS)
            return mutex.withLock {
                val filtered =
                    parcelsById.values
                        .filter { it.status.equals(status, ignoreCase = true) }
                        .filter { parcel ->
                            val q = query?.trim()?.lowercase().orEmpty()
                            if (q.isEmpty()) {
                                true
                            } else {
                                parcel.trackingCode.lowercase().contains(q) ||
                                    parcel.title?.lowercase()?.contains(q) == true ||
                                    parcel.senderName.lowercase().contains(q) ||
                                    parcel.senderPhone.lowercase().contains(q) ||
                                    parcel.receiverName.lowercase().contains(q) ||
                                    parcel.receiverPhone.lowercase().contains(q)
                            }
                        }.sortedByDescending {
                            if (status.equals("DELIVERED", ignoreCase = true)) {
                                it.deliveredAt ?: it.updatedAt
                            } else {
                                it.createdAt
                            }
                        }

                val safeSize = max(1, size)
                val safePage = max(1, page)
                val totalItems = filtered.size
                val totalPages = max(1, ceil(totalItems.toDouble() / safeSize).toInt())
                val fromIndex = ((safePage - 1) * safeSize).coerceAtMost(totalItems)
                val toIndex = (fromIndex + safeSize).coerceAtMost(totalItems)

                AppResult.Success(
                    PaginatedParcelsResponse(
                        items = filtered.subList(fromIndex, toIndex),
                        page = safePage,
                        size = safeSize,
                        totalItems = totalItems,
                        totalPages = totalPages,
                    ),
                )
            }
        }

        override suspend fun getParcelStats(): AppResult<ParcelStatsResponse> {
            delay(DEMO_DELAY_MS)
            return mutex.withLock {
                val held = parcelsById.values.filter { it.status == "HELD" }
                val delivered = parcelsById.values.filter { it.status == "DELIVERED" }
                AppResult.Success(
                    ParcelStatsResponse(
                        heldCount = held.size,
                        deliveredTodayCount = delivered.size,
                        dailyStorageFee = DEMO_DAILY_FEE,
                        currency = DEMO_CURRENCY,
                        deliveredTodayRevenue = delivered.sumOf { it.totalStorageCost },
                    ),
                )
            }
        }

        override suspend fun getParcelDetail(id: String): AppResult<ParcelDetailResponse> {
            delay(DEMO_DELAY_MS)
            return mutex.withLock {
                val parcel =
                    parcelsById[id]
                        ?: return@withLock AppResult.Error(
                            AppError.ApiError(
                                httpStatus = HTTP_NOT_FOUND,
                                code = "PARCEL_NOT_FOUND",
                                message = "Parcel not found.",
                            ),
                        )
                AppResult.Success(ParcelDetailResponse(parcel = parcel, smsLogs = sampleSmsLogs(parcel)))
            }
        }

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
            delay(DEMO_DELAY_MS)
            return mutex.withLock {
                idempotencyCache[idempotencyKey]?.let { existing ->
                    return@withLock AppResult.Success(existing)
                }

                val persistedImage = persistDemoImage(imageFile)
                val nowIso = Clock.System.now().toString()
                val newId = UUID.randomUUID().toString()
                val tracking = "PK-9021${trackingSequence++}"
                val created =
                    ParcelResponse(
                        id = newId,
                        trackingCode = tracking,
                        title = title?.takeIf { it.isNotBlank() },
                        senderName = senderName,
                        senderPhone = senderPhone,
                        receiverName = receiverName,
                        receiverPhone = receiverPhone,
                        imageUrl = persistedImage,
                        status = "HELD",
                        notes = notes?.takeIf { it.isNotBlank() },
                        failedPickupAttempts = 0,
                        storageDays = 1,
                        dailyStorageFee = DEMO_DAILY_FEE,
                        totalStorageCost = DEMO_DAILY_FEE,
                        currency = DEMO_CURRENCY,
                        createdAt = nowIso,
                        updatedAt = nowIso,
                        deliveredAt = null,
                    )
                parcelsById[newId] = created
                idempotencyCache[idempotencyKey] = created
                AppResult.Success(created)
            }
        }

        override suspend fun deliverParcel(
            id: String,
            pickupCode: String,
        ): AppResult<ParcelDetailResponse> {
            delay(DEMO_DELAY_MS)
            return mutex.withLock {
                val parcel =
                    parcelsById[id]
                        ?: return@withLock AppResult.Error(
                            AppError.ApiError(
                                httpStatus = HTTP_NOT_FOUND,
                                code = "PARCEL_NOT_FOUND",
                                message = "Parcel not found.",
                            ),
                        )

                if (parcel.failedPickupAttempts >= DEMO_MAX_PICKUP_ATTEMPTS) {
                    return@withLock AppResult.Error(lockedError())
                }

                if (pickupCode != DEMO_VALID_PICKUP_CODE) {
                    val attempts = parcel.failedPickupAttempts + 1
                    val updated = parcel.copy(failedPickupAttempts = attempts)
                    parcelsById[id] = updated
                    return@withLock if (attempts >= DEMO_MAX_PICKUP_ATTEMPTS) {
                        AppResult.Error(lockedError())
                    } else {
                        val remaining = DEMO_MAX_PICKUP_ATTEMPTS - attempts
                        AppResult.Error(
                            AppError.ApiError(
                                httpStatus = HTTP_BAD_REQUEST,
                                code = "INVALID_PICKUP_CODE",
                                message = "Incorrect pickup code. $remaining attempts left.",
                            ),
                        )
                    }
                }

                val nowIso = Clock.System.now().toString()
                val delivered =
                    parcel.copy(
                        status = "DELIVERED",
                        updatedAt = nowIso,
                        deliveredAt = nowIso,
                    )
                parcelsById[id] = delivered
                AppResult.Success(ParcelDetailResponse(parcel = delivered, smsLogs = sampleSmsLogs(delivered)))
            }
        }

        override suspend fun resendOtp(id: String): AppResult<ResendOtpResponse> {
            delay(DEMO_DELAY_MS)
            return mutex.withLock {
                val parcel =
                    parcelsById[id]
                        ?: return@withLock AppResult.Error(
                            AppError.ApiError(
                                httpStatus = HTTP_NOT_FOUND,
                                code = "PARCEL_NOT_FOUND",
                                message = "Parcel not found.",
                            ),
                        )
                val nowMs = System.currentTimeMillis()
                val lastSentMs = resendTimestampsMs[id]
                if (lastSentMs != null && nowMs - lastSentMs < DEMO_RESEND_COOLDOWN_MS) {
                    val waitSec = ((DEMO_RESEND_COOLDOWN_MS - (nowMs - lastSentMs)) / 1000L) + 1L
                    return@withLock AppResult.Error(
                        AppError.ApiError(
                            httpStatus = HTTP_TOO_MANY_REQUESTS,
                            code = "RATE_LIMITED",
                            message = "Please wait ${waitSec}s before resending the code.",
                        ),
                    )
                }
                resendTimestampsMs[id] = nowMs
                AppResult.Success(
                    ResendOtpResponse(
                        message = "Pickup code sent to receiver.",
                        parcelId = parcel.id,
                        recipientPhone = parcel.receiverPhone,
                    ),
                )
            }
        }

        private fun persistDemoImage(source: File): String {
            if (!source.exists()) {
                return ""
            }
            return runCatching {
                val demoDir = File(context.filesDir, "demo_uploads").apply { mkdirs() }
                val dest = File(demoDir, "demo_${UUID.randomUUID()}.jpg")
                source.copyTo(dest, overwrite = true)
                dest.toURI().toString()
            }.getOrDefault("")
        }

        private fun lockedError(): AppError.ApiError =
            AppError.ApiError(
                httpStatus = HTTP_TOO_MANY_REQUESTS,
                code = "PICKUP_LOCKED",
                message = "Too many failed attempts. Please wait before trying again.",
            )

        private fun sampleSmsLogs(parcel: ParcelResponse): List<SmsLogResponse> =
            buildList {
                add(
                    SmsLogResponse(
                        id = 1L,
                        recipientPhone = parcel.receiverPhone,
                        smsType = "DROP_OFF_RECEIVER",
                        status = "SENT",
                        retryCount = 0,
                        createdAt = parcel.createdAt,
                    ),
                )
                if (parcel.status == "DELIVERED") {
                    add(
                        SmsLogResponse(
                            id = 2L,
                            recipientPhone = parcel.senderPhone,
                            smsType = "PICK_UP_SENDER",
                            status = "SENT",
                            retryCount = 0,
                            createdAt = parcel.deliveredAt ?: parcel.updatedAt,
                        ),
                    )
                }
            }

        private fun seedFixtures(): List<ParcelResponse> =
            listOf(
                ParcelResponse(
                    id = "demo-parcel-1",
                    trackingCode = "PK-74291038",
                    title = "iPhone 15 Pro",
                    senderName = "Farrukh Rahimov",
                    senderPhone = "+992901234567",
                    receiverName = "Madina Saidova",
                    receiverPhone = "+992935551122",
                    imageUrl = "",
                    status = "HELD",
                    notes = "Fragile box — keep upright on top shelf.",
                    failedPickupAttempts = 0,
                    storageDays = 3,
                    dailyStorageFee = DEMO_DAILY_FEE,
                    totalStorageCost = 30.0,
                    currency = DEMO_CURRENCY,
                    createdAt = "2026-12-25T09:30:00Z",
                    updatedAt = "2026-12-28T09:30:00Z",
                    deliveredAt = null,
                ),
                ParcelResponse(
                    id = "demo-parcel-2",
                    trackingCode = "PK-88104512",
                    title = "MacBook Air",
                    senderName = "Rustam Nazarov",
                    senderPhone = "+992918884433",
                    receiverName = "Dilshod Sharifov",
                    receiverPhone = "+992987654321",
                    imageUrl = "",
                    status = "HELD",
                    notes = null,
                    failedPickupAttempts = 0,
                    storageDays = 1,
                    dailyStorageFee = DEMO_DAILY_FEE,
                    totalStorageCost = 10.0,
                    currency = DEMO_CURRENCY,
                    createdAt = "2026-12-27T14:15:00Z",
                    updatedAt = "2026-12-28T08:00:00Z",
                    deliveredAt = null,
                ),
                ParcelResponse(
                    id = "demo-parcel-3",
                    trackingCode = "PK-55019284",
                    title = "Winter jackets bag",
                    senderName = "Zarina Hakimova",
                    senderPhone = "+992927770099",
                    receiverName = "Bahrom Mirzoev",
                    receiverPhone = "+992904448877",
                    imageUrl = "",
                    status = "HELD",
                    notes = "Winter jackets bag (2 pieces).",
                    failedPickupAttempts = 0,
                    storageDays = 5,
                    dailyStorageFee = DEMO_DAILY_FEE,
                    totalStorageCost = 50.0,
                    currency = DEMO_CURRENCY,
                    createdAt = "2026-12-23T11:00:00Z",
                    updatedAt = "2026-12-28T10:00:00Z",
                    deliveredAt = null,
                ),
                ParcelResponse(
                    id = "demo-parcel-4",
                    trackingCode = "PK-31048291",
                    title = "Coffee grinder",
                    senderName = "Sohib Kurbonov",
                    senderPhone = "+992901112233",
                    receiverName = "Nilufar Odinaeva",
                    receiverPhone = "+992939990011",
                    imageUrl = "",
                    status = "DELIVERED",
                    notes = "Paid in cash.",
                    failedPickupAttempts = 0,
                    storageDays = 2,
                    dailyStorageFee = DEMO_DAILY_FEE,
                    totalStorageCost = 20.0,
                    currency = DEMO_CURRENCY,
                    createdAt = "2026-12-24T10:00:00Z",
                    updatedAt = "2026-12-26T16:45:00Z",
                    deliveredAt = "2026-12-26T16:45:00Z",
                ),
                ParcelResponse(
                    id = "demo-parcel-5",
                    trackingCode = "PK-62091847",
                    title = null,
                    senderName = "Aziz Boboev",
                    senderPhone = "+992917001234",
                    receiverName = "Shahlo Yusupova",
                    receiverPhone = "+992985009876",
                    imageUrl = "",
                    status = "DELIVERED",
                    notes = null,
                    failedPickupAttempts = 1,
                    storageDays = 4,
                    dailyStorageFee = DEMO_DAILY_FEE,
                    totalStorageCost = 40.0,
                    currency = DEMO_CURRENCY,
                    createdAt = "2026-12-21T08:20:00Z",
                    updatedAt = "2026-12-25T13:10:00Z",
                    deliveredAt = "2026-12-25T13:10:00Z",
                ),
            )
    }
