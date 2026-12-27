/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.database.investments.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import kpt.core.base.database.annotation.DbEntity

/**
 * Persistent row for a watchlist symbol (F6) — a tracked symbol with no position. Local only.
 * Mirrors [kpt.core.model.investments.WatchSymbol].
 */
@DbEntity
@Entity(tableName = "money_watch_symbols")
data class WatchSymbolEntity(
    /** Client-generated UUID. Primary key. */
    @PrimaryKey
    val id: String,
    /** Price-feed id (CoinGecko coin id). */
    val symbol: String,
    /** Display name. */
    val name: String,
    /** Epoch millis when added. */
    val createdAtMs: Long,
)
