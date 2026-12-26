/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.data.ledger.impl

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kpt.core.base.data.annotation.FromStore
import kpt.core.base.data.annotation.RepositoryBinding
import kpt.core.base.store.screen.FetchPolicy
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.asScreenStream
import kpt.core.data.ledger.TransactionRepository
import kpt.core.data.money.AccountRepository
import kpt.core.database.ledger.dao.TransactionDao
import kpt.core.model.ledger.MonthSummary
import kpt.core.model.ledger.Transaction
import kpt.core.store.config.AppCacheKeys
import kpt.core.store.config.AppStoreIds
import kpt.core.store.ledger.impl.provideTransactionDetailStore
import kpt.core.store.ledger.impl.toDomain
import org.mobilenativefoundation.store.store5.MutableStore
import org.mobilenativefoundation.store.store5.Store
import org.mobilenativefoundation.store.store5.StoreWriteRequest

/**
 * Local-only impl of [TransactionRepository].
 *
 * Read-path contract: [transactionsForMonth] builds the offline-local [ScreenDataStream] (CACHE_ONLY)
 * over the domain-emitting `provideTransactionsStore`, keyed by the `YYYY-MM` month; [monthSummary]
 * combines the two reactive SQL sums. Writes go through the per-item write store ([upsert]/[delete]).
 *
 * Cross-feature write seam: when a transaction carries an [Transaction.accountId], every write adjusts
 * that F1 account's balance via [AccountRepository.adjustBalance] by the transaction's signed amount —
 * and an edit first REVERSES the previously-stored version's effect (read back from the DAO) so
 * re-saving or moving a transaction between accounts never double-counts. This is the sole dependency
 * on another feature's data, injected as the [AccountRepository] contract (not its impl).
 */
@RepositoryBinding(binds = TransactionRepository::class)
internal class TransactionRepositoryImpl(
    @FromStore(AppStoreIds.Transactions) private val transactionsStore: Store<String, List<Transaction>>,
    @FromStore(AppStoreIds.TransactionsMutable) private val transactionsWriteStore: MutableStore<String, Transaction>,
    private val transactionDao: TransactionDao,
    private val accountRepository: AccountRepository,
) : TransactionRepository {

    override fun transactionsForMonth(
        yearMonth: String,
        scope: CoroutineScope,
    ): ScreenDataStream<List<Transaction>> = transactionsStore.asScreenStream(
        key = yearMonth,
        cacheKey = AppCacheKeys.Transactions.month(yearMonth),
        scope = scope,
        fetchPolicy = FetchPolicy.CACHE_ONLY,
        isEmpty = { it.isEmpty() },
    )

    // Repository-internal keyed detail store — a single transaction as a ScreenDataStream.
    private val transactionDetailStore = provideTransactionDetailStore(transactionDao)

    override fun transactionDetail(id: String, scope: CoroutineScope): ScreenDataStream<Transaction> =
        transactionDetailStore.asScreenStream(
            key = id,
            cacheKey = AppCacheKeys.Transactions.item(id),
            scope = scope,
            fetchPolicy = FetchPolicy.CACHE_ONLY,
        )

    override fun monthSummary(yearMonth: String): Flow<MonthSummary> = combine(
        transactionDao.observeMonthIncome(yearMonth),
        transactionDao.observeMonthExpense(yearMonth),
    ) { income, expense -> MonthSummary(income = income, expense = expense) }

    override suspend fun upsert(transaction: Transaction, adjustLinkedAccount: Boolean) {
        // On an edit, reverse the previously-stored version's balance effect BEFORE writing the new one.
        if (adjustLinkedAccount) {
            val previous = transactionDao.getById(transaction.id)?.toDomain()
            previous?.accountId?.let { oldAccountId ->
                accountRepository.adjustBalance(oldAccountId, -previous.signedAmount, transaction.updatedAtMs)
            }
        }
        transactionsWriteStore.write(
            StoreWriteRequest.of<String, Transaction, Any>(key = transaction.id, value = transaction),
        )
        if (adjustLinkedAccount) {
            transaction.accountId?.let { accountId ->
                accountRepository.adjustBalance(accountId, transaction.signedAmount, transaction.updatedAtMs)
            }
        }
    }

    override suspend fun delete(id: String, adjustLinkedAccount: Boolean) {
        val previous = if (adjustLinkedAccount) transactionDao.getById(id)?.toDomain() else null
        transactionsWriteStore.clear(id)
        previous?.accountId?.let { accountId ->
            accountRepository.adjustBalance(accountId, -previous.signedAmount, previous.updatedAtMs)
        }
    }
}
