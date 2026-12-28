package com.tajikmarket.tojikmorket.core.common.idempotency

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

interface IdempotencyKeyGenerator {
    fun generate(): String
}

internal class UuidIdempotencyKeyGenerator
    @Inject
    constructor() : IdempotencyKeyGenerator {
        override fun generate(): String = UUID.randomUUID().toString()
    }

@Module
@InstallIn(SingletonComponent::class)
internal abstract class IdempotencyModule {
    @Binds
    @Singleton
    abstract fun bindIdempotencyKeyGenerator(impl: UuidIdempotencyKeyGenerator): IdempotencyKeyGenerator
}
