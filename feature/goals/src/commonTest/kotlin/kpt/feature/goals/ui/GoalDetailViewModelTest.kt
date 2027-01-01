/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.goals.ui

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kpt.core.base.store.screen.ScreenState
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class GoalDetailViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun contentCarriesGoalSavedAndContributions() = runTest {
        val repo = FakeGoalRepository()
        repo.seedGoals(sampleGoal(id = "emergency", name = "Emergency Fund", targetAmount = 10_000.0))
        repo.seedContributions(
            sampleContribution(id = "c1", goalId = "emergency", amount = 4_000.0),
            sampleContribution(id = "c2", goalId = "emergency", amount = 2_500.0),
        )
        val vm = GoalDetailViewModel(repo, goalId = "emergency")

        vm.goal.state.test {
            var s = awaitItem()
            while (s !is ScreenState.Content<GoalDetailUiState>) s = awaitItem()
            assertEquals("Emergency Fund", s.data.goal.name)
            cancelAndIgnoreRemainingEvents()
        }
        vm.saved.test {
            var saved = awaitItem()
            while (saved == 0.0) saved = awaitItem()
            assertEquals(6_500.0, saved)
            cancelAndIgnoreRemainingEvents()
        }
        vm.contributions.test {
            var rows = awaitItem()
            while (rows.isEmpty()) rows = awaitItem()
            assertEquals(2, rows.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun deleteRemovesTheGoal() = runTest {
        val repo = FakeGoalRepository()
        repo.seedGoals(sampleGoal(id = "emergency"))
        val vm = GoalDetailViewModel(repo, goalId = "emergency")

        vm.delete()
        advanceUntilIdle()

        assertEquals("emergency", repo.lastDeleted)
        // The goal is gone from the backing store.
        vm.goal.state.test {
            var s = awaitItem()
            while (s is ScreenState.Loading) s = awaitItem()
            assertEquals(ScreenState.Empty, s)
            cancelAndIgnoreRemainingEvents()
        }
        assertNull(repo.lastUpsert)
    }
}
