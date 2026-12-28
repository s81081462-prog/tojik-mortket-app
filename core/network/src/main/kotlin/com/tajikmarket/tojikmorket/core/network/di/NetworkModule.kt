package com.tajikmarket.tojikmorket.core.network.di

import com.tajikmarket.tojikmorket.core.network.BuildConfig
import com.tajikmarket.tojikmorket.core.network.api.AuthRefreshApi
import com.tajikmarket.tojikmorket.core.network.api.TojikMorketApi
import com.tajikmarket.tojikmorket.core.network.auth.AuthInterceptor
import com.tajikmarket.tojikmorket.core.network.auth.RetrofitTokenRefresher
import com.tajikmarket.tojikmorket.core.network.auth.TokenAuthenticator
import com.tajikmarket.tojikmorket.core.network.auth.TokenRefresher
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Qualifier
import javax.inject.Singleton

private const val TIMEOUT_SECONDS = 30L
private val JSON_MEDIA_TYPE = "application/json".toMediaType()

@Qualifier
@Retention(AnnotationRetention.RUNTIME)
internal annotation class RefreshOkHttpClient

@Module
@InstallIn(SingletonComponent::class)
internal object NetworkModule {
    @Provides
    @Singleton
    fun providesJson(): Json =
        Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
            explicitNulls = false
        }

    @Provides
    @Singleton
    @RefreshOkHttpClient
    fun providesRefreshOkHttpClient(): OkHttpClient =
        OkHttpClient
            .Builder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .apply {
                if (BuildConfig.DEBUG) {
                    addInterceptor(
                        HttpLoggingInterceptor().apply {
                            level = HttpLoggingInterceptor.Level.BASIC
                        },
                    )
                }
            }.build()

    @Provides
    @Singleton
    fun providesAuthRefreshApi(
        json: Json,
        @RefreshOkHttpClient okHttpClient: OkHttpClient,
    ): AuthRefreshApi =
        Retrofit
            .Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(JSON_MEDIA_TYPE))
            .build()
            .create(AuthRefreshApi::class.java)

    @Provides
    @Singleton
    fun providesOkHttpClient(
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator,
    ): OkHttpClient =
        OkHttpClient
            .Builder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .addInterceptor(authInterceptor)
            .authenticator(tokenAuthenticator)
            .apply {
                if (BuildConfig.DEBUG) {
                    addInterceptor(
                        HttpLoggingInterceptor().apply {
                            level = HttpLoggingInterceptor.Level.BASIC
                        },
                    )
                }
            }.build()

    @Provides
    @Singleton
    fun providesTojikMorketApi(
        json: Json,
        okHttpClient: OkHttpClient,
    ): TojikMorketApi =
        Retrofit
            .Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(JSON_MEDIA_TYPE))
            .build()
            .create(TojikMorketApi::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
internal abstract class NetworkAuthBindingsModule {
    @Binds
    @Singleton
    abstract fun bindTokenRefresher(impl: RetrofitTokenRefresher): TokenRefresher
}
