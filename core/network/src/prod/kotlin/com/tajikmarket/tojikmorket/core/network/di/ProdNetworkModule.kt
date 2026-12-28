package com.tajikmarket.tojikmorket.core.network.di

import com.tajikmarket.tojikmorket.core.network.RetrofitNetworkDataSource
import com.tajikmarket.tojikmorket.core.network.TojikMorketNetworkDataSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class ProdNetworkModule {
    @Binds
    @Singleton
    abstract fun bindNetworkDataSource(impl: RetrofitNetworkDataSource): TojikMorketNetworkDataSource
}
