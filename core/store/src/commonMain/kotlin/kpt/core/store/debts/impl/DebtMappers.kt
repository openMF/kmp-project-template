/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.store.debts.impl

import kpt.core.database.debts.entity.DebtEntity
import kpt.core.database.debts.entity.DebtPaymentEntity
import kpt.core.model.debts.Debt
import kpt.core.model.debts.DebtPayment

/** Entity → domain for a debt. */
fun DebtEntity.toDomain(): Debt = Debt(
    id = id,
    name = name,
    kind = kind,
    originalBalance = originalBalance,
    balance = balance,
    apr = apr,
    minimumPayment = minimumPayment,
    dueDayOfMonth = dueDayOfMonth,
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs,
)

/** Domain → entity for a debt. */
fun Debt.toEntity(): DebtEntity = DebtEntity(
    id = id,
    name = name,
    kind = kind,
    originalBalance = originalBalance,
    balance = balance,
    apr = apr,
    minimumPayment = minimumPayment,
    dueDayOfMonth = dueDayOfMonth,
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs,
)

/** Entity → domain for a payment. */
fun DebtPaymentEntity.toDomain(): DebtPayment = DebtPayment(
    id = id,
    debtId = debtId,
    amount = amount,
    accountId = accountId,
    paidAtMs = paidAtMs,
)

/** Domain → entity for a payment. */
fun DebtPayment.toEntity(): DebtPaymentEntity = DebtPaymentEntity(
    id = id,
    debtId = debtId,
    amount = amount,
    accountId = accountId,
    paidAtMs = paidAtMs,
)
