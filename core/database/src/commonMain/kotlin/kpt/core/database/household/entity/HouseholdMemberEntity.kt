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
import kpt.core.model.household.MemberRole

/**
 * Persistent row for a household member (F8). Stored locally. `role` uses the
 * [kpt.core.database.household.converter.HouseholdTypeConverters]. Mirrors
 * [kpt.core.model.household.HouseholdMember].
 */
@DbEntity
@Entity(tableName = "money_household_members")
data class HouseholdMemberEntity(
    /** Client-generated id. Primary key. */
    @PrimaryKey
    val id: String,
    /** The household this member belongs to. */
    val householdId: String,
    /** Display name. */
    val name: String,
    /** Role within the household. */
    val role: MemberRole,
    /** Join time (epoch ms). */
    val joinedAtMs: Long,
)
