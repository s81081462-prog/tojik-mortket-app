package com.tajikmarket.tojikmorket.core.datastore

import com.tajikmarket.tojikmorket.core.model.AppLanguage
import com.tajikmarket.tojikmorket.core.model.KeeperProfile
import com.tajikmarket.tojikmorket.core.model.ThemeMode
import com.tajikmarket.tojikmorket.core.model.UserSession
import kotlinx.coroutines.flow.Flow

interface SessionPreferencesDataSource {
    val userSessionFlow: Flow<UserSession>
    val themeModeFlow: Flow<ThemeMode>
    val appLanguageFlow: Flow<AppLanguage>

    suspend fun getAccessToken(): String?

    suspend fun getRefreshToken(): String?

    suspend fun saveTokens(
        accessToken: String,
        refreshToken: String,
    )

    suspend fun saveKeeperProfile(profile: KeeperProfile)

    suspend fun saveDailyRate(
        dailyStorageFee: Double,
        currency: String,
    )

    suspend fun setThemeMode(themeMode: ThemeMode)

    suspend fun setAppLanguage(language: AppLanguage)

    suspend fun clearAuthSession()
}
