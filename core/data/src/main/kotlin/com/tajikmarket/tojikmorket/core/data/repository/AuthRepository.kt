package com.tajikmarket.tojikmorket.core.data.repository

import com.tajikmarket.tojikmorket.core.data.mapper.asExternalModel
import com.tajikmarket.tojikmorket.core.database.dao.ParcelDao
import com.tajikmarket.tojikmorket.core.datastore.SessionPreferencesDataSource
import com.tajikmarket.tojikmorket.core.model.AppResult
import com.tajikmarket.tojikmorket.core.model.KeeperProfile
import com.tajikmarket.tojikmorket.core.model.UserSession
import com.tajikmarket.tojikmorket.core.network.TojikMorketNetworkDataSource
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

interface AuthRepository {
    val userSessionFlow: Flow<UserSession>

    suspend fun login(
        phone: String,
        password: String,
    ): AppResult<KeeperProfile?>

    suspend fun refreshProfile(): AppResult<KeeperProfile>

    suspend fun logout()
}

@Singleton
internal class DefaultAuthRepository
    @Inject
    constructor(
        private val networkDataSource: TojikMorketNetworkDataSource,
        private val sessionPreferencesDataSource: SessionPreferencesDataSource,
        private val parcelDao: ParcelDao,
    ) : AuthRepository {
        override val userSessionFlow: Flow<UserSession> = sessionPreferencesDataSource.userSessionFlow

        override suspend fun login(
            phone: String,
            password: String,
        ): AppResult<KeeperProfile?> {
            val tokenResult = networkDataSource.login(phone = phone, password = password)
            return when (tokenResult) {
                is AppResult.Error -> {
                    tokenResult
                }

                is AppResult.Success -> {
                    sessionPreferencesDataSource.saveTokens(
                        accessToken = tokenResult.data.accessToken,
                        refreshToken = tokenResult.data.refreshToken,
                    )
                    val profile =
                        when (val meResult = networkDataSource.getMe()) {
                            is AppResult.Success -> {
                                val mapped = meResult.data.asExternalModel()
                                sessionPreferencesDataSource.saveKeeperProfile(mapped)
                                mapped
                            }

                            is AppResult.Error -> {
                                null
                            }
                        }
                    AppResult.Success(profile)
                }
            }
        }

        override suspend fun refreshProfile(): AppResult<KeeperProfile> =
            when (val result = networkDataSource.getMe()) {
                is AppResult.Success -> {
                    val profile = result.data.asExternalModel()
                    sessionPreferencesDataSource.saveKeeperProfile(profile)
                    AppResult.Success(profile)
                }

                is AppResult.Error -> {
                    result
                }
            }

        override suspend fun logout() {
            sessionPreferencesDataSource.clearAuthSession()
            parcelDao.deleteAll()
        }
    }
