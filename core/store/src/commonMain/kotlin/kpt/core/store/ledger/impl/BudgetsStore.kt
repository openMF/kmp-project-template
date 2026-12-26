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

import kotlinx.coroutines.flow.map
import kpt.core.base.store.annotation.CacheKey
import kpt.core.base.store.annotation.StoreProvider
import kpt.core.base.store.infra.StoreFactory
import kpt.core.database.ledger.dao.BudgetDao
import kpt.core.database.ledger.entity.BudgetEntity
import kpt.core.model.ledger.Budget
import org.mobilenativefoundation.store.store5.MutableStore
import org.mobilenativefoundation.store.store5.SourceOfTruth
import org.mobilenativefoundation.store.store5.Store

/**
 * Build an offline-only [Store] for one month's per-category budgets (F2).
 *
 * Backed exclusively by [BudgetDao] (OFFLINE_LOCAL_ONLY archetype). KEYED by the `YYYY-MM` month
 * bucket so the budgets screen observes exactly the current month, which it then joins against
 * `TransactionDao.observeCategorySpend` to render spent-vs-limit. The repository writes individual
 * budgets through the mutable store below.
 */
@StoreProvider(id = "budgets")
@CacheKey(fn = "month", key = "budgets:{yearMonth}", params = ["yearMonth:String"])
fun provideBudgetsStore(dao: BudgetDao): Store<String, List<Budget>> =
    StoreFactory.createOfflineStore(
        sourceOfTruth = SourceOfTruth.of(
            reader = { yearMonth: String ->
                dao.observeForMonth(yearMonth).map { rows -> rows.map(BudgetEntity::toDomain) }
            },
            writer = { _: String, budgets: List<Budget> -> budgets.forEach { dao.upsert(it.toEntity()) } },
            delete = { _: String -> dao.deleteAll() },
            deleteAll = { dao.deleteAll() },
        ),
    )

/**
 * Per-item WRITE store for budgets (keyed by budget id). Every mutation flows through
 * `store.write` / `store.clear`. Local-only ([StoreFactory.createOfflineMutableStore]).
 */
@StoreProvider(id = "budgetsMutable", logout = false)
fun provideBudgetsWriteStore(dao: BudgetDao): MutableStore<String, Budget> =
    StoreFactory.createOfflineMutableStore(
        sourceOfTruth = SourceOfTruth.of(
            reader = { id: String -> dao.observeById(id).map { it?.toDomain() } },
            writer = { _: String, budget: Budget -> dao.upsert(budget.toEntity()) },
            delete = { id: String -> dao.deleteById(id) },
            deleteAll = { dao.deleteAll() },
        ),
    )
