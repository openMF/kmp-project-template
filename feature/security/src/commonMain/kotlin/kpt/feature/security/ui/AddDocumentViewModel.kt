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

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import kpt.core.base.store.submit.SubmitHandler
import kpt.core.base.store.submit.submitHandler
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.security.VaultRepository
import kpt.core.model.security.DocumentType

/**
 * ViewModel for `AddDocumentScreen` (INPUT/FORM, F9). The demo "pick" ([pickDemo]) stands in for the
 * platform file/photo picker — it sets a sample byte size so the write path is exercised without a
 * real secure-storage seam. [save] inserts a [kpt.core.model.security.VaultDocument] via the repository.
 */
class AddDocumentViewModel(
    private val vaultRepository: VaultRepository,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** Title as typed. */
    var title by mutableStateOf("")
        private set

    /** Chosen document type. */
    var type by mutableStateOf(DocumentType.STATEMENT)
        private set

    /** The picked file's size, or null until a file is chosen (demo). */
    var pickedSizeBytes by mutableStateOf<Long?>(null)
        private set

    /** The write submit handler. */
    val saveSubmit: SubmitHandler<Unit> = viewModelScope.submitHandler()

    /** Update the title field. */
    fun onTitleChange(value: String) {
        title = value
    }

    /** Change the document type. */
    fun onTypeChange(value: DocumentType) {
        type = value
    }

    /**
     * Demo file pick — a real fork swaps this for the platform picker. Picks a sample size and, if the
     * title is still blank, seeds a default so the form is immediately savable.
     */
    fun pickDemo() {
        pickedSizeBytes = DEMO_SIZE_BYTES
    }

    /** Submittable once a file is picked and a title is present. */
    val canSave: Boolean get() = pickedSizeBytes != null && title.isNotBlank()

    /** Validate and store the document. */
    fun save() {
        val size = pickedSizeBytes
        if (size == null || title.isBlank()) return
        saveSubmit.submit {
            vaultRepository.addDocument(title = title.trim(), type = type, sizeBytes = size, note = null)
        }
    }

    /** Reset the terminal submit state. */
    fun dismissSaveResult() {
        saveSubmit.reset()
    }

    override fun handleAction(action: Nothing) = Unit

    private companion object {
        const val DEMO_SIZE_BYTES = 248_320L
    }
}
