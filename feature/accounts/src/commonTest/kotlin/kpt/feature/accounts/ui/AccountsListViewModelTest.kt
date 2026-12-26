/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.accounts.ui

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kpt.core.base.store.screen.ScreenState
import kpt.core.model.money.AccountKind
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class AccountsListViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun emptyRepositoryProducesEmptyScreenState() = runTest {
        val repo = FakeAccountRepository()
        val vm = AccountsListViewModel(repo)

        vm.accounts.state.test {
            var current = awaitItem()
            while (current is ScreenState.Loading) current = awaitItem()
            assertEquals(ScreenState.Empty, current)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun accountsProduceContentWithDerivedNetWorthAssetsAndLiabilities() = runTest {
        val repo = FakeAccountRepository()
        repo.upsert(sampleAccount(id = "bank", kind = AccountKind.BANK, currentBalance = 4_000.0))
        repo.upsert(sampleAccount(id = "cash", kind = AccountKind.CASH, currentBalance = 300.0))
        repo.upsert(sampleAccount(id = "loan", kind = AccountKind.LOAN, currentBalance = 1_000.0))

        val vm = AccountsListViewModel(repo)

        vm.accounts.state.test {
            var current = awaitItem()
            while (current !is ScreenState.Content<AccountsListUiState>) current = awaitItem()
            val ui = current.data
            assertEquals(3, ui.accounts.size)
            // Net worth = assets (4000 + 300) minus liability (1000) = 3300.
            assertEquals(3_300.0, ui.netWorth)
            assertEquals(4_300.0, ui.totalAssets)
            assertEquals(1_000.0, ui.totalLiabilities)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun accountsAreGroupedByKindThenName() = runTest {
        val repo = FakeAccountRepository()
        repo.upsert(sampleAccount(id = "s", name = "Fund", kind = AccountKind.SAVINGS))
        repo.upsert(sampleAccount(id = "b2", name = "Zeta", kind = AccountKind.BANK))
        repo.upsert(sampleAccount(id = "b1", name = "Alpha", kind = AccountKind.BANK))

        val vm = AccountsListViewModel(repo)

        vm.accounts.state.test {
            var current = awaitItem()
            while (current !is ScreenState.Content<AccountsListUiState>) current = awaitItem()
            // BANK (Alpha, Zeta) before SAVINGS (Fund): kind name BANK < SAVINGS, then name within kind.
            assertEquals(listOf("b1", "b2", "s"), current.data.accounts.map { it.id })
            cancelAndIgnoreRemainingEvents()
        }
    }
}
