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

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.security.VaultRepository
import kpt.core.model.security.VaultDocument

/**
 * Read-side ViewModel for `DocumentVaultScreen` (F9). [documents] is the vault list; [delete] removes
 * one. `S = Unit`.
 */
class DocumentVaultViewModel(
    private val vaultRepository: VaultRepository,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** The vault documents, newest first. */
    val documents: ScreenDataStream<List<VaultDocument>> = vaultRepository.documents(viewModelScope)

    /** Delete one document. */
    fun delete(id: String) {
        viewModelScope.launch { vaultRepository.deleteDocument(id) }
    }

    override fun handleAction(action: Nothing) = Unit
}
