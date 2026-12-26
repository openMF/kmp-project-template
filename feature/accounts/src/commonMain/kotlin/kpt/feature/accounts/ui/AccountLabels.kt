/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.accounts.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.RequestQuote
import androidx.compose.material.icons.filled.Savings
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import kpt.core.model.money.AccountKind
import kpt.feature.accounts.generated.resources.Res
import kpt.feature.accounts.generated.resources.screens_accounts_kind_bank
import kpt.feature.accounts.generated.resources.screens_accounts_kind_cash
import kpt.feature.accounts.generated.resources.screens_accounts_kind_loan
import kpt.feature.accounts.generated.resources.screens_accounts_kind_mobile_wallet
import kpt.feature.accounts.generated.resources.screens_accounts_kind_savings
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs
import kotlin.math.roundToLong

/** The localized string resource for an [AccountKind]'s label. */
internal fun accountKindLabelRes(kind: AccountKind): StringResource = when (kind) {
    AccountKind.CASH -> Res.string.screens_accounts_kind_cash
    AccountKind.BANK -> Res.string.screens_accounts_kind_bank
    AccountKind.MOBILE_WALLET -> Res.string.screens_accounts_kind_mobile_wallet
    AccountKind.SAVINGS -> Res.string.screens_accounts_kind_savings
    AccountKind.LOAN -> Res.string.screens_accounts_kind_loan
}

/** Human-readable, localized label for an [AccountKind] — used by chips and the kind picker. */
@Composable
internal fun accountKindLabel(kind: AccountKind): String = stringResource(accountKindLabelRes(kind))

/** Leading icon for an [AccountKind] — mirrors the icons in the design preview. */
internal fun accountKindIcon(kind: AccountKind): ImageVector = when (kind) {
    AccountKind.CASH -> Icons.Filled.Payments
    AccountKind.BANK -> Icons.Filled.AccountBalance
    AccountKind.MOBILE_WALLET -> Icons.Filled.AccountBalanceWallet
    AccountKind.SAVINGS -> Icons.Filled.Savings
    AccountKind.LOAN -> Icons.Filled.RequestQuote
}

/**
 * Compact money formatting with thousands grouping and two decimals (none when round), matching the
 * design preview (`$11,738.25`, `$320`, `-$4,800.00`). Intentionally minimal — a fork wanting
 * locale-aware currency plugs its own formatter in via a CompositionLocal.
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
    return if (cents == 0L) {
        "$sign$$grouped"
    } else {
        "$sign$$grouped.${cents.toString().padStart(2, '0')}"
    }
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
