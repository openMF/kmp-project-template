/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package kpt.feature.watchlist.ui

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.submit.SubmitState
import kpt.core.model.watchlist.WatchlistItem
import kpt.feature.watchlist.testing.FakeWatchlistRepository
import kpt.feature.watchlist.testing.item
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

/**
 * Behavior test for the `read_local_list` + mutation-stream reference. Proves the ONE combined
 * state reflects the repository (Empty vs Content, newest-first), that `onRemove` goes through the
 * mutation stream and lands as a list re-emit, and that a failed removal surfaces in the same value
 * (banner data + Retry / Dismiss) while the list stays untouched.
 */
class WatchlistViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun emptyRepository_streamSettlesToEmpty() = runTest {
        val vm = WatchlistViewModel(FakeWatchlistRepository())
        assertEquals(ScreenState.Empty, vm.combined.first { it.read !is ScreenState.Loading }.read)
    }

    @Test
    fun nonEmptyRepository_streamSettlesToContentNewestFirst() = runTest {
        val vm = WatchlistViewModel(FakeWatchlistRepository(listOf(item("btc"), item("eth"))))
        val state = vm.combined.first { it.read is ScreenState.Content<*> }.read

        @Suppress("UNCHECKED_CAST")
        val content = state as ScreenState.Content<List<WatchlistItem>>
        assertEquals(listOf("btc", "eth"), content.data.map { it.coinId })
    }

    @Test
    fun onRemove_goesThroughTheMutationStreamAndTheListReEmitsWithoutTheRow() = runTest {
        val repo = FakeWatchlistRepository(listOf(item("btc"), item("eth")))
        val vm = WatchlistViewModel(repo)
        backgroundScope.launch { vm.combined.collect() }
        dispatcher.scheduler.advanceUntilIdle()

        vm.onRemove("btc")
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(listOf("btc"), repo.removeCalls)
        assertEquals("btc", vm.lastRequestedCoinId.value)
        // Landed: the mutation half says so and the read half re-emitted without the row.
        assertEquals("btc", assertIs<SubmitState.Submitted<String>>(vm.combined.value.mutation).result)

        @Suppress("UNCHECKED_CAST")
        val content = vm.combined.value.read as ScreenState.Content<List<WatchlistItem>>
        assertEquals(listOf("eth"), content.data.map { it.coinId })
    }

    @Test
    fun failedRemove_surfacesInTheSameStateAndLeavesTheListUntouched() = runTest {
        val repo = FakeWatchlistRepository(listOf(item("btc"), item("eth")))
        repo.removeFailure = IllegalStateException("database is locked")
        val vm = WatchlistViewModel(repo)
        backgroundScope.launch { vm.combined.collect() }
        dispatcher.scheduler.advanceUntilIdle()

        vm.onRemove("btc")
        dispatcher.scheduler.advanceUntilIdle()

        val failed = assertIs<SubmitState.Failed>(vm.combined.value.mutation)
        assertEquals("database is locked", failed.error.message)
        assertEquals("btc", vm.lastRequestedCoinId.value)

        @Suppress("UNCHECKED_CAST")
        val content = vm.combined.value.read as ScreenState.Content<List<WatchlistItem>>
        assertEquals(listOf("btc", "eth"), content.data.map { it.coinId }, "a failed write changes nothing")

        // Retry re-sends the SAME removal through the SAME stream; once the repository recovers it lands.
        repo.removeFailure = null
        vm.onRetryRemove()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(listOf("btc", "btc"), repo.removeCalls)
        assertIs<SubmitState.Submitted<*>>(vm.combined.value.mutation)

        @Suppress("UNCHECKED_CAST")
        val after = vm.combined.value.read as ScreenState.Content<List<WatchlistItem>>
        assertEquals(listOf("eth"), after.data.map { it.coinId })
    }

    @Test
    fun dismissRemoveError_returnsTheMutationToIdle() = runTest {
        val repo = FakeWatchlistRepository(listOf(item("btc")))
        repo.removeFailure = IllegalStateException("database is locked")
        val vm = WatchlistViewModel(repo)
        backgroundScope.launch { vm.combined.collect() }
        dispatcher.scheduler.advanceUntilIdle()

        vm.onRemove("btc")
        dispatcher.scheduler.advanceUntilIdle()
        assertIs<SubmitState.Failed>(vm.combined.value.mutation)

        vm.onDismissRemoveError()
        dispatcher.scheduler.advanceUntilIdle()

        assertIs<SubmitState.Idle>(vm.combined.value.mutation)
        assertEquals(1, repo.removeCalls.size, "Dismiss never retries")
    }
}
