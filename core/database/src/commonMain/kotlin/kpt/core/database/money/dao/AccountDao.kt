/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.database.money.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow
import kpt.core.base.database.annotation.DbDao
import kpt.core.database.money.entity.AccountEntity

/**
 * Data-access object for the `money_accounts` table.
 *
 * Reads are reactive [Flow]s; writes are `suspend`. Standard Room 3 KMP shape.
 * The natural sort order groups by [AccountEntity.kind] then name so the list screen
 * can render accounts grouped by kind.
 *
 * Net worth is computed IN SQL ([observeNetWorth]) so the whole set folds in one reactive
 * query: liability kinds (`LOAN`, stored as the enum name) subtract, assets add. The
 * `CASE` reasons about [AccountEntity.kind] directly — there is no stored liability flag.
 */
@DbDao
@Dao
interface AccountDao {

    /** Observe all accounts, grouped by kind then name. Emits on every change. */
    @Query("SELECT * FROM money_accounts ORDER BY kind ASC, name ASC")
    fun observeAll(): Flow<List<AccountEntity>>

    /** Observe a single account by [id]. Emits `null` if it has been deleted. */
    @Query("SELECT * FROM money_accounts WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<AccountEntity?>

    /** One-shot read for non-reactive callers (mappers, tests, migrations). */
    @Query("SELECT * FROM money_accounts WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): AccountEntity?

    /** Reactive account count — used by the list header. */
    @Query("SELECT COUNT(*) FROM money_accounts")
    fun count(): Flow<Int>

    /**
     * Reactive net worth: assets add their balance, liabilities (`LOAN`) subtract it.
     * `COALESCE(..., 0.0)` keeps an empty table at zero rather than null.
     */
    @Query(
        "SELECT COALESCE(SUM(CASE WHEN kind = 'LOAN' THEN -currentBalance ELSE currentBalance END), 0.0) " +
            "FROM money_accounts",
    )
    fun observeNetWorth(): Flow<Double>

    /** Reactive sum of asset balances (everything that is not a `LOAN`). */
    @Query("SELECT COALESCE(SUM(currentBalance), 0.0) FROM money_accounts WHERE kind != 'LOAN'")
    fun observeTotalAssets(): Flow<Double>

    /** Reactive sum of liability balances (`LOAN` kinds). */
    @Query("SELECT COALESCE(SUM(currentBalance), 0.0) FROM money_accounts WHERE kind = 'LOAN'")
    fun observeTotalLiabilities(): Flow<Double>

    /** Insert-or-replace. The `id` is the primary key, so re-saving overwrites. */
    @Upsert(entity = AccountEntity::class)
    suspend fun upsert(entity: AccountEntity)

    /** Update just the balance of an account (used when a new snapshot is recorded). No-op if absent. */
    @Query("UPDATE money_accounts SET currentBalance = :amount, updatedAtMs = :updatedAtMs WHERE id = :id")
    suspend fun updateBalance(id: String, amount: Double, updatedAtMs: Long)

    /** Remove an account by [id]. No-op if absent. Its snapshots are removed separately. */
    @Query("DELETE FROM money_accounts WHERE id = :id")
    suspend fun deleteById(id: String)

    /** Clears every row. Called on logout via `StoreCacheManager.clearAll()` and the store's `deleteAll`. */
    @Query("DELETE FROM money_accounts")
    suspend fun deleteAll()
}
