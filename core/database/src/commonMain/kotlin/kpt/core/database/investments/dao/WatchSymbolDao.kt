/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.database.investments.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow
import kpt.core.base.database.annotation.DbDao
import kpt.core.database.investments.entity.WatchSymbolEntity

/** Room DAO for watchlist symbols (F6). Reactive list; upsert + delete writes. */
@DbDao
@Dao
interface WatchSymbolDao {
    /** All watched symbols, newest first. */
    @Query("SELECT * FROM money_watch_symbols ORDER BY createdAtMs DESC")
    fun observeAll(): Flow<List<WatchSymbolEntity>>

    /** All watched symbols, one-shot (symbol-set read for the price fetch). */
    @Query("SELECT * FROM money_watch_symbols")
    suspend fun getAll(): List<WatchSymbolEntity>

    /** Insert or replace a watched symbol. */
    @Upsert
    suspend fun upsert(symbol: WatchSymbolEntity)

    /** Remove a watched symbol by id. */
    @Query("DELETE FROM money_watch_symbols WHERE id = :id")
    suspend fun deleteById(id: String)

    /** Wipe the watchlist (logout / cache clear). */
    @Query("DELETE FROM money_watch_symbols")
    suspend fun clear()
}
