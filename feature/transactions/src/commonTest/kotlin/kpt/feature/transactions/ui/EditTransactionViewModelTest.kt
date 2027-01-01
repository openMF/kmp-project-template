/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.transactions.ui

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kpt.core.model.ledger.TransactionCategory
import kpt.core.model.ledger.TransactionType
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class EditTransactionViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun blankAmountIsNotSubmittable() {
        val vm = EditTransactionViewModel(
            FakeTransactionRepository(),
            FakeAccountRepositoryStub(),
            transactionId = null,
        )
        assertFalse(vm.canSave)
        vm.onAmountChange("0")
        assertFalse(vm.canSave)
        vm.onAmountChange("42")
        assertTrue(vm.canSave)
    }

    @Test
    fun saveUpsertsTheTransactionAndRequestsTheAccountBalanceSeam() = runTest {
        val txnRepo = FakeTransactionRepository()
        val vm = EditTransactionViewModel(txnRepo, FakeAccountRepositoryStub(), transactionId = null)

        vm.onTypeChange(TransactionType.EXPENSE)
        vm.onAmountChange("42.50")
        vm.onCategoryChange(TransactionCategory.GROCERIES)
        vm.onAccountChange("acct-bank-01")
        vm.onNoteChange("Weekly groceries")
        vm.save()
        advanceUntilIdle()

        val written = txnRepo.lastUpsert
        assertEquals(42.50, written?.amount)
        assertEquals(TransactionType.EXPENSE, written?.type)
        assertEquals(TransactionCategory.GROCERIES, written?.category)
        assertEquals("acct-bank-01", written?.accountId)
        assertEquals("Weekly groceries", written?.note)
        // The cross-feature balance seam MUST be requested on save.
        assertEquals(true, txnRepo.lastAdjustLinkedAccount)
    }
}
