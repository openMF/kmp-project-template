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

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kpt.core.base.store.screen.ScreenState
import kpt.core.model.household.SharedExpenseConflict
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SyncSettingsViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun toggleSyncNowAndResolveDelegateToTheRepository() = runTest {
        val repo = FakeHouseholdRepository(HouseholdFixtures.home())
        val vm = SyncSettingsViewModel(repo)

        vm.setCloudSync(true)
        vm.syncNow()
        vm.resolveConflict("e1", keepMine = false)
        advanceUntilIdle()

        assertEquals(true, repo.cloudSyncSetTo)
        assertEquals(1, repo.syncNowCount)
        assertTrue(repo.resolved.contains("e1" to false))
    }

    @Test
    fun conflictsStreamCarriesContent() = runTest {
        val repo = FakeHouseholdRepository(HouseholdFixtures.home())
        val conflict = SharedExpenseConflict(
            expenseId = "e1",
            description = "Dinner",
            mineAmount = 40.0,
            theirsAmount = 55.0,
        )
        repo.setConflicts(listOf(conflict))
        val vm = SyncSettingsViewModel(repo)

        vm.conflicts.state.test {
            var s = awaitItem()
            while (s !is ScreenState.Content<List<SharedExpenseConflict>> || s.data.isEmpty()) s = awaitItem()
            assertEquals(1, s.data.size)
            assertEquals(55.0, s.data.first().theirsAmount)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
