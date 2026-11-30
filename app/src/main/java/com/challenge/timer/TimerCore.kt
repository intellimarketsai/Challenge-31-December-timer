package com.challenge.timer

import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

object TimerCore {
    fun start(): ZonedDateTime {
        val now = ZonedDateTime.now()
        var date = LocalDateTime.of(now.year, 12, 1, 0, 0).atZone(now.zone)
        if (!now.isBefore(date)) date = LocalDateTime.of(now.year + 1, 12, 1, 0, 0).atZone(now.zone)
        return date
    }

    fun end(): ZonedDateTime {
        val s = start()
        return LocalDateTime.of(s.year, 12, 31, 23, 59, 0).atZone(s.zone)
    }

    fun remaining(now: ZonedDateTime = ZonedDateTime.now()): Long {
        val s = start()
        val e = end()
        val target = if (now.isBefore(s)) s else e
        return ChronoUnit.SECONDS.between(now, target).coerceAtLeast(0)
    }

    fun label(now: ZonedDateTime = ZonedDateTime.now()): String {
        val s = start()
        val e = end()
        if (now.isBefore(s)) return "STARTS IN"
        if (!now.isBefore(e)) return "TIME'S UP"
        return "TIME LEFT"
    }

    fun formatted(now: ZonedDateTime = ZonedDateTime.now()): String {
        if (label(now) == "TIME'S UP") return "00d 00h 00m 00s"
        val total = remaining(now)
        val days = total / 86400
        val hours = (total % 86400) / 3600
        val minutes = (total % 3600) / 60
        val seconds = total % 60
        return "%02dd %02dh %02dm %02ds".format(days, hours, minutes, seconds)
    }
}
