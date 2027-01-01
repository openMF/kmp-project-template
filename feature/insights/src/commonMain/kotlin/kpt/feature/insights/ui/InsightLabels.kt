/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.insights.ui

import kpt.core.model.ledger.TransactionCategory
import kotlin.math.abs
import kotlin.math.roundToLong

/** Compact money formatting with thousands grouping and two decimals (none when round). */
internal fun formatMoney(value: Double): String {
    if (value.isNaN() || value.isInfinite()) return "—"
    val rounded = (value * 100.0).roundToLong()
    val negative = rounded < 0L
    val absRounded = abs(rounded)
    val whole = absRounded / 100L
    val cents = absRounded % 100L
    val grouped = groupThousands(whole)
    val sign = if (negative) "-" else ""
    return if (cents == 0L) "$sign$$grouped" else "$sign$$grouped.${cents.toString().padStart(2, '0')}"
}

/** Money with an explicit +/- sign (for the net figure). */
internal fun formatSignedMoney(value: Double): String {
    val body = formatMoney(abs(value))
    return when {
        value > 0.0 -> "+$body"
        value < 0.0 -> "-$body"
        else -> body
    }
}

/** A percentage from a decimal fraction in [0,1], e.g. 0.1234 → "12%". Whole-number, for category shares. */
internal fun formatPercent(fraction: Double): String {
    if (fraction.isNaN() || fraction.isInfinite()) return "—"
    return "${(fraction * 100.0).roundToLong()}%"
}

private fun groupThousands(value: Long): String {
    val digits = value.toString()
    if (digits.length <= 3) return digits
    val builder = StringBuilder()
    val firstGroup = digits.length % 3
    if (firstGroup > 0) {
        builder.append(digits, 0, firstGroup)
        builder.append(',')
    }
    var index = firstGroup
    while (index < digits.length) {
        builder.append(digits, index, index + 3)
        if (index + 3 < digits.length) builder.append(',')
        index += 3
    }
    return builder.toString()
}

/** Human-readable category label — Title-case of the enum name (FOOD → "Food", GROCERIES → "Groceries"). */
internal fun categoryLabel(category: TransactionCategory): String =
    category.name.lowercase().replaceFirstChar { it.uppercase() }

private val MONTH_ABBREV = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
)

/** "Mon YYYY" for a `YYYY-MM` key, e.g. "2026-12" → "Dec 2026"; falls back to the raw key if malformed. */
internal fun formatYearMonth(yearMonth: String): String {
    val parts = yearMonth.split('-')
    val year = parts.getOrNull(0)
    val month = parts.getOrNull(1)?.toIntOrNull()
    if (year == null || month == null || month !in 1..12) return yearMonth
    return "${MONTH_ABBREV[month - 1]} $year"
}

/** "MMM" short month for a `YYYY-MM` key — the chart axis label. */
internal fun shortMonth(yearMonth: String): String {
    val month = yearMonth.split('-').getOrNull(1)?.toIntOrNull()
    return if (month != null && month in 1..12) MONTH_ABBREV[month - 1] else yearMonth
}
