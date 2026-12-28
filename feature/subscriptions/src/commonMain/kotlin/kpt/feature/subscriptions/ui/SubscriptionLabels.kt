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

package kpt.feature.subscriptions.ui

import androidx.compose.runtime.Composable
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toLocalDateTime
import kpt.core.model.subscriptions.Cadence
import kpt.core.model.subscriptions.DueBucket
import kpt.core.model.subscriptions.SubscriptionKind
import kpt.feature.subscriptions.generated.resources.Res
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_cadence_monthly
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_cadence_weekly
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_cadence_yearly
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_group_due_soon
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_group_overdue
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_group_upcoming
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_kind_bill
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_kind_subscription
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

private val MONTH_ABBREV = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec",
)

private fun monthAbbrev(monthNumber: Int): String =
    MONTH_ABBREV.getOrElse(monthNumber - 1) { monthNumber.toString() }

/** Short "Mon D" label for an instant, e.g. "Dec 1". */
internal fun formatDayLabel(epochMs: Long): String {
    val dt = Instant.fromEpochMilliseconds(epochMs).toLocalDateTime(TimeZone.currentSystemDefault())
    return "${monthAbbrev(dt.month.ordinal.plus(1))} ${dt.day}"
}

/** "Mon D, Year" label for an instant, e.g. "Dec 1, 2026" — the detail hero + card next-due. */
internal fun formatDueDate(epochMs: Long): String {
    val dt = Instant.fromEpochMilliseconds(epochMs).toLocalDateTime(TimeZone.currentSystemDefault())
    return "${monthAbbrev(dt.month.ordinal.plus(1))} ${dt.day}, ${dt.year}"
}

/** The ISO `YYYY-MM-DD` form of an instant — the add/edit date field's text. */
internal fun formatDueInput(epochMs: Long): String {
    val dt = Instant.fromEpochMilliseconds(epochMs).toLocalDateTime(TimeZone.currentSystemDefault())
    val m = dt.month.ordinal.plus(1).toString().padStart(2, '0')
    val d = dt.day.toString().padStart(2, '0')
    return "${dt.year}-$m-$d"
}

/** Parse a `YYYY-MM-DD` date to epoch millis (start of day, system zone), or null when malformed. */
internal fun parseDueInput(text: String): Long? {
    val date = runCatching { LocalDate.parse(text.trim()) }.getOrNull() ?: return null
    return date.atStartOfDayIn(TimeZone.currentSystemDefault()).toEpochMilliseconds()
}

/** Localized label for a [SubscriptionKind] — the card chip. */
@Composable
internal fun subscriptionKindLabel(kind: SubscriptionKind): String = when (kind) {
    SubscriptionKind.BILL -> stringResource(Res.string.screens_subscriptions_kind_bill)
    SubscriptionKind.SUBSCRIPTION -> stringResource(Res.string.screens_subscriptions_kind_subscription)
}

/** Localized label for a [Cadence] — the toggle + card cadence line. */
@Composable
internal fun cadenceLabel(cadence: Cadence): String = when (cadence) {
    Cadence.WEEKLY -> stringResource(Res.string.screens_subscriptions_cadence_weekly)
    Cadence.MONTHLY -> stringResource(Res.string.screens_subscriptions_cadence_monthly)
    Cadence.YEARLY -> stringResource(Res.string.screens_subscriptions_cadence_yearly)
}

/** Localized header for a [DueBucket] group. */
@Composable
internal fun dueBucketLabel(bucket: DueBucket): String = when (bucket) {
    DueBucket.OVERDUE -> stringResource(Res.string.screens_subscriptions_group_overdue)
    DueBucket.DUE_SOON -> stringResource(Res.string.screens_subscriptions_group_due_soon)
    DueBucket.UPCOMING -> stringResource(Res.string.screens_subscriptions_group_upcoming)
}
