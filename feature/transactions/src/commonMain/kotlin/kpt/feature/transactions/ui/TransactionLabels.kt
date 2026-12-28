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

package kpt.feature.transactions.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kpt.core.model.ledger.TransactionCategory
import kpt.feature.transactions.generated.resources.Res
import kpt.feature.transactions.generated.resources.screens_transactions_category_bills
import kpt.feature.transactions.generated.resources.screens_transactions_category_entertainment
import kpt.feature.transactions.generated.resources.screens_transactions_category_food
import kpt.feature.transactions.generated.resources.screens_transactions_category_groceries
import kpt.feature.transactions.generated.resources.screens_transactions_category_health
import kpt.feature.transactions.generated.resources.screens_transactions_category_other
import kpt.feature.transactions.generated.resources.screens_transactions_category_salary
import kpt.feature.transactions.generated.resources.screens_transactions_category_shopping
import kpt.feature.transactions.generated.resources.screens_transactions_category_transport
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs
import kotlin.math.roundToLong
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

/** The localized string resource for a [TransactionCategory]'s label. */
internal fun transactionCategoryLabelRes(category: TransactionCategory): StringResource = when (category) {
    TransactionCategory.FOOD -> Res.string.screens_transactions_category_food
    TransactionCategory.GROCERIES -> Res.string.screens_transactions_category_groceries
    TransactionCategory.TRANSPORT -> Res.string.screens_transactions_category_transport
    TransactionCategory.SHOPPING -> Res.string.screens_transactions_category_shopping
    TransactionCategory.BILLS -> Res.string.screens_transactions_category_bills
    TransactionCategory.ENTERTAINMENT -> Res.string.screens_transactions_category_entertainment
    TransactionCategory.HEALTH -> Res.string.screens_transactions_category_health
    TransactionCategory.SALARY -> Res.string.screens_transactions_category_salary
    TransactionCategory.OTHER -> Res.string.screens_transactions_category_other
}

/** Human-readable, localized label for a [TransactionCategory] — used by chips and the pickers. */
@Composable
internal fun transactionCategoryLabel(category: TransactionCategory): String =
    stringResource(transactionCategoryLabelRes(category))

/** Leading icon for a [TransactionCategory] — mirrors the icons in the design preview. */
internal fun transactionCategoryIcon(category: TransactionCategory): ImageVector = when (category) {
    TransactionCategory.FOOD -> Icons.Filled.Restaurant
    TransactionCategory.GROCERIES -> Icons.Filled.ShoppingCart
    TransactionCategory.TRANSPORT -> Icons.Filled.DirectionsBus
    TransactionCategory.SHOPPING -> Icons.Filled.ShoppingBag
    TransactionCategory.BILLS -> Icons.AutoMirrored.Filled.ReceiptLong
    TransactionCategory.ENTERTAINMENT -> Icons.Filled.Movie
    TransactionCategory.HEALTH -> Icons.Filled.Medication
    TransactionCategory.SALARY -> Icons.Filled.Payments
    TransactionCategory.OTHER -> Icons.Filled.Category
}

/**
 * Compact money formatting with thousands grouping and two decimals (none when round), matching the
 * design preview (`$1,592.99`, `$42`). Intentionally minimal — a fork wanting locale-aware currency
 * plugs its own formatter in via a CompositionLocal.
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

/** Money with an explicit sign from the transaction type: income `+$…`, expense `-$…`. */
internal fun formatSignedMoney(value: Double): String {
    val base = formatMoney(abs(value))
    return if (value < 0) "-$base" else "+$base"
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

/** Short day label for a transaction's `occurredAtMs`, e.g. "Dec 12" — the list's day-group header. */
internal fun formatDayLabel(epochMs: Long): String {
    val dateTime = Instant.fromEpochMilliseconds(epochMs).toLocalDateTime(TimeZone.currentSystemDefault())
    val month = MONTH_ABBREV.getOrElse(dateTime.month.ordinal.plus(1) - 1) { dateTime.month.ordinal.plus(1).toString() }
    return "$month ${dateTime.day}"
}

/** Full date label for the detail screen, e.g. "Dec 12, 2026". */
internal fun formatFullDate(epochMs: Long): String {
    val dateTime = Instant.fromEpochMilliseconds(epochMs).toLocalDateTime(TimeZone.currentSystemDefault())
    val month = MONTH_ABBREV.getOrElse(dateTime.month.ordinal.plus(1) - 1) { dateTime.month.ordinal.plus(1).toString() }
    return "$month ${dateTime.day}, ${dateTime.year}"
}
