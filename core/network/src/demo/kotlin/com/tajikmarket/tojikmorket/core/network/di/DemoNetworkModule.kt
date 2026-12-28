package com.tajikmarket.tojikmorket.core.network.di

import com.tajikmarket.tojikmorket.core.network.DemoNetworkDataSource
import com.tajikmarket.tojikmorket.core.network.TojikMorketNetworkDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DemoNetworkModule {
    @Binds
    @Singleton
    abstract fun bindNetworkDataSource(impl: DemoNetworkDataSource): TojikMorketNetworkDataSource
}
