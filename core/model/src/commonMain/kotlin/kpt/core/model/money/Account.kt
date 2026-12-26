/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.model.money

import kotlinx.serialization.Serializable

/**
 * A manual financial account the user keeps by hand — purely local, no remote sync.
 *
 * Backs the F1 Accounts & net worth feature (Money Toolkit). Each account has a
 * [kind], a [currencyCode] and a [currentBalance] (the latest recorded figure).
 * Balance history lives in [BalanceSnapshot] rows so net worth can be trended.
 *
 * Net worth is computed from the whole account set: asset kinds add, liability kinds
 * ([AccountKind.LOAN]) subtract — see [netWorthContribution]. There is no market feed;
 * every number here is user-entered, like the B1 loan tracker.
 *
 * Serializable so the `SubmitHandler` can persist the payload across process death even
 * though the "submit" is a local-only [kpt.core.data.money.AccountRepository] commit.
 *
 * @property id Stable identifier (client-generated UUID). Primary key.
 * @property name User-facing label (e.g. "Checking Account", "Cash Wallet").
 * @property kind Account category — drives icons, grouping and the liability rule.
 * @property currencyCode ISO-4217 currency code (e.g. "USD").
 * @property currentBalance Latest balance; equals the most recent [BalanceSnapshot.amount].
 * @property createdAtMs Epoch millis when the account was added.
 * @property updatedAtMs Epoch millis of the most recent edit.
 */
@Serializable
data class Account(
    val id: String,
    val name: String,
    val kind: AccountKind,
    val currencyCode: String,
    val currentBalance: Double,
    val createdAtMs: Long,
    val updatedAtMs: Long,
) {
    /** True when this account is a liability — its balance SUBTRACTS from net worth. Derived from [kind]. */
    val isLiability: Boolean get() = kind == AccountKind.LOAN

    /** Signed contribution to net worth: assets add their balance, liabilities subtract it. */
    val netWorthContribution: Double get() = if (isLiability) -currentBalance else currentBalance
}

/** High-level account category used for grouping, icons, analytics, and the liability rule. */
@Serializable
enum class AccountKind {
    /** Physical cash on hand. */
    CASH,

    /** A bank account (checking / current). */
    BANK,

    /** A mobile-money or e-wallet balance. */
    MOBILE_WALLET,

    /** A savings account or fund. */
    SAVINGS,

    /** A loan or other liability — subtracts from net worth. */
    LOAN,
}
