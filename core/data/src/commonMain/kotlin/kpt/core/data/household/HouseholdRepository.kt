/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.data.household

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.model.household.HouseholdHome
import kpt.core.model.household.HouseholdMember
import kpt.core.model.household.SharedExpense
import kpt.core.model.household.SharedExpenseConflict
import kpt.core.model.household.SplitKind

/**
 * A shared household, local-first with optional cloud sync (F8 — the MUTABLE write-sync archetype).
 *
 * Reads stream through the household / member / shared-expense Store5 stores; writes go through the
 * shared-expense MutableStore ([addSharedExpense]). When cloud sync is on, each write is mirrored to a
 * self-contained demo remote and reconciled by a named conflict resolver — the sync status + conflict
 * list surface that machinery. Fully usable with sync off (purely local).
 */
interface HouseholdRepository {

    /** The composed home read-model (household + members + balances + activity + sync status). */
    fun home(scope: CoroutineScope): ScreenDataStream<HouseholdHome>

    /**
     * Plain members flow of the current household — the paid-by picker options behind [home], for a
     * FORM that needs the values rather than a screen's load/empty/error states.
     */
    fun members(scope: CoroutineScope): Flow<List<HouseholdMember>>

    /** The current unresolved conflicts — the sync-settings list. */
    fun conflicts(scope: CoroutineScope): ScreenDataStream<List<SharedExpenseConflict>>

    /** Create the local household (with the current user as its OWNER member). */
    suspend fun createHousehold(name: String)

    /** Add a member to the current household. */
    suspend fun addMember(name: String)

    /** Log a shared expense via the MutableStore; mirrors to the remote when cloud sync is on. */
    suspend fun addSharedExpense(description: String, amount: Double, paidByMemberId: String, split: SplitKind)

    /** Turn cloud sync on (queues the local backlog + syncs) or off (back to local-only). */
    suspend fun setCloudSync(enabled: Boolean)

    /** Mirror every pending expense to the remote now. */
    suspend fun syncNow()

    /** Resolve one conflict: keep the local ("mine") value, or adopt the remote ("theirs") one. */
    suspend fun resolveConflict(expenseId: String, keepMine: Boolean)

    /** Current shared expenses of the household, one-shot (test + drain helper). */
    suspend fun currentExpenses(): List<SharedExpense>
}
