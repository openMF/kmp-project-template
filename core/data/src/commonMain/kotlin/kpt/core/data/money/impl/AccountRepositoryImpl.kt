/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
@file:OptIn(ExperimentalUuidApi::class)

package kpt.core.data.money.impl

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kpt.core.base.data.annotation.FromStore
import kpt.core.base.data.annotation.RepositoryBinding
import kpt.core.base.store.screen.FetchPolicy
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.asScreenStream
import kpt.core.data.money.AccountRepository
import kpt.core.database.money.dao.AccountDao
import kpt.core.database.money.dao.BalanceSnapshotDao
import kpt.core.database.money.entity.AccountEntity
import kpt.core.database.money.entity.BalanceSnapshotEntity
import kpt.core.model.money.Account
import kpt.core.model.money.AccountKind
import kpt.core.model.money.BalanceSnapshot
import kpt.core.store.config.AppCacheKeys
import kpt.core.store.config.AppStoreIds
import kpt.core.store.money.impl.provideAccountDetailStore
import kpt.core.store.money.impl.toDomain
import org.mobilenativefoundation.store.store5.MutableStore
import org.mobilenativefoundation.store.store5.Store
import org.mobilenativefoundation.store.store5.StoreWriteRequest
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * Local-only impl of [AccountRepository].
 *
 * Read-path contract: [accountsStream] builds the offline-local [ScreenDataStream] (CACHE_ONLY)
 * over the domain-emitting [kpt.core.store.money.impl.provideAccountsStore]; the list screen
 * consumes `.state`. The net-worth figures are reactive DAO aggregates; [netWorthTrend] folds the
 * chronological balance snapshots into a running net-worth series (liabilities subtract). Writes go
 * through the per-item write store ([upsert]/[delete]); [recordBalance] appends a snapshot and
 * updates the account's current balance in one call.
 */
@RepositoryBinding(binds = AccountRepository::class)
internal class AccountRepositoryImpl(
    @FromStore(AppStoreIds.Accounts) private val accountsStore: Store<Unit, List<Account>>,
    @FromStore(AppStoreIds.AccountsMutable) private val accountsWriteStore: MutableStore<String, Account>,
    private val accountDao: AccountDao,
    private val balanceSnapshotDao: BalanceSnapshotDao,
) : AccountRepository {

    override fun accountsStream(scope: CoroutineScope): ScreenDataStream<List<Account>> =
        accountsStore.asScreenStream(
            key = Unit,
            cacheKey = AppCacheKeys.Accounts.LIST,
            scope = scope,
            fetchPolicy = FetchPolicy.CACHE_ONLY,
            isEmpty = { it.isEmpty() },
        )

    // Repository-internal keyed detail store — a single account as a ScreenDataStream (absent id → Empty).
    private val accountDetailStore = provideAccountDetailStore(accountDao)

    override fun accountDetailStream(id: String, scope: CoroutineScope): ScreenDataStream<Account> =
        accountDetailStore.asScreenStream(
            key = id,
            cacheKey = AppCacheKeys.Accounts.item(id),
            scope = scope,
            fetchPolicy = FetchPolicy.CACHE_ONLY,
        )

    override fun netWorth(): Flow<Double> = accountDao.observeNetWorth()

    override fun totalAssets(): Flow<Double> = accountDao.observeTotalAssets()

    override fun totalLiabilities(): Flow<Double> = accountDao.observeTotalLiabilities()

    override fun accountCount(): Flow<Int> = accountDao.count()

    override fun accounts(): Flow<List<Account>> =
        accountDao.observeAll().map { rows -> rows.map(AccountEntity::toDomain) }

    override fun accountSnapshots(accountId: String): Flow<List<BalanceSnapshot>> =
        balanceSnapshotDao.observeForAccount(accountId).map { rows -> rows.map(BalanceSnapshotEntity::toDomain) }

    override fun netWorthTrend(): Flow<List<Double>> =
        combine(accountDao.observeAll(), balanceSnapshotDao.observeAll()) { accounts, snapshots ->
            // Sign per account: assets add, liabilities subtract. Snapshots arrive oldest-first, so
            // replaying them and summing each account's latest-known balance yields the net-worth
            // trend point-by-point.
            val sign: Map<String, Double> = accounts.associate { entity ->
                entity.id to if (entity.kind == AccountKind.LOAN) -1.0 else 1.0
            }
            val latestBalance = mutableMapOf<String, Double>()
            snapshots.map { snapshot ->
                latestBalance[snapshot.accountId] = snapshot.amount
                latestBalance.entries.sumOf { (accountId, amount) -> (sign[accountId] ?: 1.0) * amount }
            }
        }

    override suspend fun upsert(account: Account) {
        // Write through the store — persists to the Room SoT (via the SoT writer); the read store re-emits.
        accountsWriteStore.write(
            StoreWriteRequest.of<String, Account, Any>(key = account.id, value = account),
        )
    }

    override suspend fun delete(id: String) {
        // Remove the account's history first, then clear the account through the store (SoT delete).
        balanceSnapshotDao.deleteForAccount(id)
        accountsWriteStore.clear(id)
    }

    override suspend fun adjustBalance(accountId: String, delta: Double, atMs: Long) {
        // Cross-feature seam (F2 ledger): shift the stored balance by a signed delta, no snapshot.
        val current = accountDao.getById(accountId) ?: return
        accountDao.updateBalance(id = accountId, amount = current.currentBalance + delta, updatedAtMs = atMs)
    }

    override suspend fun recordBalance(accountId: String, amount: Double, recordedAtMs: Long) {
        // Append an immutable history row, then update the account's current balance.
        balanceSnapshotDao.insert(
            BalanceSnapshotEntity(
                id = Uuid.random().toString(),
                accountId = accountId,
                amount = amount,
                recordedAtMs = recordedAtMs,
            ),
        )
        accountDao.updateBalance(id = accountId, amount = amount, updatedAtMs = recordedAtMs)
    }
}
