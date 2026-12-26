/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.debts.ui

import kpt.core.model.debts.Debt
import kpt.core.model.debts.DebtKind
import kpt.core.model.debts.DebtPayment

private const val BASE_MS = 1_759_276_800_000L

/** A sample debt with deterministic timestamps. */
internal fun sampleDebt(
    id: String = "debt-car",
    name: String = "Car Loan",
    kind: DebtKind = DebtKind.LOAN,
    originalBalance: Double = 20_000.0,
    balance: Double = 12_400.0,
    apr: Double = 6.5,
    minimumPayment: Double = 450.0,
    dueDayOfMonth: Int? = 1,
    createdAtMs: Long = BASE_MS,
): Debt = Debt(
    id = id,
    name = name,
    kind = kind,
    originalBalance = originalBalance,
    balance = balance,
    apr = apr,
    minimumPayment = minimumPayment,
    dueDayOfMonth = dueDayOfMonth,
    createdAtMs = createdAtMs,
    updatedAtMs = createdAtMs,
)

/** A sample payment toward [debtId]. */
internal fun samplePayment(
    id: String = "pay-01",
    debtId: String = "debt-car",
    amount: Double = 450.0,
    accountId: String? = null,
    paidAtMs: Long = BASE_MS,
): DebtPayment = DebtPayment(
    id = id,
    debtId = debtId,
    amount = amount,
    accountId = accountId,
    paidAtMs = paidAtMs,
)
