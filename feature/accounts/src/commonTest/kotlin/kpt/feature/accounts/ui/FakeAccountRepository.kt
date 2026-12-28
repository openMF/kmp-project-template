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

package kpt.feature.accounts.ui

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.screen.screenDataStreamForTesting
import kpt.core.data.money.AccountRepository
import kpt.core.model.money.Account
import kpt.core.model.money.AccountKind
import kpt.core.model.money.BalanceSnapshot

/**
 * In-memory [AccountRepository] for feature-level VM tests — no Room, no Store5. Mirrors the
 * production grouped order (kind, then name) and the net-worth fold (assets add, liabilities
 * subtract) so VM tests can assert without a real database.
 */
internal class FakeAccountRepository : AccountRepository {

    private val accountsFlow = MutableStateFlow<List<Account>>(emptyList())
    private val snapshots = MutableStateFlow<List<BalanceSnapshot>>(emptyList())

    /** Snapshot accessors for tests. */
    val currentAccounts: List<Account> get() = accountsFlow.value
    val currentSnapshots: List<BalanceSnapshot> get() = snapshots.value

    /** Synchronous seed for UI tests, whose bodies are not suspend. */
    fun seedAccounts(vararg items: Account) {
        accountsFlow.value = items.toList()
    }

    /** Synchronous snapshot seed for UI tests. */
    fun seedSnapshots(vararg items: BalanceSnapshot) {
        snapshots.value = items.toList()
    }

    private fun sorted(rows: List<Account>): List<Account> =
        rows.sortedWith(compareBy({ it.kind.name }, { it.name }))

    override fun accountsStream(scope: CoroutineScope): ScreenDataStream<List<Account>> =
        screenDataStreamForTesting(
            accountsFlow.map { rows ->
                if (rows.isEmpty()) ScreenState.Empty else ScreenState.Content(sorted(rows))
            },
        )

    override fun accountDetailStream(id: String, scope: CoroutineScope): ScreenDataStream<Account> =
        screenDataStreamForTesting(
            accountsFlow.map { rows ->
                rows.firstOrNull { it.id == id }?.let { ScreenState.Content(it) } ?: ScreenState.Empty
            },
        )

    override fun netWorth(): Flow<Double> = accountsFlow.map { rows -> rows.sumOf { it.netWorthContribution } }

    override fun totalAssets(): Flow<Double> =
        accountsFlow.map { rows -> rows.filterNot { it.isLiability }.sumOf { it.currentBalance } }

    override fun totalLiabilities(): Flow<Double> =
        accountsFlow.map { rows -> rows.filter { it.isLiability }.sumOf { it.currentBalance } }

    override fun accountCount(): Flow<Int> = accountsFlow.map { it.size }
    override fun accounts(): Flow<List<Account>> = accountsFlow

    override fun accountSnapshots(accountId: String): Flow<List<BalanceSnapshot>> =
        snapshots.map { rows -> rows.filter { it.accountId == accountId }.sortedByDescending { it.recordedAtMs } }

    override fun netWorthTrend(): Flow<List<Double>> =
        combine(accountsFlow, snapshots) { accountList, snapshotList ->
            val sign = accountList.associate { it.id to if (it.kind == AccountKind.LOAN) -1.0 else 1.0 }
            val latest = mutableMapOf<String, Double>()
            snapshotList.sortedBy { it.recordedAtMs }.map { snapshot ->
                latest[snapshot.accountId] = snapshot.amount
                latest.entries.sumOf { (id, amount) -> (sign[id] ?: 1.0) * amount }
            }
        }

    override suspend fun upsert(account: Account) {
        accountsFlow.value = accountsFlow.value.filterNot { it.id == account.id } + account
    }

    override suspend fun delete(id: String) {
        accountsFlow.value = accountsFlow.value.filterNot { it.id == id }
        snapshots.value = snapshots.value.filterNot { it.accountId == id }
    }

    override suspend fun adjustBalance(accountId: String, delta: Double, atMs: Long) = Unit

    override suspend fun recordBalance(accountId: String, amount: Double, recordedAtMs: Long) {
        snapshots.value = snapshots.value + BalanceSnapshot(
            id = "snap-${snapshots.value.size + 1}",
            accountId = accountId,
            amount = amount,
            recordedAtMs = recordedAtMs,
        )
        accountsFlow.value = accountsFlow.value.map { account ->
            if (account.id == accountId) account.copy(currentBalance = amount, updatedAtMs = recordedAtMs) else account
        }
    }
}
