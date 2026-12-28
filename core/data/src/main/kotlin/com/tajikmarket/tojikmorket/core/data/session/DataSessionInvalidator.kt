package com.tajikmarket.tojikmorket.core.data.session

import com.tajikmarket.tojikmorket.core.database.dao.ParcelDao
import com.tajikmarket.tojikmorket.core.datastore.SessionPreferencesDataSource
import com.tajikmarket.tojikmorket.core.network.SessionInvalidator
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class DataSessionInvalidator
    @Inject
    constructor(
        private val sessionPreferencesDataSource: SessionPreferencesDataSource,
        private val parcelDao: ParcelDao,
    ) : SessionInvalidator {
        override suspend fun onSessionExpired() {
            sessionPreferencesDataSource.clearAuthSession()
            parcelDao.deleteAll()
        }
    }
