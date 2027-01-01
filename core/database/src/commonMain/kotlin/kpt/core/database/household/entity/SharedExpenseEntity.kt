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
import kpt.core.model.household.SplitKind
import kpt.core.model.household.SyncState

/**
 * Persistent row for a shared expense (F8) — the MUTABLE write-sync archetype's local source of truth.
 * The write store commits here first, then mirrors to the demo remote; `syncState` records whether that
 * mirror landed. `split` + `syncState` use the
 * [kpt.core.database.household.converter.HouseholdTypeConverters]. Mirrors
 * [kpt.core.model.household.SharedExpense].
 */
@DbEntity
@Entity(tableName = "money_shared_expenses")
data class SharedExpenseEntity(
    /** Client-generated id. Primary key, and the sync key. */
    @PrimaryKey
    val id: String,
    /** The household this expense belongs to. */
    val householdId: String,
    /** What it was for. */
    val description: String,
    /** The total amount paid. */
    val amount: Double,
    /** The member who paid. */
    val paidByMemberId: String,
    /** How it is split. */
    val split: SplitKind,
    /** When it happened (epoch ms). */
    val occurredAtMs: Long,
    /** This write's sync state. */
    val syncState: SyncState,
    /** Last-updated time (epoch ms) — the last-writer-wins tiebreak. */
    val updatedAtMs: Long,
    /** The remote ("theirs") amount while in CONFLICT; null otherwise. */
    val conflictRemoteAmount: Double? = null,
)
