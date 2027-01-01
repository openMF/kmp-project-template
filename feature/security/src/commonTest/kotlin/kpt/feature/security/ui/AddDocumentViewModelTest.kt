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

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kpt.core.model.security.DocumentType
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AddDocumentViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun canSaveRequiresAPickedFileAndATitle() {
        val vm = AddDocumentViewModel(FakeVaultRepository())
        assertFalse(vm.canSave)
        vm.onTitleChange("Rent statement")
        assertFalse(vm.canSave) // nothing picked yet
        vm.pickDemo()
        assertTrue(vm.canSave)
    }

    @Test
    fun saveStoresTheDocumentThroughTheRepository() = runTest {
        val repo = FakeVaultRepository()
        val vm = AddDocumentViewModel(repo)

        vm.onTitleChange("March receipt")
        vm.onTypeChange(DocumentType.RECEIPT)
        vm.pickDemo()
        vm.save()
        advanceUntilIdle()

        assertEquals("March receipt", repo.lastAdded?.title)
        assertEquals(DocumentType.RECEIPT, repo.lastAdded?.type)
        assertTrue((repo.lastAdded?.sizeBytes ?: 0L) > 0L)
    }

    @Test
    fun saveIsNoOpWithoutAPick() = runTest {
        val repo = FakeVaultRepository()
        val vm = AddDocumentViewModel(repo)
        vm.onTitleChange("No file")
        vm.save()
        advanceUntilIdle()
        assertEquals(null, repo.lastAdded)
    }
}
