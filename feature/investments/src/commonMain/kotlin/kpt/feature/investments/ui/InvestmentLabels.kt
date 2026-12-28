/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
@file:OptIn(ExperimentalTime::class)

package kpt.feature.investments.ui

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.math.abs
import kotlin.math.roundToLong
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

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

/** Money with an explicit +/- sign (for gain/loss + today's change). */
internal fun formatSignedMoney(value: Double): String {
    val body = formatMoney(abs(value))
    return when {
        value > 0.0 -> "+$body"
        value < 0.0 -> "-$body"
        else -> body
    }
}

/** A signed percentage from a decimal fraction, e.g. 0.1234 → "+12.34%". */
internal fun formatSignedPercent(fraction: Double): String {
    if (fraction.isNaN() || fraction.isInfinite()) return "—"
    val pct = fraction * 100.0
    val rounded = (pct * 100.0).roundToLong()
    val whole = abs(rounded) / 100L
    val cents = abs(rounded) % 100L
    val sign = if (rounded > 0L) "+" else if (rounded < 0L) "-" else ""
    return "$sign$whole.${cents.toString().padStart(2, '0')}%"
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

private val MONTH_ABBREV = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
)

private fun monthAbbrev(monthNumber: Int): String =
    MONTH_ABBREV.getOrElse(monthNumber - 1) { monthNumber.toString() }

/** "Mon D, Year" label for an instant, e.g. "Dec 1, 2026". */
internal fun formatDate(epochMs: Long): String {
    val dt = Instant.fromEpochMilliseconds(epochMs).toLocalDateTime(TimeZone.currentSystemDefault())
    return "${monthAbbrev(dt.month.ordinal.plus(1))} ${dt.day}, ${dt.year}"
}

/** Short "Mon D, HH:MM" for the price-as-of staleness note. */
internal fun formatAsOf(epochMs: Long): String {
    val dt = Instant.fromEpochMilliseconds(epochMs).toLocalDateTime(TimeZone.currentSystemDefault())
    val h = dt.hour.toString().padStart(2, '0')
    val m = dt.minute.toString().padStart(2, '0')
    return "${monthAbbrev(dt.month.ordinal.plus(1))} ${dt.day}, $h:$m"
}
