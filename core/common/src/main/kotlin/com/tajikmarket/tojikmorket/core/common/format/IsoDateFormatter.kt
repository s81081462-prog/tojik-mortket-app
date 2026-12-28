package com.tajikmarket.tojikmorket.core.common.format

import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

object IsoDateFormatter {
    private val englishMonths =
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

    private val tajikMonths =
        listOf(
            "Янв",
            "Фев",
            "Мар",
            "Апр",
            "Май",
            "Июн",
            "Июл",
            "Авг",
            "Сен",
            "Окт",
            "Ноя",
            "Дек",
        )

    fun format(
        isoString: String,
        languageTag: String = "tg",
        timeZone: TimeZone = TimeZone.currentSystemDefault(),
    ): String =
        runCatching {
            val dateTime = Instant.parse(isoString).toLocalDateTime(timeZone)
            val isEnglish = languageTag.startsWith("en", ignoreCase = true)
            val months = if (isEnglish) englishMonths else tajikMonths
            val month = months[dateTime.monthNumber - 1]
            val hour = dateTime.hour.toString().padStart(2, '0')
            val minute = dateTime.minute.toString().padStart(2, '0')
            if (isEnglish) {
                "$month ${dateTime.dayOfMonth}, ${dateTime.year} · $hour:$minute"
            } else {
                "${dateTime.dayOfMonth} $month ${dateTime.year} · $hour:$minute"
            }
        }.getOrDefault(isoString)
}
