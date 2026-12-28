package com.tajikmarket.tojikmorket.core.data.di

import com.tajikmarket.tojikmorket.core.data.repository.AuthRepository
import com.tajikmarket.tojikmorket.core.data.repository.DefaultAuthRepository
import com.tajikmarket.tojikmorket.core.data.repository.DefaultLanguageRepository
import com.tajikmarket.tojikmorket.core.data.repository.DefaultThemeRepository
import com.tajikmarket.tojikmorket.core.data.repository.LanguageRepository
import com.tajikmarket.tojikmorket.core.data.repository.OfflineFirstParcelRepository
import com.tajikmarket.tojikmorket.core.data.repository.ParcelRepository
import com.tajikmarket.tojikmorket.core.data.repository.ThemeRepository
import com.tajikmarket.tojikmorket.core.data.session.DataSessionInvalidator
import com.tajikmarket.tojikmorket.core.data.util.ConnectivityManagerNetworkMonitor
import com.tajikmarket.tojikmorket.core.data.util.NetworkMonitor
import com.tajikmarket.tojikmorket.core.network.SessionInvalidator
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DataModule {
    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: DefaultAuthRepository): AuthRepository

    @Binds
    @Singleton
    abstract fun bindParcelRepository(impl: OfflineFirstParcelRepository): ParcelRepository

    @Binds
    @Singleton
    abstract fun bindThemeRepository(impl: DefaultThemeRepository): ThemeRepository

    @Binds
    @Singleton
    abstract fun bindLanguageRepository(impl: DefaultLanguageRepository): LanguageRepository

    @Binds
    @Singleton
    abstract fun bindNetworkMonitor(impl: ConnectivityManagerNetworkMonitor): NetworkMonitor

    @Binds
    @Singleton
    abstract fun bindSessionInvalidator(impl: DataSessionInvalidator): SessionInvalidator
}
