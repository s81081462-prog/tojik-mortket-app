package com.tajikmarket.tojikmorket.core.common.format

import java.math.BigDecimal

object StorageCostFormatter {
    fun formatAmount(amount: Double): String {
        if (!amount.isFinite()) {
            return "0"
        }
        return BigDecimal
            .valueOf(amount)
            .stripTrailingZeros()
            .toPlainString()
    }

    fun formatCost(
        amount: Double,
        currency: String,
    ): String = "${formatAmount(amount)} $currency"
}
