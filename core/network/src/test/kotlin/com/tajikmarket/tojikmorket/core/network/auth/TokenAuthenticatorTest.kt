package com.tajikmarket.tojikmorket.core.network.auth

import com.tajikmarket.tojikmorket.core.datastore.SessionPreferencesDataSource
import com.tajikmarket.tojikmorket.core.model.AppError
import com.tajikmarket.tojikmorket.core.model.AppLanguage
import com.tajikmarket.tojikmorket.core.model.AppResult
import com.tajikmarket.tojikmorket.core.model.AuthTokens
import com.tajikmarket.tojikmorket.core.model.KeeperProfile
import com.tajikmarket.tojikmorket.core.model.ThemeMode
import com.tajikmarket.tojikmorket.core.model.UserSession
import com.tajikmarket.tojikmorket.core.network.SessionInvalidator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class TokenAuthenticatorTest {
    @Test
    fun refreshesTokenOnceAndRetriesWithNewBearerToken() {
        val sessionStore = InMemorySessionStore(accessToken = "expired-token", refreshToken = "valid-refresh")
        val refresher =
            FakeTokenRefresher(
                AppResult.Success(
                    AuthTokens(
                        accessToken = "new-access",
                        refreshToken = "new-refresh",
                        tokenType = "Bearer",
                        expiresInSeconds = 3600L,
                    ),
                ),
            )
        val invalidator = FakeSessionInvalidator()
        val authenticator = TokenAuthenticator(sessionStore, refresher, invalidator)

        val response = buildUnauthorizedResponse("http://10.0.2.2:8080/api/v1/parcels", "expired-token")
        val retried = authenticator.authenticate(null, response)

        assertNotNull(retried)
        assertEquals("Bearer new-access", retried?.header("Authorization"))
        assertEquals("new-access", sessionStore.accessToken)
        assertEquals("new-refresh", sessionStore.refreshToken)
        assertEquals(1, refresher.callCount)
        assertEquals(0, invalidator.expiredCount)
    }

    @Test
    fun skipsRefreshWhenAnotherRequestAlreadyRotatedAccessToken() {
        val sessionStore = InMemorySessionStore(accessToken = "fresh-token", refreshToken = "valid-refresh")
        val refresher = FakeTokenRefresher(AppResult.Error(AppError.Unauthorized("Should not be called")))
        val invalidator = FakeSessionInvalidator()
        val authenticator = TokenAuthenticator(sessionStore, refresher, invalidator)

        val response = buildUnauthorizedResponse("http://10.0.2.2:8080/api/v1/parcels", "stale-token")
        val retried = authenticator.authenticate(null, response)

        assertNotNull(retried)
        assertEquals("Bearer fresh-token", retried?.header("Authorization"))
        assertEquals(0, refresher.callCount)
        assertEquals(0, invalidator.expiredCount)
    }

    @Test
    fun invalidatesSessionWhenRefreshFails() {
        val sessionStore = InMemorySessionStore(accessToken = "expired-token", refreshToken = "bad-refresh")
        val refresher =
            FakeTokenRefresher(
                AppResult.Error(AppError.ApiError(401, "INVALID_REFRESH", "Expired")),
            )
        val invalidator = FakeSessionInvalidator()
        val authenticator = TokenAuthenticator(sessionStore, refresher, invalidator)

        val response = buildUnauthorizedResponse("http://10.0.2.2:8080/api/v1/parcels", "expired-token")
        val retried = authenticator.authenticate(null, response)

        assertNull(retried)
        assertEquals(1, refresher.callCount)
        assertEquals(1, invalidator.expiredCount)
    }

    @Test
    fun stopsRetryingAfterPriorResponseLimit() {
        val sessionStore = InMemorySessionStore(accessToken = "expired-token", refreshToken = "valid-refresh")
        val refresher =
            FakeTokenRefresher(
                AppResult.Success(AuthTokens("new", "new-r", "Bearer", 3600L)),
            )
        val invalidator = FakeSessionInvalidator()
        val authenticator = TokenAuthenticator(sessionStore, refresher, invalidator)

        val prior = buildUnauthorizedResponse("http://10.0.2.2:8080/api/v1/parcels", "expired-token")
        val response = prior.newBuilder().priorResponse(prior).build()
        val retried = authenticator.authenticate(null, response)

        assertNull(retried)
        assertEquals(0, refresher.callCount)
    }

    @Test
    fun ignoresLoginEndpoint() {
        val sessionStore = InMemorySessionStore(accessToken = null, refreshToken = null)
        val refresher = FakeTokenRefresher(AppResult.Error(AppError.Unauthorized("unused")))
        val invalidator = FakeSessionInvalidator()
        val authenticator = TokenAuthenticator(sessionStore, refresher, invalidator)

        val response = buildUnauthorizedResponse("http://10.0.2.2:8080/api/v1/auth/login", null)
        assertNull(authenticator.authenticate(null, response))
        assertEquals(0, invalidator.expiredCount)
    }

    private fun buildUnauthorizedResponse(
        url: String,
        bearerToken: String?,
    ): Response {
        val reqBuilder = Request.Builder().url(url)
        if (bearerToken != null) {
            reqBuilder.header("Authorization", "Bearer $bearerToken")
        }
        return Response
            .Builder()
            .request(reqBuilder.build())
            .protocol(Protocol.HTTP_1_1)
            .code(401)
            .message("Unauthorized")
            .build()
    }
}

private class FakeTokenRefresher(
    private val result: AppResult<AuthTokens>,
) : TokenRefresher {
    var callCount: Int = 0

    override suspend fun refresh(refreshToken: String): AppResult<AuthTokens> {
        callCount++
        return result
    }
}

private class FakeSessionInvalidator : SessionInvalidator {
    var expiredCount: Int = 0

    override suspend fun onSessionExpired() {
        expiredCount++
    }
}

private class InMemorySessionStore(
    var accessToken: String?,
    var refreshToken: String?,
) : SessionPreferencesDataSource {
    private val session =
        MutableStateFlow(
            UserSession(
                isAuthenticated = !accessToken.isNullOrBlank(),
                keeperProfile = null,
                themeMode = ThemeMode.SYSTEM,
                cachedDailyStorageFee = null,
                cachedCurrency = null,
            ),
        )
    private val theme = MutableStateFlow(ThemeMode.SYSTEM)
    private val language = MutableStateFlow(AppLanguage.TAJIK)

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

    override suspend fun saveKeeperProfile(profile: KeeperProfile) = Unit

    override suspend fun saveDailyRate(
        dailyStorageFee: Double,
        currency: String,
    ) = Unit

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        theme.value = themeMode
    }

    override suspend fun setAppLanguage(language: AppLanguage) {
        this.language.value = language
    }

    override suspend fun clearAuthSession() {
        accessToken = null
        refreshToken = null
    }
}
