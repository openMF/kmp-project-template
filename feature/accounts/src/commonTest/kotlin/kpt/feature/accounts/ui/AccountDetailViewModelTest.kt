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
import kpt.core.model.money.Account
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class AccountDetailViewModelTest {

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
    fun accountStreamProducesContentForTheGivenId() = runTest {
        val repo = FakeAccountRepository()
        repo.upsert(sampleAccount(id = "a", name = "Checking", currentBalance = 500.0))
        val vm = AccountDetailViewModel(repo, accountId = "a")

        vm.account.state.test {
            var current = awaitItem()
            while (current !is ScreenState.Content<Account>) current = awaitItem()
            assertEquals("Checking", current.data.name)
            assertEquals(500.0, current.data.currentBalance)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun recordBalanceAppendsSnapshotAndUpdatesCurrentBalance() = runTest {
        val repo = FakeAccountRepository()
        repo.upsert(sampleAccount(id = "a", currentBalance = 500.0))
        val vm = AccountDetailViewModel(repo, accountId = "a")

        vm.recordBalance(650.0)
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(650.0, repo.currentAccounts.single { it.id == "a" }.currentBalance)
        assertEquals(1, repo.currentSnapshots.count { it.accountId == "a" })
        assertEquals(650.0, repo.currentSnapshots.single { it.accountId == "a" }.amount)
    }

    @Test
    fun deleteRemovesTheAccountAndItsSnapshots() = runTest {
        val repo = FakeAccountRepository()
        repo.upsert(sampleAccount(id = "a"))
        repo.seedSnapshots(sampleSnapshot(id = "s1", accountId = "a"))
        val vm = AccountDetailViewModel(repo, accountId = "a")

        vm.onDelete()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(0, repo.currentAccounts.count { it.id == "a" })
        assertEquals(0, repo.currentSnapshots.count { it.accountId == "a" })
    }

    @Test
    fun snapshotsAreExposedNewestFirst() = runTest {
        val repo = FakeAccountRepository()
        repo.upsert(sampleAccount(id = "a"))
        repo.seedSnapshots(
            sampleSnapshot(id = "old", accountId = "a", amount = 100.0, recordedAtMs = 1L),
            sampleSnapshot(id = "new", accountId = "a", amount = 200.0, recordedAtMs = 2L),
        )
        val vm = AccountDetailViewModel(repo, accountId = "a")

        vm.snapshots.test {
            var items = awaitItem()
            while (items.isEmpty()) items = awaitItem()
            assertEquals(listOf("new", "old"), items.map { it.id })
            cancelAndIgnoreRemainingEvents()
        }
    }
}
