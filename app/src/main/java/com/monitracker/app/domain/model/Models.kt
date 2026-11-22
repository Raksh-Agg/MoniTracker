package com.monitracker.app.domain.model

import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class TransactionType { DEBIT, CREDIT }

data class CategorySummary(
    val category: String,
    val total: Double,
    val percentage: Float
)

/**
 * Inclusive epoch-millisecond range covering [month]: first day 00:00:00
 * through last day 23:59:59 in [zone]. Single source of truth for the month
 * filters used by the dashboard, transaction list and category view.
 */
fun monthRange(
    month: YearMonth,
    zone: ZoneId = ZoneId.systemDefault()
): LongRange {
    val from = month.atDay(1).atStartOfDay(zone).toInstant().toEpochMilli()
    val to = month.atEndOfMonth().atTime(23, 59, 59).atZone(zone).toInstant().toEpochMilli()
    return from..to
}

/** "MMMM yyyy" label shown next to the month navigation arrows. */
fun monthLabel(month: YearMonth): String =
    month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH))
