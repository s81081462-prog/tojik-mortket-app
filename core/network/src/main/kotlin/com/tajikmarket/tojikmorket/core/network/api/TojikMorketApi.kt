package com.tajikmarket.tojikmorket.core.network.api

import com.tajikmarket.tojikmorket.core.network.model.AuthTokenResponse
import com.tajikmarket.tojikmorket.core.network.model.DeliverParcelRequest
import com.tajikmarket.tojikmorket.core.network.model.KeeperProfileResponse
import com.tajikmarket.tojikmorket.core.network.model.LoginRequest
import com.tajikmarket.tojikmorket.core.network.model.PaginatedParcelsResponse
import com.tajikmarket.tojikmorket.core.network.model.ParcelDetailResponse
import com.tajikmarket.tojikmorket.core.network.model.ParcelResponse
import com.tajikmarket.tojikmorket.core.network.model.ParcelStatsResponse
import com.tajikmarket.tojikmorket.core.network.model.RefreshRequest
import com.tajikmarket.tojikmorket.core.network.model.ResendOtpResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface AuthRefreshApi {
    @POST("api/v1/auth/refresh")
    suspend fun refresh(
        @Body request: RefreshRequest,
    ): Response<AuthTokenResponse>
}

interface TojikMorketApi {
    @POST("api/v1/auth/login")
    suspend fun login(
        @Body request: LoginRequest,
    ): Response<AuthTokenResponse>

    @POST("api/v1/auth/refresh")
    suspend fun refresh(
        @Body request: RefreshRequest,
    ): Response<AuthTokenResponse>

    @GET("api/v1/auth/me")
    suspend fun getMe(): Response<KeeperProfileResponse>

    @GET("api/v1/parcels")
    suspend fun getParcels(
        @Query("status") status: String,
        @Query("q") query: String? = null,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 20,
    ): Response<PaginatedParcelsResponse>

    @GET("api/v1/parcels/stats")
    suspend fun getParcelStats(): Response<ParcelStatsResponse>

    @GET("api/v1/parcels/{id}")
    suspend fun getParcelDetail(
        @Path("id") id: String,
    ): Response<ParcelDetailResponse>

    @Multipart
    @POST("api/v1/parcels")
    suspend fun createParcel(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Part("title") title: RequestBody?,
        @Part("senderName") senderName: RequestBody,
        @Part("senderPhone") senderPhone: RequestBody,
        @Part("receiverName") receiverName: RequestBody,
        @Part("receiverPhone") receiverPhone: RequestBody,
        @Part("notes") notes: RequestBody?,
        @Part image: MultipartBody.Part,
    ): Response<ParcelResponse>

    @POST("api/v1/parcels/{id}/deliver")
    suspend fun deliverParcel(
        @Path("id") id: String,
        @Body request: DeliverParcelRequest,
    ): Response<ParcelDetailResponse>

    @POST("api/v1/parcels/{id}/resend-otp")
    suspend fun resendOtp(
        @Path("id") id: String,
    ): Response<ResendOtpResponse>
}
