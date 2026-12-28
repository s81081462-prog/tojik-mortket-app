package com.tajikmarket.tojikmorket.core.common.format

import org.junit.Assert.assertEquals
import org.junit.Test

class StorageCostFormatterTest {
    @Test
    fun stripsTrailingZerosAndFormatsCurrency() {
        assertEquals("10", StorageCostFormatter.formatAmount(10.0))
        assertEquals("10.5", StorageCostFormatter.formatAmount(10.5))
        assertEquals("10.25", StorageCostFormatter.formatAmount(10.25))
        assertEquals("0", StorageCostFormatter.formatAmount(0.0))
        assertEquals("30 TJS", StorageCostFormatter.formatCost(30.0, "TJS"))
        assertEquals("12.5 TJS", StorageCostFormatter.formatCost(12.5, "TJS"))
    }

    @Test
    fun handlesNonFiniteNumbersGracefully() {
        assertEquals("0", StorageCostFormatter.formatAmount(Double.NaN))
        assertEquals("0", StorageCostFormatter.formatAmount(Double.POSITIVE_INFINITY))
    }
}
