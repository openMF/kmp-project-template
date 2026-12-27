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

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kpt.core.base.store.screen.ScreenState
import kpt.core.model.subscriptions.Cadence
import kpt.core.model.subscriptions.DueBucket
import kpt.core.model.subscriptions.advanceDue
import kpt.core.model.subscriptions.bucketByDue
import kpt.core.model.subscriptions.monthlyCost
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SubscriptionsListViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun noItemsProducesEmptyScreenState() = runTest {
        val vm = SubscriptionsListViewModel(FakeSubscriptionRepository())
        vm.subscriptions.state.test {
            var s = awaitItem()
            while (s is ScreenState.Loading) s = awaitItem()
            assertEquals(ScreenState.Empty, s)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun itemsProduceContentAndNormalizedMonthlyCost() = runTest {
        val repo = FakeSubscriptionRepository()
        repo.seed(
            sampleSubscription(id = "netflix", amount = 15.99, cadence = Cadence.MONTHLY),
            sampleSubscription(id = "prime", amount = 120.0, cadence = Cadence.YEARLY),
        )
        val vm = SubscriptionsListViewModel(repo)

        vm.subscriptions.state.test {
            var s = awaitItem()
            while (s !is ScreenState.Content<SubscriptionsListUiState>) s = awaitItem()
            assertEquals(2, s.data.items.size)
            cancelAndIgnoreRemainingEvents()
        }
        vm.totalMonthlyCost.test {
            var total = awaitItem()
            while (total == 0.0) total = awaitItem()
            // 15.99 (monthly) + 120/12 (yearly → 10.0) = 25.99.
            assertEquals(25.99, total, absoluteTolerance = 0.001)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun monthlyCostNormalizesByCadence() {
        assertEquals(10.0, sampleSubscription(amount = 10.0, cadence = Cadence.MONTHLY).monthlyCost())
        assertEquals(10.0, sampleSubscription(amount = 120.0, cadence = Cadence.YEARLY).monthlyCost())
        // Weekly ≈ ×4.345.
        assertTrue(sampleSubscription(amount = 10.0, cadence = Cadence.WEEKLY).monthlyCost() > 43.0)
    }

    @Test
    fun bucketByDueGroupsOverdueDueSoonUpcoming() {
        val now = 1_000_000_000_000L
        val overdue = sampleSubscription(id = "o", nextDueMs = now - 1L)
        val dueSoon = sampleSubscription(id = "d", nextDueMs = now + 2L * 24 * 60 * 60 * 1000L)
        val upcoming = sampleSubscription(id = "u", nextDueMs = now + 30L * 24 * 60 * 60 * 1000L)

        val buckets = bucketByDue(listOf(upcoming, overdue, dueSoon), now)
        assertEquals(listOf("o"), buckets[DueBucket.OVERDUE]?.map { it.id })
        assertEquals(listOf("d"), buckets[DueBucket.DUE_SOON]?.map { it.id })
        assertEquals(listOf("u"), buckets[DueBucket.UPCOMING]?.map { it.id })
    }

    @Test
    fun advanceDueMovesForwardByCadence() {
        val base = 1_000_000_000_000L
        assertTrue(advanceDue(base, Cadence.WEEKLY) > base)
        assertTrue(advanceDue(base, Cadence.YEARLY) > advanceDue(base, Cadence.MONTHLY))
    }
}
