package com.pharmaos.app.core.util

import java.text.NumberFormat
import java.time.LocalDate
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

    fun currency(amount: Double): String = inrFormat.format(amount)

    fun quantity(units: Int): String = "${intFormat.format(units)} units"

    fun date(isoDate: String): String {
        return try {
            LocalDate.parse(isoDate).format(displayDateFormatter)
        } catch (_: Exception) {
            isoDate
        }
    }

    fun daysBetween(fromIsoDate: String, toIsoDate: String): Long? {
        return try {
            val from = LocalDate.parse(fromIsoDate)
            val to = LocalDate.parse(toIsoDate)
            ChronoUnit.DAYS.between(from, to)
        } catch (_: Exception) {
            null
        }
    }

    fun isValidIsoDate(value: String): Boolean {
        return try {
            LocalDate.parse(value)
            true
        } catch (_: Exception) {
            false
        }
    }
}
