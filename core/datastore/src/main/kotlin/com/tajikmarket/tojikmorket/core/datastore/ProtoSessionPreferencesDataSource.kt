package com.tajikmarket.tojikmorket.core.datastore

import androidx.datastore.core.DataStore
import com.google.protobuf.ByteString
import com.tajikmarket.tojikmorket.core.datastore.proto.AppLanguageProto
import com.tajikmarket.tojikmorket.core.datastore.proto.ThemeModeProto
import com.tajikmarket.tojikmorket.core.datastore.proto.UserSessionPreferences
import com.tajikmarket.tojikmorket.core.model.AppLanguage
import com.tajikmarket.tojikmorket.core.model.KeeperProfile
import com.tajikmarket.tojikmorket.core.model.ThemeMode
import com.tajikmarket.tojikmorket.core.model.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class ProtoSessionPreferencesDataSource
    @Inject
    constructor(
        private val dataStore: DataStore<UserSessionPreferences>,
        private val tokenCryptoManager: TokenCryptoManager,
    ) : SessionPreferencesDataSource {
        override val userSessionFlow: Flow<UserSession> =
            dataStore.data
                .map { prefs -> prefs.asExternalModel() }
                .distinctUntilChanged()

        override val themeModeFlow: Flow<ThemeMode> =
            dataStore.data
                .map { prefs -> prefs.themeMode.asExternalModel() }
                .distinctUntilChanged()

        override val appLanguageFlow: Flow<AppLanguage> =
            dataStore.data
                .map { prefs -> prefs.appLanguage.asExternalModel() }
                .distinctUntilChanged()

        override suspend fun getAccessToken(): String? {
            val bytes =
                dataStore.data
                    .first()
                    .encryptedAccessToken
                    .toByteArray()
            return tokenCryptoManager.decrypt(bytes).ifBlank { null }
        }

        override suspend fun getRefreshToken(): String? {
            val bytes =
                dataStore.data
                    .first()
                    .encryptedRefreshToken
                    .toByteArray()
            return tokenCryptoManager.decrypt(bytes).ifBlank { null }
        }

        override suspend fun saveTokens(
            accessToken: String,
            refreshToken: String,
        ) {
            val encryptedAccess = ByteString.copyFrom(tokenCryptoManager.encrypt(accessToken))
            val encryptedRefresh = ByteString.copyFrom(tokenCryptoManager.encrypt(refreshToken))
            dataStore.updateData { current ->
                current
                    .toBuilder()
                    .setEncryptedAccessToken(encryptedAccess)
                    .setEncryptedRefreshToken(encryptedRefresh)
                    .build()
            }
        }

        override suspend fun saveKeeperProfile(profile: KeeperProfile) {
            dataStore.updateData { current ->
                current
                    .toBuilder()
                    .setKeeperId(profile.id)
                    .setKeeperFullName(profile.fullName)
                    .setKeeperShopName(profile.shopName)
                    .setKeeperPhone(profile.phone)
                    .setKeeperAddress(profile.address)
                    .setKeeperIsActive(profile.isActive)
                    .setKeeperCreatedAt(profile.createdAt)
                    .build()
            }
        }

        override suspend fun saveDailyRate(
            dailyStorageFee: Double,
            currency: String,
        ) {
            dataStore.updateData { current ->
                current
                    .toBuilder()
                    .setCachedDailyStorageFee(dailyStorageFee)
                    .setCachedCurrency(currency)
                    .setHasCachedDailyRate(true)
                    .build()
            }
        }

        override suspend fun setThemeMode(themeMode: ThemeMode) {
            dataStore.updateData { current ->
                current
                    .toBuilder()
                    .setThemeMode(themeMode.asProto())
                    .build()
            }
        }

        override suspend fun setAppLanguage(language: AppLanguage) {
            dataStore.updateData { current ->
                current
                    .toBuilder()
                    .setAppLanguage(language.asProto())
                    .build()
            }
        }

        override suspend fun clearAuthSession() {
            dataStore.updateData { current ->
                current
                    .toBuilder()
                    .clearEncryptedAccessToken()
                    .clearEncryptedRefreshToken()
                    .clearKeeperId()
                    .clearKeeperFullName()
                    .clearKeeperShopName()
                    .clearKeeperPhone()
                    .clearKeeperAddress()
                    .clearKeeperIsActive()
                    .clearKeeperCreatedAt()
                    .clearCachedDailyStorageFee()
                    .clearCachedCurrency()
                    .clearHasCachedDailyRate()
                    .build()
            }
        }

        private fun UserSessionPreferences.asExternalModel(): UserSession {
            val accessToken = tokenCryptoManager.decrypt(encryptedAccessToken.toByteArray())
            val profile =
                if (keeperId.isNotBlank()) {
                    KeeperProfile(
                        id = keeperId,
                        fullName = keeperFullName,
                        shopName = keeperShopName,
                        phone = keeperPhone,
                        address = keeperAddress,
                        isActive = keeperIsActive,
                        createdAt = keeperCreatedAt,
                    )
                } else {
                    null
                }
            return UserSession(
                isAuthenticated = accessToken.isNotBlank(),
                keeperProfile = profile,
                themeMode = themeMode.asExternalModel(),
                cachedDailyStorageFee = if (hasCachedDailyRate) cachedDailyStorageFee else null,
                cachedCurrency = if (hasCachedDailyRate && cachedCurrency.isNotBlank()) cachedCurrency else null,
                appLanguage = appLanguage.asExternalModel(),
            )
        }
    }

private fun ThemeModeProto.asExternalModel(): ThemeMode =
    when (this) {
        ThemeModeProto.THEME_MODE_LIGHT -> ThemeMode.LIGHT
        ThemeModeProto.THEME_MODE_DARK -> ThemeMode.DARK
        ThemeModeProto.THEME_MODE_SYSTEM, ThemeModeProto.UNRECOGNIZED -> ThemeMode.SYSTEM
    }

private fun ThemeMode.asProto(): ThemeModeProto =
    when (this) {
        ThemeMode.SYSTEM -> ThemeModeProto.THEME_MODE_SYSTEM
        ThemeMode.LIGHT -> ThemeModeProto.THEME_MODE_LIGHT
        ThemeMode.DARK -> ThemeModeProto.THEME_MODE_DARK
    }

private fun AppLanguageProto.asExternalModel(): AppLanguage =
    when (this) {
        AppLanguageProto.APP_LANGUAGE_ENGLISH -> AppLanguage.ENGLISH
        AppLanguageProto.APP_LANGUAGE_TAJIK, AppLanguageProto.UNRECOGNIZED -> AppLanguage.TAJIK
    }

private fun AppLanguage.asProto(): AppLanguageProto =
    when (this) {
        AppLanguage.TAJIK -> AppLanguageProto.APP_LANGUAGE_TAJIK
        AppLanguage.ENGLISH -> AppLanguageProto.APP_LANGUAGE_ENGLISH
    }
