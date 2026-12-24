package com.finpulse.core.model

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import java.util.Locale

object DateTimeUtils {
    private val RU: Locale = Locale.forLanguageTag("ru-RU")
    private val zone: ZoneId get() = ZoneId.systemDefault()

    private val dayLabelFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", RU)
    private val shortDateFormatter = DateTimeFormatter.ofPattern("d MMM", RU)
    private val monthLabelFormatter = DateTimeFormatter.ofPattern("LLLL yyyy", RU)
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", RU)
    private val fullDateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", RU)

    fun currentMonth(now: Long = System.currentTimeMillis()): String = monthOf(now)

    fun monthOf(timestamp: Long): String =
        YearMonth.from(Instant.ofEpochMilli(timestamp).atZone(zone)).toString()

    fun monthRange(month: String): StatsRange {
        val ym = YearMonth.parse(month)
        val from = ym.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val to = ym.plusMonths(1).atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
        return StatsRange(from, to)
    }

    fun weekRange(now: Long = System.currentTimeMillis()): StatsRange {
        val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val from = monday.atStartOfDay(zone).toInstant().toEpochMilli()
        val to = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        return StatsRange(from, to)
    }

    fun monthRangeFor(now: Long = System.currentTimeMillis()): StatsRange = monthRange(monthOf(now))

    fun lastMonths(count: Int, now: Long = System.currentTimeMillis()): List<String> {
        val current = YearMonth.from(Instant.ofEpochMilli(now).atZone(zone))
        return (count - 1 downTo 0).map { current.minusMonths(it.toLong()).toString() }
    }

    fun monthLabel(month: String): String {
        val ym = YearMonth.parse(month)
        val raw = ym.atDay(1).format(monthLabelFormatter)
        return raw.replaceFirstChar { if (it.isLowerCase()) it.titlecase(RU) else it.toString() }
    }

    fun dayKey(timestamp: Long): String =
        Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate().toString()

    fun dayLabel(timestamp: Long, now: Long = System.currentTimeMillis()): String {
        val date = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
        val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
        return when (date) {
            today -> "Сегодня"
            today.minusDays(1) -> "Вчера"
            else -> date.format(dayLabelFormatter)
        }
    }

    fun shortDateTime(timestamp: Long): String {
        val dt = Instant.ofEpochMilli(timestamp).atZone(zone)
        val today = LocalDate.now(zone)
        val datePart = if (dt.toLocalDate() == today) "Сегодня" else dt.format(shortDateFormatter)
        return "$datePart, ${dt.format(timeFormatter)}"
    }

    fun dateLabel(timestamp: Long): String =
        Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate().format(dayLabelFormatter)

    fun dateTime(timestamp: Long): String =
        Instant.ofEpochMilli(timestamp).atZone(zone).format(fullDateTimeFormatter)

    fun pickerUtcToLocalStart(utcMillis: Long): Long {
        val date = Instant.ofEpochMilli(utcMillis).atZone(ZoneOffset.UTC).toLocalDate()
        return date.atStartOfDay(zone).toInstant().toEpochMilli()
    }

    fun pickerUtcToLocalEndExclusive(utcMillis: Long): Long {
        val date = Instant.ofEpochMilli(utcMillis).atZone(ZoneOffset.UTC).toLocalDate()
        return date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
    }

    fun localDateToPickerUtc(timestamp: Long): Long {
        val date = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
        return date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }
}
