/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.insights.ui

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kpt.core.model.insights.InsightsPeriod
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ReportExportViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun allSectionsAreOnByDefault() {
        val vm = ReportExportViewModel(InsightsFixtures.repository(), InsightsPeriod.THIS_MONTH)
        assertTrue(vm.sections.summary)
        assertTrue(vm.sections.categories)
        assertTrue(vm.sections.cashflow)
        assertTrue(vm.sections.netWorth)
        assertTrue(vm.sections.any)
    }

    @Test
    fun togglingASectionFlipsOnlyThatFlag() {
        val vm = ReportExportViewModel(InsightsFixtures.repository(), InsightsPeriod.THIS_MONTH)
        vm.onToggleSection(ReportSection.CATEGORIES)
        assertFalse(vm.sections.categories)
        assertTrue(vm.sections.summary)
        assertTrue(vm.sections.cashflow)
        assertTrue(vm.sections.netWorth)
    }

    @Test
    fun exportableOnceOverviewLoadsAndAtLeastOneSectionSelected() = runTest {
        val vm = ReportExportViewModel(InsightsFixtures.repository(), InsightsPeriod.THIS_MONTH)
        advanceUntilIdle()
        assertTrue(vm.canExport)

        // Turning every section off makes it non-exportable even with data loaded.
        vm.onToggleSection(ReportSection.SUMMARY)
        vm.onToggleSection(ReportSection.CATEGORIES)
        vm.onToggleSection(ReportSection.CASHFLOW)
        vm.onToggleSection(ReportSection.NET_WORTH)
        assertFalse(vm.sections.any)
        assertFalse(vm.canExport)
    }

    @Test
    fun periodChangeThreadsThroughToTheProjections() = runTest {
        val repo = InsightsFixtures.repository()
        val vm = ReportExportViewModel(repo, InsightsPeriod.THIS_MONTH)
        advanceUntilIdle()

        vm.onPeriodChange(InsightsPeriod.SIX_MONTHS)
        advanceUntilIdle()
        assertEquals(InsightsPeriod.SIX_MONTHS, vm.period.value)
        assertEquals(InsightsPeriod.SIX_MONTHS, repo.lastOverviewPeriod)
    }
}
