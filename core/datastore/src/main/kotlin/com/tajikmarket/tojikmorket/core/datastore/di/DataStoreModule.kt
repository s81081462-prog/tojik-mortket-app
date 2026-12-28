package com.tajikmarket.tojikmorket.core.datastore.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.dataStoreFile
import com.tajikmarket.tojikmorket.core.common.network.Dispatcher
import com.tajikmarket.tojikmorket.core.common.network.TojikDispatchers
import com.tajikmarket.tojikmorket.core.datastore.ProtoSessionPreferencesDataSource
import com.tajikmarket.tojikmorket.core.datastore.SessionPreferencesDataSource
import com.tajikmarket.tojikmorket.core.datastore.TinkTokenCryptoManager
import com.tajikmarket.tojikmorket.core.datastore.TokenCryptoManager
import com.tajikmarket.tojikmorket.core.datastore.UserSessionSerializer
import com.tajikmarket.tojikmorket.core.datastore.proto.UserSessionPreferences
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

private const val USER_SESSION_FILE_NAME = "user_session.pb"

@Module
@InstallIn(SingletonComponent::class)
internal object DataStoreProviderModule {
    @Provides
    @Singleton
    fun providesUserSessionDataStore(
        @ApplicationContext context: Context,
        @Dispatcher(TojikDispatchers.IO) ioDispatcher: CoroutineDispatcher,
        serializer: UserSessionSerializer,
    ): DataStore<UserSessionPreferences> =
        DataStoreFactory.create(
            serializer = serializer,
            scope = CoroutineScope(ioDispatcher + SupervisorJob()),
            produceFile = { context.dataStoreFile(USER_SESSION_FILE_NAME) },
        )
}

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DataStoreBindingsModule {
    @Binds
    @Singleton
    abstract fun bindTokenCryptoManager(impl: TinkTokenCryptoManager): TokenCryptoManager

    @Binds
    @Singleton
    abstract fun bindSessionPreferencesDataSource(
        impl: ProtoSessionPreferencesDataSource,
    ): SessionPreferencesDataSource
}
