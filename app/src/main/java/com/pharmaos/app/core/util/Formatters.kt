package com.pharmaos.app.core.util

import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

object Formatters {
    private val inrFormat = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
        maximumFractionDigits = 2
        minimumFractionDigits = 2
    }

    private val intFormat = NumberFormat.getIntegerInstance(Locale("en", "IN"))

    private val displayDateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH)
    private val displayDateTimeFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.ENGLISH)

    fun currency(amount: Double): String = inrFormat.format(amount)

    fun quantity(units: Int): String = "${intFormat.format(units)} units"

    fun date(isoDate: String): String {
        val trimmed = isoDate.trim()
        if (trimmed.isEmpty()) return "-"
        parseLocalDate(trimmed)?.let { return it.format(displayDateFormatter) }
        return trimmed
    }

    fun dateTime(isoTimestamp: String?): String {
        val trimmed = isoTimestamp?.trim().orEmpty()
        if (trimmed.isEmpty()) return "-"
        runCatching { OffsetDateTime.parse(trimmed) }.getOrNull()?.let {
            return it.atZoneSameInstant(ZoneId.systemDefault()).format(displayDateTimeFormatter)
        }
        runCatching { Instant.parse(trimmed) }.getOrNull()?.let {
            return it.atZone(ZoneId.systemDefault()).format(displayDateTimeFormatter)
        }
        runCatching { LocalDateTime.parse(trimmed) }.getOrNull()?.let {
            return it.format(displayDateTimeFormatter)
        }
        return date(trimmed)
    }

    fun daysBetween(fromIsoDate: String, toIsoDate: String): Long? {
        val from = parseLocalDate(fromIsoDate) ?: return null
        val to = parseLocalDate(toIsoDate) ?: return null
        return ChronoUnit.DAYS.between(from, to)
    }

    fun isValidIsoDate(value: String): Boolean {
        return try {
            LocalDate.parse(value.trim())
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun parseLocalDate(raw: String): LocalDate? {
        runCatching { return LocalDate.parse(raw) }
        runCatching { return OffsetDateTime.parse(raw).toLocalDate() }
        runCatching { return LocalDateTime.parse(raw).toLocalDate() }
        runCatching { return Instant.parse(raw).atZone(ZoneId.systemDefault()).toLocalDate() }
        if (raw.length >= 10) {
            runCatching { return LocalDate.parse(raw.substring(0, 10)) }
        }
        return null
    }
}
