package com.tajikmarket.tojikmorket.core.database.di

import android.content.Context
import androidx.room.Room
import com.tajikmarket.tojikmorket.core.database.TojikMorketDatabase
import com.tajikmarket.tojikmorket.core.database.dao.ParcelDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private const val DATABASE_NAME = "tojik_morket.db"

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {
    @Provides
    @Singleton
    fun providesDatabase(
        @ApplicationContext context: Context,
    ): TojikMorketDatabase =
        Room
            .databaseBuilder(
                context = context,
                klass = TojikMorketDatabase::class.java,
                name = DATABASE_NAME,
            ).build()

    @Provides
    fun providesParcelDao(database: TojikMorketDatabase): ParcelDao = database.parcelDao()
}
