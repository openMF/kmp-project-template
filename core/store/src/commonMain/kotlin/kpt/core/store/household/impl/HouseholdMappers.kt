/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.store.household.impl

import kpt.core.database.household.entity.HouseholdEntity
import kpt.core.database.household.entity.HouseholdMemberEntity
import kpt.core.database.household.entity.SharedExpenseEntity
import kpt.core.model.household.Household
import kpt.core.model.household.HouseholdMember
import kpt.core.model.household.SharedExpense

/** Entity → domain for a household (F8). */
fun HouseholdEntity.toDomain(): Household = Household(
    id = id,
    name = name,
    inviteCode = inviteCode,
    cloudSyncEnabled = cloudSyncEnabled,
    createdAtMs = createdAtMs,
)

/** Domain → entity for a household (F8). */
fun Household.toEntity(): HouseholdEntity = HouseholdEntity(
    id = id,
    name = name,
    inviteCode = inviteCode,
    cloudSyncEnabled = cloudSyncEnabled,
    createdAtMs = createdAtMs,
)

/** Entity → domain for a household member (F8). */
fun HouseholdMemberEntity.toDomain(): HouseholdMember = HouseholdMember(
    id = id,
    householdId = householdId,
    name = name,
    role = role,
    joinedAtMs = joinedAtMs,
)

/** Domain → entity for a household member (F8). */
fun HouseholdMember.toEntity(): HouseholdMemberEntity = HouseholdMemberEntity(
    id = id,
    householdId = householdId,
    name = name,
    role = role,
    joinedAtMs = joinedAtMs,
)

/** Entity → domain for a shared expense (F8). */
fun SharedExpenseEntity.toDomain(): SharedExpense = SharedExpense(
    id = id,
    householdId = householdId,
    description = description,
    amount = amount,
    paidByMemberId = paidByMemberId,
    split = split,
    occurredAtMs = occurredAtMs,
    syncState = syncState,
    updatedAtMs = updatedAtMs,
    conflictRemoteAmount = conflictRemoteAmount,
)

/** Domain → entity for a shared expense (F8). */
fun SharedExpense.toEntity(): SharedExpenseEntity = SharedExpenseEntity(
    id = id,
    householdId = householdId,
    description = description,
    amount = amount,
    paidByMemberId = paidByMemberId,
    split = split,
    occurredAtMs = occurredAtMs,
    syncState = syncState,
    updatedAtMs = updatedAtMs,
    conflictRemoteAmount = conflictRemoteAmount,
)
