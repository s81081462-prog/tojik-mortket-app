package com.tajikmarket.tojikmorket.core.common.format

import kotlinx.datetime.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

class IsoDateFormatterTest {
    @Test
    fun formatsUtcDateInTajikByDefault() {
        val result = IsoDateFormatter.format("2026-12-25T09:30:00Z", timeZone = TimeZone.UTC)
        assertEquals("25 Дек 2026 · 09:30", result)
    }

    @Test
    fun formatsUtcDateInEnglishWhenRequested() {
        val result =
            IsoDateFormatter.format(
                isoString = "2026-12-25T09:30:00Z",
                languageTag = "en",
                timeZone = TimeZone.UTC,
            )
        assertEquals("Dec 25, 2026 · 09:30", result)
    }

    @Test
    fun returnsRawInputWhenInvalidIsoString() {
        val raw = "not-a-date"
        assertEquals(raw, IsoDateFormatter.format(raw, languageTag = "tg", timeZone = TimeZone.UTC))
    }
}
