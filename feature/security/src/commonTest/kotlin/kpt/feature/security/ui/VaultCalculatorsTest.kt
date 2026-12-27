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

import kpt.core.model.security.DocumentType
import kpt.core.model.security.VaultDocument
import kpt.core.model.security.vaultSummaryOf
import kotlin.test.Test
import kotlin.test.assertEquals

class VaultCalculatorsTest {

    private fun doc(id: String, size: Long) = VaultDocument(
        id = id,
        title = "Doc $id",
        type = DocumentType.OTHER,
        sizeBytes = size,
        addedAtMs = 0L,
        note = null,
    )

    @Test
    fun vaultSummarySumsCountAndBytes() {
        val summary = vaultSummaryOf(listOf(doc("a", 1000L), doc("b", 2048L)))
        assertEquals(2, summary.count)
        assertEquals(3048L, summary.totalBytes)
    }

    @Test
    fun emptyVaultSummaryIsZero() {
        val summary = vaultSummaryOf(emptyList())
        assertEquals(0, summary.count)
        assertEquals(0L, summary.totalBytes)
    }

    @Test
    fun formatSizeScalesBytesKbMb() {
        assertEquals("820 B", formatSize(820L))
        assertEquals("1 KB", formatSize(1024L))
        assertEquals("1.5 KB", formatSize(1536L))
        assertEquals("2 MB", formatSize(2L * 1024L * 1024L))
    }
}
