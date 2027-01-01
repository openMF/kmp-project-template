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

@OptIn(ExperimentalCoroutinesApi::class)
class DebtDetailViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun contentCarriesTheDebtAndPayments() = runTest {
        val repo = FakeDebtRepository()
        repo.seedDebts(sampleDebt(id = "car", name = "Car Loan"))
        repo.recordPayment(samplePayment(id = "p1", debtId = "car", amount = 450.0))
        val vm = DebtDetailViewModel(repo, debtId = "car")

        vm.debt.state.test {
            var s = awaitItem()
            while (s !is ScreenState.Content<DebtDetailUiState>) s = awaitItem()
            assertEquals("Car Loan", s.data.debt.name)
            cancelAndIgnoreRemainingEvents()
        }
        vm.payments.test {
            var rows = awaitItem()
            while (rows.isEmpty()) rows = awaitItem()
            assertEquals(1, rows.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun deleteRemovesTheDebt() = runTest {
        val repo = FakeDebtRepository()
        repo.seedDebts(sampleDebt(id = "car"))
        val vm = DebtDetailViewModel(repo, debtId = "car")

        vm.delete()
        advanceUntilIdle()

        assertEquals("car", repo.lastDeleted)
    }
}
