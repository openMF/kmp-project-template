/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.security.ui

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kpt.core.model.security.DocumentType
import kpt.core.model.security.VaultDocument
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class SecurityHomeViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    private fun doc(size: Long) = VaultDocument("d1", "Statement", DocumentType.STATEMENT, size, 0L, null)

    @Test
    fun summaryReflectsTheVault() = runTest {
        val repo = FakeVaultRepository()
        repo.seedDocuments(doc(1000L), doc(500L))
        val vm = SecurityHomeViewModel(repo)

        vm.summary.test {
            var s = awaitItem()
            while (s.count == 0) s = awaitItem()
            assertEquals(2, s.count)
            assertEquals(1500L, s.totalBytes)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun analyticsWipeAndExportDelegateToTheRepository() = runTest {
        val repo = FakeVaultRepository()
        val vm = SecurityHomeViewModel(repo)

        vm.setAnalyticsConsent(true)
        vm.wipeAllData()
        advanceUntilIdle()
        assertEquals(true, repo.analyticsSetTo)
        assertEquals(1, repo.wipeCount)
        assertEquals("export:0", vm.exportText())
    }
}
