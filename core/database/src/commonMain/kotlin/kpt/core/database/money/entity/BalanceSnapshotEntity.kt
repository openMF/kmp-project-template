/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.database.money.entity

import androidx.room3.Entity
import androidx.room3.Index
import androidx.room3.PrimaryKey
import kpt.core.base.database.annotation.DbEntity

/**
 * Persistent row for one recorded balance of an [AccountEntity] at a point in time.
 *
 * Append-only history, stored locally only. Indexed by `accountId` so a single
 * account's trend query and the deletion-on-account-removal are cheap. Mirrors
 * [kpt.core.model.money.BalanceSnapshot]; mapping lives in `core/store/money/`.
 */
@DbEntity
@Entity(
    tableName = "money_balance_snapshots",
    indices = [Index(value = ["accountId"])],
)
data class BalanceSnapshotEntity(
    /** Client-generated UUID. Primary key. */
    @PrimaryKey
    val id: String,
    /** The owning [AccountEntity.id]. */
    val accountId: String,
    /** The account balance recorded at [recordedAtMs]. */
    val amount: Double,
    /** Epoch millis when this balance was recorded. */
    val recordedAtMs: Long,
)
