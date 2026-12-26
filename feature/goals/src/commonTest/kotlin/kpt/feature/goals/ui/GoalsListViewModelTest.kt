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
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kpt.core.base.store.screen.ScreenState
import kpt.core.model.goals.goalProgressOf
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class GoalsListViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun noGoalsProducesEmptyScreenState() = runTest {
        val vm = GoalsListViewModel(FakeGoalRepository())
        vm.goals.state.test {
            var s = awaitItem()
            while (s is ScreenState.Loading) s = awaitItem()
            assertEquals(ScreenState.Empty, s)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun goalsProduceContentAndSavedFolds() = runTest {
        val repo = FakeGoalRepository()
        repo.seedGoals(
            sampleGoal(id = "emergency", name = "Emergency Fund", targetAmount = 10_000.0),
            sampleGoal(id = "laptop", name = "New Laptop", targetAmount = 1_800.0),
        )
        repo.seedContributions(
            sampleContribution(id = "c1", goalId = "emergency", amount = 6_500.0),
            sampleContribution(id = "c2", goalId = "laptop", amount = 1_800.0),
        )
        val vm = GoalsListViewModel(repo)

        vm.goals.state.test {
            var s = awaitItem()
            while (s !is ScreenState.Content<GoalsListUiState>) s = awaitItem()
            assertEquals(2, s.data.goals.size)
            cancelAndIgnoreRemainingEvents()
        }
        vm.savedByGoal.test {
            var saved = awaitItem()
            while (saved.isEmpty()) saved = awaitItem()
            assertEquals(6_500.0, saved["emergency"])
            assertEquals(1_800.0, saved["laptop"])
            cancelAndIgnoreRemainingEvents()
        }
        vm.totalSaved.test {
            var total = awaitItem()
            while (total == 0.0) total = awaitItem()
            assertEquals(8_300.0, total)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun goalProgressComputesFractionAndReached() {
        val emergency = sampleGoal(id = "emergency", targetAmount = 10_000.0)
        val laptop = sampleGoal(id = "laptop", targetAmount = 1_800.0)
        val now = emergency.createdAtMs + 1L

        val partial = goalProgressOf(emergency, saved = 6_500.0, nowMs = now)
        assertEquals(0.65, partial.fraction)
        assertEquals(3_500.0, partial.remaining)
        assertFalse(partial.isReached)

        val done = goalProgressOf(laptop, saved = 1_800.0, nowMs = now)
        assertTrue(done.isReached)
        assertEquals(0.0, done.remaining)
    }
}
