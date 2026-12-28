package com.tajikmarket.tojikmorket.core.network.auth

import com.tajikmarket.tojikmorket.core.datastore.SessionPreferencesDataSource
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class AuthInterceptor
    @Inject
    constructor(
        private val sessionPreferencesDataSource: SessionPreferencesDataSource,
    ) : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val request = chain.request()
            val path = request.url.encodedPath
            val token =
                if (isPublicAuthPath(path)) {
                    null
                } else {
                    runBlocking { sessionPreferencesDataSource.getAccessToken() }
                }
            val outgoingRequest =
                if (token.isNullOrBlank()) {
                    request
                } else {
                    request
                        .newBuilder()
                        .header(AUTHORIZATION_HEADER, "$BEARER_PREFIX$token")
                        .build()
                }
            return chain.proceed(outgoingRequest)
        }

        internal companion object {
            const val AUTHORIZATION_HEADER = "Authorization"
            const val BEARER_PREFIX = "Bearer "
            private val PUBLIC_AUTH_PATHS =
                setOf(
                    "/api/v1/auth/login",
                    "/api/v1/auth/refresh",
                    "/api/v1/auth/send-otp",
                    "/api/v1/auth/verify-otp",
                )

            fun isPublicAuthPath(encodedPath: String): Boolean = PUBLIC_AUTH_PATHS.any { encodedPath.endsWith(it) }
        }
    }
