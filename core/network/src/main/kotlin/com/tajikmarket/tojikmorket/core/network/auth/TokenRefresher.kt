package com.tajikmarket.tojikmorket.core.network.auth

import com.tajikmarket.tojikmorket.core.model.AppResult
import com.tajikmarket.tojikmorket.core.model.AuthTokens
import com.tajikmarket.tojikmorket.core.network.ApiErrorParser
import com.tajikmarket.tojikmorket.core.network.api.AuthRefreshApi
import com.tajikmarket.tojikmorket.core.network.model.RefreshRequest
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

interface TokenRefresher {
    suspend fun refresh(refreshToken: String): AppResult<AuthTokens>
}

@Singleton
internal class RetrofitTokenRefresher
    @Inject
    constructor(
        private val authRefreshApi: AuthRefreshApi,
        private val apiErrorParser: ApiErrorParser,
    ) : TokenRefresher {
        override suspend fun refresh(refreshToken: String): AppResult<AuthTokens> =
            try {
                val response = authRefreshApi.refresh(RefreshRequest(refreshToken = refreshToken))
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    AppResult.Success(
                        AuthTokens(
                            accessToken = body.accessToken,
                            refreshToken = body.refreshToken,
                            tokenType = body.tokenType,
                            expiresInSeconds = body.expiresInSeconds,
                        ),
                    )
                } else {
                    AppResult.Error(apiErrorParser.parseHttpError(response))
                }
            } catch (exception: IOException) {
                AppResult.Error(apiErrorParser.parseThrowable(exception))
            }
    }
