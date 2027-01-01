/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.database.household.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import kpt.core.base.database.annotation.DbEntity

/**
 * Persistent row for a shared household (F8). Stored locally; cloud sync (when enabled) mirrors the
 * shared-expense writes, not this record. Mirrors [kpt.core.model.household.Household].
 */
@DbEntity
@Entity(tableName = "money_households")
data class HouseholdEntity(
    /** Client-generated id. Primary key. */
    @PrimaryKey
    val id: String,
    /** Display name. */
    val name: String,
    /** Shareable join code. */
    val inviteCode: String,
    /** Whether cloud sync is on. */
    val cloudSyncEnabled: Boolean,
    /** Creation time (epoch ms). */
    val createdAtMs: Long,
)
