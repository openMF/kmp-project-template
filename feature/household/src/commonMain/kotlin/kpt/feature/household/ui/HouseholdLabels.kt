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

package kpt.feature.household.ui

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

private val MONTH_ABBREV = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
)

/** Short "Mon D, HH:MM" for the last-synced note. */
internal fun formatAsOf(epochMs: Long): String {
    val dt = Instant.fromEpochMilliseconds(epochMs).toLocalDateTime(TimeZone.currentSystemDefault())
    val month = MONTH_ABBREV.getOrElse(dt.month.ordinal.plus(1) - 1) { dt.month.ordinal.plus(1).toString() }
    val h = dt.hour.toString().padStart(2, '0')
    val m = dt.minute.toString().padStart(2, '0')
    return "$month ${dt.day}, $h:$m"
}

/** Money with an explicit +/- sign (for a member's net). */
internal fun formatSignedMoney(value: Double): String {
    val body = formatMoney(abs(value))
    return when {
        value > 0.0 -> "+$body"
        value < 0.0 -> "-$body"
        else -> body
    }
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
