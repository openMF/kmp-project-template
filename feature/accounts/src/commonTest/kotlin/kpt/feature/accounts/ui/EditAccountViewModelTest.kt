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

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kpt.core.model.money.AccountKind
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class EditAccountViewModelTest {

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
    fun addModeSavesNewAccountAndOpeningSnapshot() = runTest {
        val repo = FakeAccountRepository()
        val vm = EditAccountViewModel(repo, accountId = null)

        vm.onNameChange("Savings Fund")
        vm.onKindChange(AccountKind.SAVINGS)
        vm.onCurrencyChange("usd")
        vm.onBalanceChange("1,250.50")
        assertTrue(vm.canSave)

        vm.save()
        dispatcher.scheduler.advanceUntilIdle()

        val saved = repo.currentAccounts.single()
        assertEquals("Savings Fund", saved.name)
        assertEquals(AccountKind.SAVINGS, saved.kind)
        assertEquals("USD", saved.currencyCode)
        assertEquals(1_250.50, saved.currentBalance)
        // Add mode writes the opening balance snapshot so the trend has a first point.
        assertEquals(1, repo.currentSnapshots.count { it.accountId == saved.id })
        assertEquals(1_250.50, repo.currentSnapshots.single().amount)
    }

    @Test
    fun editModeHydratesFromExistingAccount() = runTest {
        val repo = FakeAccountRepository()
        repo.upsert(
            sampleAccount(
                id = "a",
                name = "Checking",
                kind = AccountKind.BANK,
                currencyCode = "EUR",
                currentBalance = 900.0,
            ),
        )
        val vm = EditAccountViewModel(repo, accountId = "a")
        dispatcher.scheduler.advanceUntilIdle()

        assertTrue(vm.isEditMode)
        assertEquals("Checking", vm.name)
        assertEquals(AccountKind.BANK, vm.kind)
        assertEquals("EUR", vm.currency)
        assertEquals("900", vm.balanceText)
    }

    @Test
    fun editModeUpdatesWithoutAddingAnOpeningSnapshot() = runTest {
        val repo = FakeAccountRepository()
        repo.upsert(sampleAccount(id = "a", name = "Checking", currentBalance = 900.0))
        val vm = EditAccountViewModel(repo, accountId = "a")
        dispatcher.scheduler.advanceUntilIdle()

        vm.onNameChange("Everyday Checking")
        vm.save()
        dispatcher.scheduler.advanceUntilIdle()

        val updated = repo.currentAccounts.single { it.id == "a" }
        assertEquals("Everyday Checking", updated.name)
        // Edit mode does not seed an opening snapshot.
        assertEquals(0, repo.currentSnapshots.count { it.accountId == "a" })
    }

    @Test
    fun canSaveRequiresANameAndAParsableBalance() = runTest {
        val repo = FakeAccountRepository()
        val vm = EditAccountViewModel(repo, accountId = null)

        assertFalse(vm.canSave) // empty name + empty balance
        vm.onNameChange("Wallet")
        assertFalse(vm.canSave) // still no balance
        vm.onBalanceChange("abc")
        assertFalse(vm.canSave) // unparsable balance
        vm.onBalanceChange("42")
        assertTrue(vm.canSave)
    }
}
