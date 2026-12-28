package com.tajikmarket.tojikmorket.core.data.repository

import com.tajikmarket.tojikmorket.core.datastore.SessionPreferencesDataSource
import com.tajikmarket.tojikmorket.core.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

interface ThemeRepository {
    val themeModeFlow: Flow<ThemeMode>

    suspend fun setThemeMode(themeMode: ThemeMode)
}

@Singleton
internal class DefaultThemeRepository
    @Inject
    constructor(
        private val sessionPreferencesDataSource: SessionPreferencesDataSource,
    ) : ThemeRepository {
        override val themeModeFlow: Flow<ThemeMode> = sessionPreferencesDataSource.themeModeFlow

        override suspend fun setThemeMode(themeMode: ThemeMode) {
            sessionPreferencesDataSource.setThemeMode(themeMode)
        }
    }
