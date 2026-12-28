package com.tajikmarket.tojikmorket.core.testing

import com.tajikmarket.tojikmorket.core.common.idempotency.IdempotencyKeyGenerator

class FakeIdempotencyKeyGenerator : IdempotencyKeyGenerator {
    private var counter = 0

    override fun generate(): String {
        counter++
        return "key-$counter"
    }
}
