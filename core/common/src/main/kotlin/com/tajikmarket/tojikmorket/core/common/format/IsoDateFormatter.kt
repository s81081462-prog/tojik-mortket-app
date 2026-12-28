package com.tajikmarket.tojikmorket.core.common.format

import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

object IsoDateFormatter {
    private val monthNames =
        listOf(
            "Jan",
            "Feb",
            "Mar",
            "Apr",
            "May",
            "Jun",
            "Jul",
            "Aug",
            "Sep",
            "Oct",
            "Nov",
            "Dec",
        )

    fun format(
        isoString: String,
        timeZone: TimeZone = TimeZone.currentSystemDefault(),
    ): String =
        runCatching {
            val dateTime = Instant.parse(isoString).toLocalDateTime(timeZone)
            val month = monthNames[dateTime.monthNumber - 1]
            val hour = dateTime.hour.toString().padStart(2, '0')
            val minute = dateTime.minute.toString().padStart(2, '0')
            "$month ${dateTime.dayOfMonth}, ${dateTime.year} · $hour:$minute"
        }.getOrDefault(isoString)
}
