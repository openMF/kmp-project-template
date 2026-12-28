/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
@file:OptIn(kpt.core.base.store.screen.ExperimentalScreenDataStreamTestingApi::class)

package kpt.feature.household.ui

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.screen.screenDataStreamForTesting
import kpt.core.data.household.HouseholdRepository
import kpt.core.model.household.HouseholdHome
import kpt.core.model.household.HouseholdMember
import kpt.core.model.household.SharedExpense
import kpt.core.model.household.SharedExpenseConflict
import kpt.core.model.household.SplitKind

/** In-memory [HouseholdRepository] for feature-level VM tests. Records the write calls for assertions. */
internal class FakeHouseholdRepository(initialHome: HouseholdHome) : HouseholdRepository {

    private val homeState = MutableStateFlow(initialHome)
    private val conflictsState = MutableStateFlow<List<SharedExpenseConflict>>(emptyList())

    var createdName: String? = null
        private set
    var lastMemberName: String? = null
        private set
    var lastExpense: AddedExpense? = null
        private set
    var cloudSyncSetTo: Boolean? = null
        private set
    var syncNowCount: Int = 0
        private set
    val resolved: MutableList<Pair<String, Boolean>> = mutableListOf()

    fun setHome(home: HouseholdHome) {
        homeState.value = home
    }

    fun setConflicts(items: List<SharedExpenseConflict>) {
        conflictsState.value = items
    }

    override fun home(scope: CoroutineScope): ScreenDataStream<HouseholdHome> =
        screenDataStreamForTesting(homeState.map { ScreenState.Content(it) })

    override fun members(scope: CoroutineScope): Flow<List<HouseholdMember>> =
        homeState.map { it.members }

    override fun conflicts(scope: CoroutineScope): ScreenDataStream<List<SharedExpenseConflict>> =
        screenDataStreamForTesting(conflictsState.map { ScreenState.Content(it) })

    override suspend fun createHousehold(name: String) {
        createdName = name
    }

    override suspend fun addMember(name: String) {
        lastMemberName = name
    }

    override suspend fun addSharedExpense(
        description: String,
        amount: Double,
        paidByMemberId: String,
        split: SplitKind,
    ) {
        lastExpense = AddedExpense(description, amount, paidByMemberId, split)
    }

    override suspend fun setCloudSync(enabled: Boolean) {
        cloudSyncSetTo = enabled
    }

    override suspend fun syncNow() {
        syncNowCount++
    }

    override suspend fun resolveConflict(expenseId: String, keepMine: Boolean) {
        resolved += expenseId to keepMine
    }

    override suspend fun currentExpenses(): List<SharedExpense> = homeState.value.expenses

    /** A recorded [addSharedExpense] call. */
    data class AddedExpense(
        val description: String,
        val amount: Double,
        val paidByMemberId: String,
        val split: SplitKind,
    )
}
