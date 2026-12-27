/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
@file:OptIn(kpt.core.base.store.screen.ExperimentalScreenDataStreamTestingApi::class)

package kpt.feature.security.ui

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.screen.screenDataStreamForTesting
import kpt.core.data.security.VaultRepository
import kpt.core.model.security.DocumentType
import kpt.core.model.security.VaultDocument
import kpt.core.model.security.VaultSummary
import kpt.core.model.security.vaultSummaryOf

/** In-memory [VaultRepository] for feature-level VM tests. Records the write calls for assertions. */
internal class FakeVaultRepository : VaultRepository {

    private val documentsState = MutableStateFlow<List<VaultDocument>>(emptyList())
    private val analyticsState = MutableStateFlow(false)

    var lastAdded: VaultDocument? = null
        private set
    var lastDeleted: String? = null
        private set
    var analyticsSetTo: Boolean? = null
        private set
    var wipeCount: Int = 0
        private set

    fun seedDocuments(vararg items: VaultDocument) {
        documentsState.value = items.toList()
    }

    override fun documents(scope: CoroutineScope): ScreenDataStream<List<VaultDocument>> =
        screenDataStreamForTesting(documentsState.map { ScreenState.Content(it) })

    override fun summary(): Flow<VaultSummary> = documentsState.map { vaultSummaryOf(it) }

    override fun analyticsConsent(): Flow<Boolean> = analyticsState

    override suspend fun addDocument(title: String, type: DocumentType, sizeBytes: Long, note: String?) {
        lastAdded = VaultDocument(
            id = "d-${documentsState.value.size}",
            title = title,
            type = type,
            sizeBytes = sizeBytes,
            addedAtMs = 0L,
            note = note,
        )
        documentsState.value = documentsState.value + lastAdded!!
    }

    override suspend fun deleteDocument(id: String) {
        lastDeleted = id
        documentsState.value = documentsState.value.filterNot { it.id == id }
    }

    override suspend fun setAnalyticsConsent(enabled: Boolean) {
        analyticsSetTo = enabled
        analyticsState.value = enabled
    }

    override suspend fun wipeAllData() {
        wipeCount++
        documentsState.value = emptyList()
    }

    override suspend fun exportData(): String = "export:${documentsState.value.size}"
}
