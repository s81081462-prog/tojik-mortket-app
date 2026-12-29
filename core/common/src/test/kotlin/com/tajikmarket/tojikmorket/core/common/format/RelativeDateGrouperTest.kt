package com.tajikmarket.tojikmorket.core.common.format

import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

class RelativeDateGrouperTest {
    private val now = Instant.parse("2026-12-28T12:00:00Z")
    private val utc = TimeZone.UTC

    @Test
    fun mapsTimestampsToRelativeDateBuckets() {
        assertEquals(
            RelativeDateBucket.Today,
            RelativeDateGrouper.bucketFor("2026-12-28T08:00:00Z", now = now, timeZone = utc),
        )
        assertEquals(
            RelativeDateBucket.DaysAgo(1),
            RelativeDateGrouper.bucketFor("2026-12-27T18:00:00Z", now = now, timeZone = utc),
        )
        assertEquals(
            RelativeDateBucket.DaysAgo(3),
            RelativeDateGrouper.bucketFor("2026-12-25T09:00:00Z", now = now, timeZone = utc),
        )
        assertEquals(
            RelativeDateBucket.WeeksAgo(1),
            RelativeDateGrouper.bucketFor("2026-12-21T09:00:00Z", now = now, timeZone = utc),
        )
        assertEquals(
            RelativeDateBucket.WeeksAgo(1),
            RelativeDateGrouper.bucketFor("2026-12-15T09:00:00Z", now = now, timeZone = utc),
        )
        assertEquals(
            RelativeDateBucket.WeeksAgo(2),
            RelativeDateGrouper.bucketFor("2026-12-14T09:00:00Z", now = now, timeZone = utc),
        )
        assertEquals(
            RelativeDateBucket.MonthsAgo(1),
            RelativeDateGrouper.bucketFor("2026-11-28T09:00:00Z", now = now, timeZone = utc),
        )
        assertEquals(
            RelativeDateBucket.MonthsAgo(2),
            RelativeDateGrouper.bucketFor("2026-10-24T09:00:00Z", now = now, timeZone = utc),
        )
    }

    @Test
    fun fallsBackToTodayOnInvalidTimestamp() {
        assertEquals(
            RelativeDateBucket.Today,
            RelativeDateGrouper.bucketFor("invalid", now = now, timeZone = utc),
        )
    }

    @Test
    fun groupsItemsPreservingBucketOrder() {
        val items =
            listOf(
                "today-item" to "2026-12-28T09:00:00Z",
                "yesterday-1" to "2026-12-27T15:00:00Z",
                "yesterday-2" to "2026-12-27T08:00:00Z",
                "week-ago" to "2026-12-21T10:00:00Z",
            )

        val grouped =
            RelativeDateGrouper.groupByDate(
                items = items,
                timestampSelector = { it.second },
                now = now,
                timeZone = utc,
            )

        assertEquals(
            listOf(
                RelativeDateBucket.Today,
                RelativeDateBucket.DaysAgo(1),
                RelativeDateBucket.WeeksAgo(1),
            ),
            grouped.map { it.first },
        )
        assertEquals(listOf("yesterday-1", "yesterday-2"), grouped[1].second.map { it.first })
    }
}
