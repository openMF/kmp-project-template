/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.store.household

import kpt.core.model.household.SharedExpense
import kpt.core.model.household.SplitKind
import kpt.core.model.household.SyncState
import kpt.core.store.household.impl.SharedExpenseConflictResolver
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SharedExpenseConflictResolverTest {

    private val resolver = SharedExpenseConflictResolver()

    private fun expense(amount: Double, description: String = "Dinner") = SharedExpense(
        id = "e1",
        householdId = "h1",
        description = description,
        amount = amount,
        paidByMemberId = "m1",
        split = SplitKind.EQUAL,
        occurredAtMs = 0L,
        syncState = SyncState.PENDING,
        updatedAtMs = 0L,
    )

    @Test
    fun matchingServerEchoIsNotADivergence() {
        val value = expense(amount = 50.0)
        val resolution = resolver.resolve(server = value, client = value)
        assertFalse(resolution.diverged)
        assertEquals(50.0, resolution.value.amount)
    }

    @Test
    fun aDifferentAmountDivergesAndClientWins() {
        val server = expense(amount = 55.0)
        val client = expense(amount = 40.0)
        val resolution = resolver.resolve(server = server, client = client)
        assertTrue(resolution.diverged)
        // ClientWins keeps the local value authoritative (offline-first).
        assertEquals(40.0, resolution.value.amount)
    }

    @Test
    fun aDifferentDescriptionAlsoDiverges() {
        val resolution = resolver.resolve(
            server = expense(amount = 50.0, description = "Taxi"),
            client = expense(amount = 50.0, description = "Dinner"),
        )
        assertTrue(resolution.diverged)
    }
}
