/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
@file:OptIn(kpt.core.base.store.screen.ExperimentalScreenDataStreamTestingApi::class)

package kpt.feature.debts.ui

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.screen.screenDataStreamForTesting
import kpt.core.data.debts.DebtRepository
import kpt.core.model.debts.Debt
import kpt.core.model.debts.DebtPayment

/**
 * In-memory [DebtRepository] for feature-level VM tests. Mirrors the balance-reducing payment write
 * and records the last writes so the form + detail tests can assert the contracts (including that a
 * payment carries its linked account id and reduces the balance).
 */
internal class FakeDebtRepository : DebtRepository {

    private val debtsState = MutableStateFlow<List<Debt>>(emptyList())
    private val paymentsState = MutableStateFlow<List<DebtPayment>>(emptyList())

    /** The last debt written / id deleted / payment recorded. */
    var lastUpsert: Debt? = null
        private set
    var lastDeleted: String? = null
        private set
    var lastPayment: DebtPayment? = null
        private set

    /** Synchronous seed for tests. */
    fun seedDebts(vararg items: Debt) {
        debtsState.value = items.toList()
    }

    override fun debts(scope: CoroutineScope): ScreenDataStream<List<Debt>> =
        screenDataStreamForTesting(
            debtsState.map { rows -> if (rows.isEmpty()) ScreenState.Empty else ScreenState.Content(rows) },
        )

    override fun debtDetail(id: String, scope: CoroutineScope): ScreenDataStream<Debt> =
        screenDataStreamForTesting(
            debtsState.map { rows ->
                rows.firstOrNull { it.id == id }?.let { ScreenState.Content(it) } ?: ScreenState.Empty
            },
        )

    override fun totalOwed(): Flow<Double> = debtsState.map { rows -> rows.sumOf { it.balance } }

    override fun payments(debtId: String): Flow<List<DebtPayment>> = paymentsState.map { rows ->
        rows.filter { it.debtId == debtId }.sortedByDescending { it.paidAtMs }
    }

    override suspend fun upsert(debt: Debt) {
        lastUpsert = debt
        debtsState.value = debtsState.value.filterNot { it.id == debt.id } + debt
    }

    override suspend fun delete(debtId: String) {
        lastDeleted = debtId
        debtsState.value = debtsState.value.filterNot { it.id == debtId }
        paymentsState.value = paymentsState.value.filterNot { it.debtId == debtId }
    }

    override suspend fun recordPayment(payment: DebtPayment) {
        lastPayment = payment
        paymentsState.value = paymentsState.value + payment
        // Mirror production: reduce the debt's balance (floored at 0).
        debtsState.value = debtsState.value.map { debt ->
            if (debt.id == payment.debtId) {
                debt.copy(balance = (debt.balance - payment.amount).coerceAtLeast(0.0))
            } else {
                debt
            }
        }
    }
}
