/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.household.ui

import kpt.core.model.household.Household
import kpt.core.model.household.HouseholdHome
import kpt.core.model.household.HouseholdMember
import kpt.core.model.household.MemberRole
import kpt.core.model.household.SharedExpense
import kpt.core.model.household.SplitKind
import kpt.core.model.household.SyncState
import kpt.core.model.household.memberBalancesOf
import kpt.core.model.household.syncStatusOf

internal object HouseholdFixtures {

    val alice = HouseholdMember("m-alice", "h1", "Alice", MemberRole.OWNER, joinedAtMs = 0L)
    val bob = HouseholdMember("m-bob", "h1", "Bob", MemberRole.MEMBER, joinedAtMs = 1L)
    val members = listOf(alice, bob)

    fun expense(
        id: String = "e1",
        amount: Double = 100.0,
        paidBy: String = alice.id,
        split: SplitKind = SplitKind.EQUAL,
        syncState: SyncState = SyncState.SYNCED,
        conflictRemoteAmount: Double? = null,
    ) = SharedExpense(
        id = id,
        householdId = "h1",
        description = "Dinner",
        amount = amount,
        paidByMemberId = paidBy,
        split = split,
        occurredAtMs = 0L,
        syncState = syncState,
        updatedAtMs = 0L,
        conflictRemoteAmount = conflictRemoteAmount,
    )

    fun home(
        cloudSyncEnabled: Boolean = false,
        expenses: List<SharedExpense> = listOf(expense()),
    ): HouseholdHome {
        val household = Household("h1", "Flat 3B", "ABC123", cloudSyncEnabled, createdAtMs = 0L)
        return HouseholdHome(
            household = household,
            members = members,
            balances = memberBalancesOf(members, expenses),
            expenses = expenses,
            syncStatus = syncStatusOf(cloudSyncEnabled, expenses, lastSyncedMs = null),
        )
    }

    val emptyHome = HouseholdHome(
        household = null,
        members = emptyList(),
        balances = emptyList(),
        expenses = emptyList(),
        syncStatus = syncStatusOf(cloudSyncEnabled = false, expenses = emptyList(), lastSyncedMs = null),
    )
}
