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
import kpt.core.model.subscriptions.Cadence
import kpt.core.model.subscriptions.SubscriptionKind
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class EditSubscriptionViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun incompleteFormIsNotSubmittable() {
        val vm = EditSubscriptionViewModel(FakeSubscriptionRepository(), subscriptionId = null)
        assertFalse(vm.canSave)
        vm.onNameChange("Netflix")
        assertFalse(vm.canSave) // amount still blank
        vm.onAmountChange("15.99")
        assertTrue(vm.canSave)
    }

    @Test
    fun malformedDueDateBlocksSubmit() {
        val vm = EditSubscriptionViewModel(FakeSubscriptionRepository(), subscriptionId = null)
        vm.onNameChange("Netflix")
        vm.onAmountChange("15.99")
        assertTrue(vm.canSave)
        vm.onDueChange("not-a-date")
        assertFalse(vm.canSave)
        vm.onDueChange("2026-12-01")
        assertTrue(vm.canSave)
    }

    @Test
    fun saveUpsertsItem() = runTest {
        val repo = FakeSubscriptionRepository()
        val vm = EditSubscriptionViewModel(repo, subscriptionId = null)

        vm.onNameChange("Netflix")
        vm.onKindChange(SubscriptionKind.SUBSCRIPTION)
        vm.onAmountChange("15.99")
        vm.onCadenceChange(Cadence.MONTHLY)
        vm.onDueChange("2026-12-01")
        vm.onCategoryChange("Streaming")
        vm.save()
        advanceUntilIdle()

        val written = repo.lastUpsert
        assertEquals("Netflix", written?.name)
        assertEquals(SubscriptionKind.SUBSCRIPTION, written?.kind)
        assertEquals(15.99, written?.amount)
        assertEquals(Cadence.MONTHLY, written?.cadence)
        assertEquals("Streaming", written?.category)
    }
}
