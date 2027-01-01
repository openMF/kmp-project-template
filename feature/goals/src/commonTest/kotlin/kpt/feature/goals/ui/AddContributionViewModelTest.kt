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
class AddContributionViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun blankAmountIsNotSubmittable() {
        val vm = AddContributionViewModel(FakeGoalRepository(), FakeAccountRepositoryStub(), goalId = "g")
        assertFalse(vm.canSave)
        vm.onAmountChange("0")
        assertFalse(vm.canSave)
        vm.onAmountChange("250")
        assertTrue(vm.canSave)
    }

    @Test
    fun saveRecordsContributionCarryingTheLinkedAccount() = runTest {
        val repo = FakeGoalRepository()
        val vm = AddContributionViewModel(repo, FakeAccountRepositoryStub(), goalId = "goal-vacation")

        vm.onAmountChange("550")
        vm.onAccountChange("acct-savings-01")
        vm.save()
        advanceUntilIdle()

        val recorded = repo.lastContribution
        assertEquals("goal-vacation", recorded?.goalId)
        assertEquals(550.0, recorded?.amount)
        // The linked source account rides along so the repository can debit it (the seam).
        assertEquals("acct-savings-01", recorded?.accountId)
    }
}
