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

package kpt.feature.goals.ui

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.math.abs
import kotlin.math.roundToLong
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/**
 * Compact money formatting with thousands grouping and two decimals (none when round), matching the
 * Stitch design (`$8,750`, `$6,500 / $10,000`). Minimal by design — a fork wanting locale-aware
 * currency plugs its own formatter in via a CompositionLocal.
 */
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

/** Insert comma thousands separators into a non-negative whole number. */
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

/** Short "Mon Year" label for a projected-completion / target instant, e.g. "Jun 2027". */
internal fun formatShortMonthYear(epochMs: Long): String {
    val dt = Instant.fromEpochMilliseconds(epochMs).toLocalDateTime(TimeZone.currentSystemDefault())
    return "${monthAbbrev(dt.month.ordinal.plus(1))} ${dt.year}"
}

/** Short day label for a contribution's instant, e.g. "Dec 1" — the detail history rows. */
internal fun formatDayLabel(epochMs: Long): String {
    val dt = Instant.fromEpochMilliseconds(epochMs).toLocalDateTime(TimeZone.currentSystemDefault())
    return "${monthAbbrev(dt.month.ordinal.plus(1))} ${dt.day}"
}

/** Full date label, e.g. "Dec 1, 2026". */
internal fun formatFullDate(epochMs: Long): String {
    val dt = Instant.fromEpochMilliseconds(epochMs).toLocalDateTime(TimeZone.currentSystemDefault())
    return "${monthAbbrev(dt.month.ordinal.plus(1))} ${dt.day}, ${dt.year}"
}
