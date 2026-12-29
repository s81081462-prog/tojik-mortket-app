package com.tajikmarket.tojikmorket.core.network

import com.tajikmarket.tojikmorket.core.model.AppResult
import com.tajikmarket.tojikmorket.core.network.api.TojikMorketApi
import com.tajikmarket.tojikmorket.core.network.model.AuthTokenResponse
import com.tajikmarket.tojikmorket.core.network.model.DeliverParcelRequest
import com.tajikmarket.tojikmorket.core.network.model.KeeperProfileResponse
import com.tajikmarket.tojikmorket.core.network.model.LoginRequest
import com.tajikmarket.tojikmorket.core.network.model.PaginatedParcelsResponse
import com.tajikmarket.tojikmorket.core.network.model.ParcelDetailResponse
import com.tajikmarket.tojikmorket.core.network.model.ParcelResponse
import com.tajikmarket.tojikmorket.core.network.model.ParcelStatsResponse
import com.tajikmarket.tojikmorket.core.network.model.ResendOtpResponse
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response
import java.io.File
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val TEXT_PLAIN = "text/plain".toMediaType()
private val IMAGE_JPEG = "image/jpeg".toMediaType()

@Singleton
internal class RetrofitNetworkDataSource
    @Inject
    constructor(
        private val api: TojikMorketApi,
        private val apiErrorParser: ApiErrorParser,
    ) : TojikMorketNetworkDataSource {
        override suspend fun login(
            phone: String,
            password: String,
        ): AppResult<AuthTokenResponse> = safeCall { api.login(LoginRequest(phone = phone, password = password)) }

        override suspend fun getMe(): AppResult<KeeperProfileResponse> = safeCall { api.getMe() }

        override suspend fun getParcels(
            status: String,
            query: String?,
            page: Int,
            size: Int,
        ): AppResult<PaginatedParcelsResponse> =
            safeCall {
                api.getParcels(status = status, query = query, page = page, size = size)
            }.let { result ->
                when (result) {
                    is AppResult.Success -> {
                        AppResult.Success(
                            result.data.copy(
                                items = result.data.items.map { it.withNormalizedImageUrl() },
                            ),
                        )
                    }

                    is AppResult.Error -> {
                        result
                    }
                }
            }

        override suspend fun getParcelStats(): AppResult<ParcelStatsResponse> = safeCall { api.getParcelStats() }

        override suspend fun getParcelDetail(id: String): AppResult<ParcelDetailResponse> =
            safeCall { api.getParcelDetail(id) }.let { result ->
                when (result) {
                    is AppResult.Success -> {
                        AppResult.Success(
                            result.data.copy(parcel = result.data.parcel.withNormalizedImageUrl()),
                        )
                    }

                    is AppResult.Error -> {
                        result
                    }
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
            val imagePart =
                MultipartBody.Part.createFormData(
                    name = "image",
                    filename = imageFile.name,
                    body = imageFile.asRequestBody(IMAGE_JPEG),
                )
            return safeCall {
                api.createParcel(
                    idempotencyKey = idempotencyKey,
                    title = title?.takeIf { it.isNotBlank() }?.toTextBody(),
                    senderName = senderName.toTextBody(),
                    senderPhone = senderPhone.toTextBody(),
                    receiverName = receiverName.toTextBody(),
                    receiverPhone = receiverPhone.toTextBody(),
                    notes = notes?.takeIf { it.isNotBlank() }?.toTextBody(),
                    image = imagePart,
                )
            }.let { result ->
                when (result) {
                    is AppResult.Success -> AppResult.Success(result.data.withNormalizedImageUrl())
                    is AppResult.Error -> result
                }
            }
        }

        override suspend fun deliverParcel(
            id: String,
            pickupCode: String,
        ): AppResult<ParcelDetailResponse> =
            safeCall {
                api.deliverParcel(id = id, request = DeliverParcelRequest(pickupCode = pickupCode))
            }.let { result ->
                when (result) {
                    is AppResult.Success -> {
                        AppResult.Success(
                            result.data.copy(parcel = result.data.parcel.withNormalizedImageUrl()),
                        )
                    }

                    is AppResult.Error -> {
                        result
                    }
                }
            }

        override suspend fun resendOtp(id: String): AppResult<ResendOtpResponse> = safeCall { api.resendOtp(id) }

        private suspend fun <T> safeCall(block: suspend () -> Response<T>): AppResult<T> =
            try {
                val response = block()
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    AppResult.Success(body)
                } else {
                    AppResult.Error(apiErrorParser.parseHttpError(response))
                }
            } catch (exception: IOException) {
                AppResult.Error(apiErrorParser.parseThrowable(exception))
            }

        private fun String.toTextBody(): RequestBody = toRequestBody(TEXT_PLAIN)

        private fun ParcelResponse.withNormalizedImageUrl(): ParcelResponse =
            copy(imageUrl = ImageUrlNormalizer.normalize(imageUrl))
    }
