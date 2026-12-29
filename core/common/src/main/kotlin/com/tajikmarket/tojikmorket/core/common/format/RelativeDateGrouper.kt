package com.tajikmarket.tojikmorket.core.common.format

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.toLocalDateTime

private const val DAYS_PER_WEEK = 7
private const val DAYS_PER_MONTH = 30

sealed interface RelativeDateBucket {
    val key: String

    data object Today : RelativeDateBucket {
        override val key: String = "today"
    }

    data class DaysAgo(
        val days: Int,
    ) : RelativeDateBucket {
        override val key: String = "days_$days"
    }

    data class WeeksAgo(
        val weeks: Int,
    ) : RelativeDateBucket {
        override val key: String = "weeks_$weeks"
    }

    data class MonthsAgo(
        val months: Int,
    ) : RelativeDateBucket {
        override val key: String = "months_$months"
    }
}

object RelativeDateGrouper {
    fun bucketFor(isoTimestamp: String): RelativeDateBucket =
        bucketFor(
            isoTimestamp = isoTimestamp,
            now = Clock.System.now(),
            timeZone = TimeZone.currentSystemDefault(),
        )

    fun <T> groupByDate(
        items: List<T>,
        timestampSelector: (T) -> String,
    ): List<Pair<RelativeDateBucket, List<T>>> =
        groupByDate(
            items = items,
            timestampSelector = timestampSelector,
            now = Clock.System.now(),
            timeZone = TimeZone.currentSystemDefault(),
        )

    internal fun bucketFor(
        isoTimestamp: String,
        now: Instant,
        timeZone: TimeZone,
    ): RelativeDateBucket {
        val daysAgo =
            runCatching {
                val itemDate = Instant.parse(isoTimestamp).toLocalDateTime(timeZone).date
                val todayDate = now.toLocalDateTime(timeZone).date
                itemDate.daysUntil(todayDate).coerceAtLeast(0)
            }.getOrDefault(0)

        return when {
            daysAgo == 0 -> RelativeDateBucket.Today
            daysAgo < DAYS_PER_WEEK -> RelativeDateBucket.DaysAgo(daysAgo)
            daysAgo < DAYS_PER_MONTH -> RelativeDateBucket.WeeksAgo(daysAgo / DAYS_PER_WEEK)
            else -> RelativeDateBucket.MonthsAgo(daysAgo / DAYS_PER_MONTH)
        }
    }

    internal fun <T> groupByDate(
        items: List<T>,
        timestampSelector: (T) -> String,
        now: Instant,
        timeZone: TimeZone,
    ): List<Pair<RelativeDateBucket, List<T>>> {
        val grouped = LinkedHashMap<RelativeDateBucket, MutableList<T>>()
        items.forEach { item ->
            val bucket = bucketFor(timestampSelector(item), now = now, timeZone = timeZone)
            grouped.getOrPut(bucket) { mutableListOf() }.add(item)
        }
        return grouped.entries.map { (bucket, list) -> bucket to list.toList() }
    }
}
