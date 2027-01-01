/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.store.ledger.impl

import kpt.core.database.ledger.entity.BudgetEntity
import kpt.core.database.ledger.entity.TransactionEntity
import kpt.core.model.ledger.Budget
import kpt.core.model.ledger.Transaction
import kpt.core.model.ledger.yearMonthOf

/**
 * Entity ⇄ domain mappers for the ledger feature (F2). They live in `core/store` (the lowest layer
 * that sees BOTH the Room entities and the domain models) so the stores' `SourceOfTruth` can emit
 * the DOMAIN model per the read-path contract; `TransactionRepositoryImpl` / `BudgetRepositoryImpl`
 * consume them for the DAO-direct reads and the write path.
 *
 * The transaction `yearMonth` column is NOT part of the domain — it is derived from `occurredAtMs`
 * with [yearMonthOf] on the way to the DB (one source of truth for the month bucket) and dropped on
 * the way back.
 */
fun TransactionEntity.toDomain(): Transaction = Transaction(
    id = id,
    type = type,
    amount = amount,
    category = category,
    accountId = accountId,
    note = note,
    occurredAtMs = occurredAtMs,
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs,
)

/** @see toDomain — the persistable inverse; recomputes the `yearMonth` bucket from `occurredAtMs`. */
fun Transaction.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    type = type,
    amount = amount,
    category = category,
    accountId = accountId,
    note = note,
    occurredAtMs = occurredAtMs,
    yearMonth = yearMonthOf(occurredAtMs),
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs,
)

/** Entity → domain for a budget. */
fun BudgetEntity.toDomain(): Budget = Budget(
    id = id,
    category = category,
    yearMonth = yearMonth,
    amountLimit = amountLimit,
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs,
)

/** Domain → entity for a budget's write path. */
fun Budget.toEntity(): BudgetEntity = BudgetEntity(
    id = id,
    category = category,
    yearMonth = yearMonth,
    amountLimit = amountLimit,
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs,
)
