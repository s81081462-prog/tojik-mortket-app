package com.tajikmarket.tojikmorket.core.testing

import com.tajikmarket.tojikmorket.core.data.repository.AuthRepository
import com.tajikmarket.tojikmorket.core.model.AppError
import com.tajikmarket.tojikmorket.core.model.AppResult
import com.tajikmarket.tojikmorket.core.model.KeeperProfile
import com.tajikmarket.tojikmorket.core.model.ThemeMode
import com.tajikmarket.tojikmorket.core.model.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakeAuthRepository(
    initialSession: UserSession =
        UserSession(
            isAuthenticated = false,
            keeperProfile = null,
            themeMode = ThemeMode.SYSTEM,
            cachedDailyStorageFee = null,
            cachedCurrency = null,
        ),
) : AuthRepository {
    private val sessionState = MutableStateFlow(initialSession)
    override val userSessionFlow: Flow<UserSession> = sessionState

    var loginResult: AppResult<KeeperProfile?> = AppResult.Success(TestFixtures.sampleKeeperProfile)
    var refreshProfileResult: AppResult<KeeperProfile> = AppResult.Success(TestFixtures.sampleKeeperProfile)
    var refreshProfileCallCount: Int = 0
    var logoutCallCount: Int = 0
    var lastLoginPhone: String? = null
    var lastLoginPassword: String? = null

    fun setSession(session: UserSession) {
        sessionState.value = session
    }

    override suspend fun login(
        phone: String,
        password: String,
    ): AppResult<KeeperProfile?> {
        lastLoginPhone = phone
        lastLoginPassword = password
        val result = loginResult
        if (result is AppResult.Success) {
            sessionState.update {
                it.copy(
                    isAuthenticated = true,
                    keeperProfile = result.data,
                )
            }
        }
        return result
    }

    override suspend fun refreshProfile(): AppResult<KeeperProfile> {
        refreshProfileCallCount++
        val result = refreshProfileResult
        if (result is AppResult.Success) {
            sessionState.update { it.copy(keeperProfile = result.data) }
        }
        return result
    }

    override suspend fun logout() {
        logoutCallCount++
        sessionState.update {
            it.copy(
                isAuthenticated = false,
                keeperProfile = null,
                cachedDailyStorageFee = null,
                cachedCurrency = null,
            )
        }
    }

    companion object {
        fun invalidCredentialsError(): AppResult.Error =
            AppResult.Error(
                AppError.ApiError(
                    httpStatus = 401,
                    code = "INVALID_CREDENTIALS",
                    message = "Invalid phone number or password.",
                ),
            )
    }
}
