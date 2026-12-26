/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.data.debts.impl

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kpt.core.base.data.annotation.FromStore
import kpt.core.base.data.annotation.RepositoryBinding
import kpt.core.base.store.screen.FetchPolicy
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.asScreenStream
import kpt.core.data.debts.DebtRepository
import kpt.core.data.money.AccountRepository
import kpt.core.database.debts.dao.DebtDao
import kpt.core.database.debts.dao.DebtPaymentDao
import kpt.core.model.debts.Debt
import kpt.core.model.debts.DebtPayment
import kpt.core.store.config.AppCacheKeys
import kpt.core.store.config.AppStoreIds
import kpt.core.store.debts.impl.provideDebtDetailStore
import kpt.core.store.debts.impl.toDomain
import org.mobilenativefoundation.store.store5.MutableStore
import org.mobilenativefoundation.store.store5.Store
import org.mobilenativefoundation.store.store5.StoreWriteRequest

/**
 * Local-only impl of [DebtRepository].
 *
 * Read-path contract: [debts] builds the offline-local [ScreenDataStream] (CACHE_ONLY) over the
 * domain-emitting `provideDebtsStore` (key [Unit]); the ViewModel folds payoff + reorders by strategy.
 * Writes go through the per-item write stores ([upsert]/[delete]/[recordPayment]).
 *
 * Cross-feature write seam: [recordPayment] reduces the debt's balance and, when the payment carries
 * an [DebtPayment.accountId], debits that F1 account via [AccountRepository.adjustBalance]. This is
 * the sole dependency on another feature's data, injected as the [AccountRepository] contract.
 */
@RepositoryBinding(binds = DebtRepository::class)
internal class DebtRepositoryImpl(
    @FromStore(AppStoreIds.Debts) private val debtsStore: Store<Unit, List<Debt>>,
    @FromStore(AppStoreIds.DebtsMutable) private val debtsWriteStore: MutableStore<String, Debt>,
    @FromStore(AppStoreIds.DebtPaymentsMutable)
    private val paymentsWriteStore: MutableStore<String, DebtPayment>,
    private val debtDao: DebtDao,
    private val paymentDao: DebtPaymentDao,
    private val accountRepository: AccountRepository,
) : DebtRepository {

    override fun debts(scope: CoroutineScope): ScreenDataStream<List<Debt>> = debtsStore.asScreenStream(
        key = Unit,
        cacheKey = AppCacheKeys.Debts.LIST,
        scope = scope,
        fetchPolicy = FetchPolicy.CACHE_ONLY,
        isEmpty = { it.isEmpty() },
    )

    // Repository-internal keyed detail store — a single debt as a ScreenDataStream.
    private val debtDetailStore = provideDebtDetailStore(debtDao)

    override fun debtDetail(id: String, scope: CoroutineScope): ScreenDataStream<Debt> =
        debtDetailStore.asScreenStream(
            key = id,
            cacheKey = AppCacheKeys.Debts.item(id),
            scope = scope,
            fetchPolicy = FetchPolicy.CACHE_ONLY,
        )

    override fun totalOwed(): Flow<Double> = debtDao.observeTotalOwed()

    override fun payments(debtId: String): Flow<List<DebtPayment>> =
        paymentDao.observeForDebt(debtId).map { rows -> rows.map { it.toDomain() } }

    override suspend fun upsert(debt: Debt) {
        debtsWriteStore.write(StoreWriteRequest.of<String, Debt, Any>(key = debt.id, value = debt))
    }

    override suspend fun delete(debtId: String) {
        paymentDao.deleteForDebt(debtId)
        debtsWriteStore.clear(debtId)
    }

    override suspend fun recordPayment(payment: DebtPayment) {
        paymentsWriteStore.write(
            StoreWriteRequest.of<String, DebtPayment, Any>(key = payment.id, value = payment),
        )
        // Reduce the debt balance (floored at 0) through the debt write store.
        debtDao.getById(payment.debtId)?.toDomain()?.let { debt ->
            val newBalance = (debt.balance - payment.amount).coerceAtLeast(0.0)
            debtsWriteStore.write(
                StoreWriteRequest.of<String, Debt, Any>(
                    key = debt.id,
                    value = debt.copy(balance = newBalance, updatedAtMs = payment.paidAtMs),
                ),
            )
        }
        // Cross-feature seam: a linked account is debited by the paid amount.
        payment.accountId?.let { accountId ->
            accountRepository.adjustBalance(accountId, -payment.amount, payment.paidAtMs)
        }
    }
}
