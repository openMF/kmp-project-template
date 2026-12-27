/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.subscriptions.ui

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
class MarkPaidViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun blankAmountIsNotSubmittable() {
        val vm = MarkPaidViewModel(
            FakeSubscriptionRepository(),
            FakeAccountRepositoryStub(),
            subscriptionId = "netflix",
        )
        assertFalse(vm.canSave)
        vm.onAmountChange("15.99")
        assertTrue(vm.canSave)
    }

    @Test
    fun amountPrefillsFromTheItem() = runTest {
        val repo = FakeSubscriptionRepository()
        repo.seed(sampleSubscription(id = "netflix", amount = 15.99))
        val vm = MarkPaidViewModel(repo, FakeAccountRepositoryStub(), subscriptionId = "netflix")

        advanceUntilIdle()

        assertEquals("15.99", vm.amountText)
    }

    @Test
    fun saveRecordsPaymentRidingTheAccountSeam() = runTest {
        val repo = FakeSubscriptionRepository()
        repo.seed(sampleSubscription(id = "netflix", amount = 15.99, nextDueMs = 1_000L))
        val vm = MarkPaidViewModel(repo, FakeAccountRepositoryStub(), subscriptionId = "netflix")

        advanceUntilIdle()
        vm.onAmountChange("20")
        vm.onAccountChange("acct-checking")
        vm.save()
        advanceUntilIdle()

        val payment = repo.lastPayment
        assertEquals("netflix", payment?.subscriptionId)
        assertEquals(20.0, payment?.amount)
        // The payment carries the linked account id (the cross-feature debit seam).
        assertEquals("acct-checking", payment?.accountId)
    }
}
