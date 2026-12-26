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

package kpt.core.model.debts

import kotlinx.serialization.Serializable
import kotlin.math.ceil
import kotlin.time.ExperimentalTime

/** What kind of debt this is — drives the card chip + grouping. */
@Serializable
enum class DebtKind {
    /** An installment loan (car, student, personal). */
    LOAN,

    /** Revolving credit-card debt. */
    CREDIT_CARD,
}

/** Payoff strategy ordering for the debts list (F4). */
@Serializable
enum class PayoffStrategy {
    /** Highest APR first — minimizes interest paid. */
    AVALANCHE,

    /** Smallest balance first — fastest psychological wins. */
    SNOWBALL,
}

/**
 * A debt the user is paying down (F4 Money Toolkit). Purely local, no remote sync.
 *
 * [balance] is the CURRENT amount owed (a payment reduces it); [originalBalance] is the starting
 * principal, so payoff progress is `(originalBalance - balance) / originalBalance` without needing
 * the payment history. The [DebtPayment]s are kept separately for the history list.
 *
 * @property id Stable identifier (client-generated UUID). Primary key.
 * @property name User-facing name, e.g. "Car Loan".
 * @property kind Loan or credit card.
 * @property originalBalance The starting balance (principal) when the debt was added.
 * @property balance The current amount still owed (≥ 0).
 * @property apr Annual percentage rate as a percent, e.g. 6.5.
 * @property minimumPayment The minimum monthly payment; drives the payoff projection.
 * @property dueDayOfMonth Optional day-of-month the payment is due (1–31), or null.
 * @property createdAtMs Epoch millis when the debt was added.
 * @property updatedAtMs Epoch millis of the most recent edit.
 */
@Serializable
data class Debt(
    val id: String,
    val name: String,
    val kind: DebtKind,
    val originalBalance: Double,
    val balance: Double,
    val apr: Double,
    val minimumPayment: Double,
    val dueDayOfMonth: Int?,
    val createdAtMs: Long,
    val updatedAtMs: Long,
)

/**
 * One payment toward a [Debt]. Purely local.
 *
 * @property id Stable identifier (client-generated UUID). Primary key.
 * @property debtId The debt this pays down (FK to [Debt.id]).
 * @property amount The paid amount (> 0).
 * @property accountId Optional F1 account the money came from (the cross-feature seam), or null.
 * @property paidAtMs Epoch millis of the payment.
 */
@Serializable
data class DebtPayment(
    val id: String,
    val debtId: String,
    val amount: Double,
    val accountId: String?,
    val paidAtMs: Long,
)

/**
 * Computed payoff state for one debt — the list + detail read model. Not persisted; folded from the
 * [Debt] alone (balance vs original) plus a minimum-payment projection.
 *
 * @property debt The debt.
 * @property projectedPayoffMs Estimated payoff instant from the minimum payment, or null when the
 *   debt is paid off or has no positive minimum payment.
 */
@Serializable
data class DebtPayoff(
    val debt: Debt,
    val projectedPayoffMs: Long?,
) {
    /** Amount paid off so far (original − current), never negative. */
    val paidOff: Double get() = (debt.originalBalance - debt.balance).coerceAtLeast(0.0)

    /** Fraction of the original balance paid off, in [0, 1]. */
    val progress: Double get() = if (debt.originalBalance <= 0.0) {
        1.0
    } else {
        (paidOff / debt.originalBalance).coerceIn(0.0, 1.0)
    }

    /** True once the balance reaches zero. */
    val isPaidOff: Boolean get() = debt.balance <= 0.0
}

private const val AVG_MONTH_MS = 2_629_746_000L // 30.44 days

/**
 * Build a [DebtPayoff], projecting the payoff instant from the minimum payment (interest-free
 * approximation: months = ceil(balance / minimumPayment)). Pure — callers pass [nowMs].
 */
fun debtPayoffOf(debt: Debt, nowMs: Long): DebtPayoff {
    val projectedPayoffMs: Long? = if (debt.balance > 0.0 && debt.minimumPayment > 0.0) {
        val months = ceil(debt.balance / debt.minimumPayment).toLong()
        nowMs + months * AVG_MONTH_MS
    } else {
        null
    }
    return DebtPayoff(debt = debt, projectedPayoffMs = projectedPayoffMs)
}

/**
 * Order debts by the chosen [PayoffStrategy]: AVALANCHE = highest APR first, SNOWBALL = smallest
 * balance first. Pure, stable. Paid-off debts sink to the end.
 */
fun orderByStrategy(debts: List<Debt>, strategy: PayoffStrategy): List<Debt> {
    val active = debts.filter { it.balance > 0.0 }
    val cleared = debts.filter { it.balance <= 0.0 }
    val ordered = when (strategy) {
        PayoffStrategy.AVALANCHE -> active.sortedByDescending { it.apr }
        PayoffStrategy.SNOWBALL -> active.sortedBy { it.balance }
    }
    return ordered + cleared
}
