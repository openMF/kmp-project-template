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

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kpt.core.model.household.SplitKind
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AddSharedExpenseViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun canSaveRequiresAmountDescriptionAndPayer() {
        val vm = AddSharedExpenseViewModel(FakeHouseholdRepository(HouseholdFixtures.home()))
        assertFalse(vm.canSave)
        vm.onAmountChange("12.50")
        vm.onDescriptionChange("Pizza")
        assertFalse(vm.canSave) // no payer yet
        vm.onPaidByChange(HouseholdFixtures.alice.id)
        assertTrue(vm.canSave)
    }

    @Test
    fun saveRecordsTheExpenseThroughTheRepository() = runTest {
        val repo = FakeHouseholdRepository(HouseholdFixtures.home())
        val vm = AddSharedExpenseViewModel(repo)

        vm.onAmountChange("30")
        vm.onDescriptionChange("Groceries")
        vm.onPaidByChange(HouseholdFixtures.bob.id)
        vm.onSplitChange(SplitKind.OTHERS)
        vm.save()
        advanceUntilIdle()

        val recorded = repo.lastExpense
        assertEquals("Groceries", recorded?.description)
        assertEquals(30.0, recorded?.amount)
        assertEquals(HouseholdFixtures.bob.id, recorded?.paidByMemberId)
        assertEquals(SplitKind.OTHERS, recorded?.split)
    }

    @Test
    fun saveIsNoOpWhenInvalid() = runTest {
        val repo = FakeHouseholdRepository(HouseholdFixtures.home())
        val vm = AddSharedExpenseViewModel(repo)

        vm.onAmountChange("0")
        vm.onDescriptionChange("")
        vm.save()
        advanceUntilIdle()
        assertEquals(null, repo.lastExpense)
    }
}
