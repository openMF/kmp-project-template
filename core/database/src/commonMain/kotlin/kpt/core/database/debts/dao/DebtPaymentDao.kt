/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.database.debts.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow
import kpt.core.base.database.annotation.DbDao
import kpt.core.database.debts.entity.DebtPaymentEntity

/** Room DAO for debt payments (F4). Per-debt history + append-only inserts. */
@DbDao
@Dao
interface DebtPaymentDao {
    /** Payments for one debt, newest first. */
    @Query("SELECT * FROM money_debt_payments WHERE debtId = :debtId ORDER BY paidAtMs DESC")
    fun observeForDebt(debtId: String): Flow<List<DebtPaymentEntity>>

    /** All payments, newest first (for the write store's reader contract). */
    @Query("SELECT * FROM money_debt_payments ORDER BY paidAtMs DESC")
    fun observeAll(): Flow<List<DebtPaymentEntity>>

    /** Insert a payment. */
    @Insert
    suspend fun insert(payment: DebtPaymentEntity)

    /** Delete all payments for a debt (when the debt is deleted). */
    @Query("DELETE FROM money_debt_payments WHERE debtId = :debtId")
    suspend fun deleteForDebt(debtId: String)

    /** Null out a deleted account's link on payments (keeps history, drops the seam). */
    @Query("UPDATE money_debt_payments SET accountId = NULL WHERE accountId = :accountId")
    suspend fun clearAccountLink(accountId: String)

    /** Wipe all payments (logout / cache clear). */
    @Query("DELETE FROM money_debt_payments")
    suspend fun clear()
}
