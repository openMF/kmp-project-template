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
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow
import kpt.core.base.database.annotation.DbDao
import kpt.core.database.debts.entity.DebtEntity

/** Room DAO for debts (F4). Reactive list + single reads; upsert + delete writes. */
@DbDao
@Dao
interface DebtDao {
    /** All debts, newest first (the list reorders by strategy in-domain). */
    @Query("SELECT * FROM money_debts ORDER BY createdAtMs DESC")
    fun observeAll(): Flow<List<DebtEntity>>

    /** One debt by id, reactive; null when absent/deleted. */
    @Query("SELECT * FROM money_debts WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<DebtEntity?>

    /** One debt by id, one-shot (form hydrate + payment balance read). */
    @Query("SELECT * FROM money_debts WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): DebtEntity?

    /** Total owed across all debts (the list hero). */
    @Query("SELECT COALESCE(SUM(balance), 0.0) FROM money_debts")
    fun observeTotalOwed(): Flow<Double>

    /** Insert or replace a debt. */
    @Upsert
    suspend fun upsert(debt: DebtEntity)

    /** Delete a debt by id. */
    @Query("DELETE FROM money_debts WHERE id = :id")
    suspend fun deleteById(id: String)

    /** Wipe all debts (logout / cache clear). */
    @Query("DELETE FROM money_debts")
    suspend fun clear()
}
