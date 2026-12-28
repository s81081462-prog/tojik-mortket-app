package com.tajikmarket.tojikmorket.core.model

enum class ParcelStatus {
    HELD,
    DELIVERED,
    CANCELLED,
    ;

    companion object {
        fun fromValue(value: String): ParcelStatus =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: HELD
    }
}
