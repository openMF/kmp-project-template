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
 * Persistent row for a portfolio holding (F6). Stored locally only; the live price joins in-domain
 * from the networked quote feed. Mirrors [kpt.core.model.investments.Holding].
 */
@DbEntity
@Entity(tableName = "money_holdings")
data class HoldingEntity(
    /** Client-generated UUID. Primary key. */
    @PrimaryKey
    val id: String,
    /** Price-feed id (CoinGecko coin id). */
    val symbol: String,
    /** Display name. */
    val name: String,
    /** Units held. */
    val quantity: Double,
    /** Cost per unit when bought. */
    val costBasisPerUnit: Double,
    /** Epoch millis of the purchase. */
    val purchaseDateMs: Long,
    /** Epoch millis when added. */
    val createdAtMs: Long,
    /** Epoch millis of the most recent edit. */
    val updatedAtMs: Long,
)
