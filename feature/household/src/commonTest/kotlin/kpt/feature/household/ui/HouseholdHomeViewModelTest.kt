/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.household.ui

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kpt.core.base.store.screen.ScreenState
import kpt.core.model.household.HouseholdHome
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class HouseholdHomeViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun homeStreamCarriesContent() = runTest {
        val repo = FakeHouseholdRepository(HouseholdFixtures.home())
        val vm = HouseholdHomeViewModel(repo)

        vm.home.state.test {
            var s = awaitItem()
            while (s !is ScreenState.Content<HouseholdHome>) s = awaitItem()
            assertEquals("Flat 3B", s.data.household?.name)
            assertEquals(2, s.data.members.size)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun createHouseholdDelegatesToTheRepository() = runTest {
        val repo = FakeHouseholdRepository(HouseholdFixtures.emptyHome)
        val vm = HouseholdHomeViewModel(repo)

        vm.createHousehold("Flat 3B")
        advanceUntilIdle()
        assertEquals("Flat 3B", repo.createdName)
    }
}
