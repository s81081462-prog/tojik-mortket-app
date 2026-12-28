package com.tajikmarket.tojikmorket.core.model

data class PaginatedResult<T>(
    val items: List<T>,
    val page: Int,
    val size: Int,
    val totalItems: Int,
    val totalPages: Int,
) {
    val hasNextPage: Boolean
        get() = page < totalPages
}
