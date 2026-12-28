/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.model.ledger

import kotlinx.serialization.Serializable

/**
 * One income or expense entry in the user's money ledger — purely local, no remote sync.
 *
 * Backs the F2 Transactions & budgets feature (Money Toolkit). Each transaction has a [type]
 * (income or expense), an [amount] (always a positive figure; the sign comes from [type]), a
 * [category], an [occurredAtMs] date, an optional [note], and an optional [accountId] linking it to
 * an F1 account (recording it can adjust that account's balance — the cross-feature write seam).
 *
 * Spend-vs-budget is computed by grouping expense transactions by [category] within a month and
 * comparing the sum against the matching [Budget]. There is no market feed; every figure here is
 * user-entered, like the B1 loan tracker.
 *
 * @property id Stable identifier (client-generated UUID). Primary key.
 * @property type Income or expense — drives the sign, tint and the budget/spend split.
 * @property amount The magnitude, always ≥ 0; [signedAmount] applies the sign from [type].
 * @property category The spending/earning category — drives grouping, icons and budgets.
 * @property accountId The F1 account this transaction moved money in/out of, or null if unlinked.
 * @property note Optional free-text memo.
 * @property occurredAtMs Epoch millis of when the transaction happened (its ledger date).
 * @property createdAtMs Epoch millis when the row was added.
 * @property updatedAtMs Epoch millis of the most recent edit.
 */
@Serializable
data class Transaction(
    val id: String,
    val type: TransactionType,
    val amount: Double,
    val category: TransactionCategory,
    val accountId: String?,
    val note: String?,
    val occurredAtMs: Long,
    val createdAtMs: Long,
    val updatedAtMs: Long,
) {
    /** The amount signed by [type]: income adds, expense subtracts. Drives net and account deltas. */
    val signedAmount: Double get() = if (type == TransactionType.EXPENSE) -amount else amount

    /** True when this is an expense — the only type that counts against a category budget. */
    val isExpense: Boolean get() = type == TransactionType.EXPENSE
}

/** Whether a transaction brings money in or takes it out. */
@Serializable
enum class TransactionType {
    /** Money received — salary, refunds, gifts. Adds to net and to the linked account. */
    INCOME,

    /** Money spent — the only type budgets track. Subtracts from net and from the linked account. */
    EXPENSE,
}

/**
 * High-level category for a [Transaction] — drives grouping, icons, the budget rows, and analytics.
 *
 * A fixed, curated set keeps the showcase focused (and the budget/spend group-by trivial in SQL);
 * a fork that needs user-managed categories promotes this to its own `@DbEntity`. [isIncome] marks
 * the categories that only make sense for income so the add form can filter the picker by type.
 *
 * @property isIncome true for categories that only make sense as income (e.g. SALARY), so the add
 *   form filters the category picker by the selected transaction type.
 */
@Serializable
enum class TransactionCategory(val isIncome: Boolean = false) {
    /** Eating out, cafés, takeaway. */
    FOOD,

    /** Supermarket + household shopping. */
    GROCERIES,

    /** Fuel, transit, ride-hailing, parking. */
    TRANSPORT,

    /** Retail, clothes, electronics. */
    SHOPPING,

    /** Rent, utilities, phone, subscriptions. */
    BILLS,

    /** Movies, games, events, hobbies. */
    ENTERTAINMENT,

    /** Doctor, pharmacy, insurance, fitness. */
    HEALTH,

    /** Wages, salary, freelance income. */
    SALARY(isIncome = true),

    /** Anything that does not fit the above. */
    OTHER,
}
