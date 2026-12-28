package com.tajikmarket.tojikmorket.core.media.di

import com.tajikmarket.tojikmorket.core.media.AndroidImageCompressor
import com.tajikmarket.tojikmorket.core.media.ImageCompressor
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class MediaModule {
    @Binds
    @Singleton
    abstract fun bindImageCompressor(impl: AndroidImageCompressor): ImageCompressor
}
