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
import kpt.core.database.investments.entity.QuoteEntity

/** Room DAO for the cached price feed (F6) — the NETWORK_WITH_CACHE source-of-truth. */
@DbDao
@Dao
interface QuoteDao {
    /** Cached quotes for a set of symbols, reactive. */
    @Query("SELECT * FROM money_quotes WHERE symbol IN (:symbols)")
    fun observeForSymbols(symbols: List<String>): Flow<List<QuoteEntity>>

    /** Insert or replace a batch of quotes (one atomic cache write). */
    @Upsert
    suspend fun upsertAll(quotes: List<QuoteEntity>)

    /** Wipe all cached quotes (logout / cache clear). */
    @Query("DELETE FROM money_quotes")
    suspend fun clear()
}
