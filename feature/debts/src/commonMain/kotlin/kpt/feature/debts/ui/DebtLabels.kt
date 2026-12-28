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

package kpt.feature.debts.ui

import androidx.compose.runtime.Composable
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kpt.core.model.debts.DebtKind
import kpt.feature.debts.generated.resources.Res
import kpt.feature.debts.generated.resources.screens_debts_kind_credit_card
import kpt.feature.debts.generated.resources.screens_debts_kind_loan
import org.jetbrains.compose.resources.stringResource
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

/** APR as a percent string, e.g. "APR 6.5%" (drops a trailing .0). */
internal fun formatApr(apr: Double): String {
    val whole = apr.toLong()
    val text = if (apr == whole.toDouble()) whole.toString() else apr.toString()
    return "APR $text%"
}

private val MONTH_ABBREV = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
)

private fun monthAbbrev(monthNumber: Int): String =
    MONTH_ABBREV.getOrElse(monthNumber - 1) { monthNumber.toString() }

/** Short "Mon Year" label for the projected payoff instant, e.g. "Mar 2029". */
internal fun formatShortMonthYear(epochMs: Long): String {
    val dt = Instant.fromEpochMilliseconds(epochMs).toLocalDateTime(TimeZone.currentSystemDefault())
    return "${monthAbbrev(dt.month.ordinal.plus(1))} ${dt.year}"
}

/** Short day label for a payment's instant, e.g. "Dec 1". */
internal fun formatDayLabel(epochMs: Long): String {
    val dt = Instant.fromEpochMilliseconds(epochMs).toLocalDateTime(TimeZone.currentSystemDefault())
    return "${monthAbbrev(dt.month.ordinal.plus(1))} ${dt.day}"
}

/** Localized label for a [DebtKind] — the card chip. */
@Composable
internal fun debtKindLabel(kind: DebtKind): String = when (kind) {
    DebtKind.LOAN -> stringResource(Res.string.screens_debts_kind_loan)
    DebtKind.CREDIT_CARD -> stringResource(Res.string.screens_debts_kind_credit_card)
}
