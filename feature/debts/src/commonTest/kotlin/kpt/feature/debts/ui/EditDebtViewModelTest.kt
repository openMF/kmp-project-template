/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.debts.ui

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kpt.core.model.debts.DebtKind
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class EditDebtViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun incompleteFormIsNotSubmittable() {
        val vm = EditDebtViewModel(FakeDebtRepository(), debtId = null)
        assertFalse(vm.canSave)
        vm.onNameChange("Car Loan")
        assertFalse(vm.canSave)
        vm.onBalanceChange("12400")
        vm.onAprChange("6.5")
        assertFalse(vm.canSave) // minimum payment still blank
        vm.onMinPaymentChange("450")
        assertTrue(vm.canSave)
    }

    @Test
    fun saveUpsertsDebtAndSetsOriginalBalanceOnAdd() = runTest {
        val repo = FakeDebtRepository()
        val vm = EditDebtViewModel(repo, debtId = null)

        vm.onNameChange("Car Loan")
        vm.onKindChange(DebtKind.LOAN)
        vm.onBalanceChange("12,400")
        vm.onAprChange("6.5")
        vm.onMinPaymentChange("450")
        vm.save()
        advanceUntilIdle()

        val written = repo.lastUpsert
        assertEquals("Car Loan", written?.name)
        assertEquals(DebtKind.LOAN, written?.kind)
        assertEquals(12_400.0, written?.balance)
        assertEquals(6.5, written?.apr)
        assertEquals(450.0, written?.minimumPayment)
        // On add, the starting principal equals the entered balance.
        assertEquals(12_400.0, written?.originalBalance)
    }
}
