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

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class EditGoalViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun blankNameOrTargetIsNotSubmittable() {
        val vm = EditGoalViewModel(FakeGoalRepository(), goalId = null)
        assertFalse(vm.canSave)
        vm.onNameChange("Emergency Fund")
        assertFalse(vm.canSave) // target still blank
        vm.onTargetChange("0")
        assertFalse(vm.canSave) // target must be positive
        vm.onTargetChange("10000")
        assertTrue(vm.canSave)
    }

    @Test
    fun saveUpsertsTheGoal() = runTest {
        val repo = FakeGoalRepository()
        val vm = EditGoalViewModel(repo, goalId = null)

        vm.onNameChange("New Laptop")
        vm.onTargetChange("1,800")
        vm.onTargetDateChange("2027-06-01")
        vm.save()
        advanceUntilIdle()

        val written = repo.lastUpsert
        assertEquals("New Laptop", written?.name)
        assertEquals(1_800.0, written?.targetAmount)
        assertTrue((written?.targetDateMs ?: 0L) > 0L)
    }
}
