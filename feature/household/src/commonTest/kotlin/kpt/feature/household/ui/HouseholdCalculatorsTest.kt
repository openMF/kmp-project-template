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

import kpt.core.model.household.SplitKind
import kpt.core.model.household.SyncState
import kpt.core.model.household.memberBalancesOf
import kpt.core.model.household.syncStatusOf
import kpt.core.model.household.totalSharedSpendOf
import kotlin.test.Test
import kotlin.test.assertEquals

class HouseholdCalculatorsTest {

    @Test
    fun equalSplitSharesAcrossEveryMemberIncludingPayer() {
        val expenses = listOf(HouseholdFixtures.expense(amount = 100.0, split = SplitKind.EQUAL))
        val balances = memberBalancesOf(HouseholdFixtures.members, expenses).associate { it.member.id to it.net }
        // $100 split 2 ways (share $50): payer Alice +100 -50 = +50; Bob -50.
        assertEquals(50.0, balances[HouseholdFixtures.alice.id])
        assertEquals(-50.0, balances[HouseholdFixtures.bob.id])
    }

    @Test
    fun othersSplitExcludesThePayer() {
        val expenses = listOf(HouseholdFixtures.expense(amount = 100.0, split = SplitKind.OTHERS))
        val balances = memberBalancesOf(HouseholdFixtures.members, expenses).associate { it.member.id to it.net }
        // $100 owed by the OTHERS only (just Bob): Alice +100 (fully owed back); Bob -100.
        assertEquals(100.0, balances[HouseholdFixtures.alice.id])
        assertEquals(-100.0, balances[HouseholdFixtures.bob.id])
    }

    @Test
    fun totalSharedSpendSumsEveryExpense() {
        val expenses = listOf(
            HouseholdFixtures.expense(id = "a", amount = 40.0),
            HouseholdFixtures.expense(id = "b", amount = 60.0),
        )
        assertEquals(100.0, totalSharedSpendOf(expenses))
    }

    @Test
    fun syncStatusCountsPendingAndConflicts() {
        val expenses = listOf(
            HouseholdFixtures.expense(id = "a", syncState = SyncState.PENDING),
            HouseholdFixtures.expense(id = "b", syncState = SyncState.CONFLICT),
            HouseholdFixtures.expense(id = "c", syncState = SyncState.SYNCED),
        )
        val status = syncStatusOf(cloudSyncEnabled = true, expenses = expenses, lastSyncedMs = 123L)
        assertEquals(1, status.pendingCount)
        assertEquals(1, status.conflictCount)
        assertEquals(123L, status.lastSyncedMs)
    }
}
