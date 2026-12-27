/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.investments.ui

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
class EditHoldingViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun incompleteFormIsNotSubmittable() {
        val vm = EditHoldingViewModel(FakeHoldingRepository(), holdingId = null)
        assertFalse(vm.canSave)
        vm.onSymbolChange("bitcoin")
        assertFalse(vm.canSave) // quantity still blank
        vm.onQuantityChange("0.5")
        vm.onCostChange("40000")
        assertTrue(vm.canSave)
    }

    @Test
    fun saveUpsertsHoldingWithLowercasedSymbolAndDerivedName() = runTest {
        val repo = FakeHoldingRepository()
        val vm = EditHoldingViewModel(repo, holdingId = null)

        vm.onSymbolChange("Bitcoin")
        vm.onQuantityChange("0.5")
        vm.onCostChange("40000")
        vm.save()
        advanceUntilIdle()

        val written = repo.lastUpsert
        assertEquals("bitcoin", written?.symbol)
        assertEquals("Bitcoin", written?.name)
        assertEquals(0.5, written?.quantity)
        assertEquals(40_000.0, written?.costBasisPerUnit)
    }
}
