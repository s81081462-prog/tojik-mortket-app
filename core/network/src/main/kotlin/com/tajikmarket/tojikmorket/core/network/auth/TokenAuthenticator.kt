package com.tajikmarket.tojikmorket.core.network.auth

import com.tajikmarket.tojikmorket.core.datastore.SessionPreferencesDataSource
import com.tajikmarket.tojikmorket.core.model.AppResult
import com.tajikmarket.tojikmorket.core.network.SessionInvalidator
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Singleton

private const val MAX_RETRY_COUNT = 2

@Singleton
internal class TokenAuthenticator
    @Inject
    constructor(
        private val sessionPreferencesDataSource: SessionPreferencesDataSource,
        private val tokenRefresher: TokenRefresher,
        private val sessionInvalidator: SessionInvalidator,
    ) : Authenticator {
        private val refreshMutex = Mutex()

        override fun authenticate(
            route: Route?,
            response: Response,
        ): Request? {
            val shouldSkip =
                AuthInterceptor.isPublicAuthPath(response.request.url.encodedPath) ||
                    priorResponseCount(response) >= MAX_RETRY_COUNT
            if (shouldSkip) {
                return null
            }

            return runBlocking {
                refreshMutex.withLock {
                    authenticateLocked(response.request)
                }
            }
        }

        private suspend fun authenticateLocked(request: Request): Request? {
            val requestToken =
                request
                    .header(AuthInterceptor.AUTHORIZATION_HEADER)
                    ?.removePrefix(AuthInterceptor.BEARER_PREFIX)
            val currentAccessToken = sessionPreferencesDataSource.getAccessToken()

            // Another concurrent request already refreshed the token; retry immediately.
            return if (!currentAccessToken.isNullOrBlank() && currentAccessToken != requestToken) {
                request.withBearerToken(currentAccessToken)
            } else {
                refreshAndBuildRequest(request)
            }
        }

        private suspend fun refreshAndBuildRequest(request: Request): Request? {
            val refreshToken = sessionPreferencesDataSource.getRefreshToken()
            val result = refreshToken?.takeIf { it.isNotBlank() }?.let { tokenRefresher.refresh(it) }
            return when (result) {
                is AppResult.Success -> {
                    val tokens = result.data
                    sessionPreferencesDataSource.saveTokens(
                        accessToken = tokens.accessToken,
                        refreshToken = tokens.refreshToken,
                    )
                    request.withBearerToken(tokens.accessToken)
                }

                is AppResult.Error, null -> {
                    sessionInvalidator.onSessionExpired()
                    null
                }
            }
        }

        private fun Request.withBearerToken(token: String): Request =
            newBuilder()
                .header(
                    AuthInterceptor.AUTHORIZATION_HEADER,
                    "${AuthInterceptor.BEARER_PREFIX}$token",
                ).build()

        private fun priorResponseCount(response: Response): Int {
            var count = 1
            var prior = response.priorResponse
            while (prior != null) {
                count++
                prior = prior.priorResponse
            }
            return count
        }
    }
