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
import kpt.core.base.store.screen.ScreenState
import kpt.core.model.security.DocumentType
import kpt.core.model.security.VaultDocument
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class DocumentVaultViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun documentsStreamCarriesContent() = runTest {
        val repo = FakeVaultRepository()
        repo.seedDocuments(VaultDocument("d1", "Statement", DocumentType.STATEMENT, 1000L, 0L, null))
        val vm = DocumentVaultViewModel(repo)

        vm.documents.state.test {
            var s = awaitItem()
            while (s !is ScreenState.Content<List<VaultDocument>>) s = awaitItem()
            assertEquals(1, s.data.size)
            assertEquals("Statement", s.data.first().title)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun deleteDelegatesToTheRepository() = runTest {
        val repo = FakeVaultRepository()
        repo.seedDocuments(VaultDocument("d1", "Statement", DocumentType.STATEMENT, 1000L, 0L, null))
        val vm = DocumentVaultViewModel(repo)

        vm.delete("d1")
        advanceUntilIdle()
        assertEquals("d1", repo.lastDeleted)
    }
}
