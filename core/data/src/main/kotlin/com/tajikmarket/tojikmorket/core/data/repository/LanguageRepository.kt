package com.tajikmarket.tojikmorket.core.data.repository

import com.tajikmarket.tojikmorket.core.datastore.SessionPreferencesDataSource
import com.tajikmarket.tojikmorket.core.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

interface LanguageRepository {
    val appLanguageFlow: Flow<AppLanguage>

    suspend fun setAppLanguage(language: AppLanguage)
}

@Singleton
internal class DefaultLanguageRepository
    @Inject
    constructor(
        private val sessionPreferencesDataSource: SessionPreferencesDataSource,
    ) : LanguageRepository {
        override val appLanguageFlow: Flow<AppLanguage> = sessionPreferencesDataSource.appLanguageFlow

        override suspend fun setAppLanguage(language: AppLanguage) {
            sessionPreferencesDataSource.setAppLanguage(language)
        }
    }
