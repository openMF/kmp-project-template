/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.loans.ui

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kpt.core.base.store.submit.SubmitOutboxStatus
import kpt.core.base.store.submit.draft.FormDraft
import kpt.core.base.store.submit.draft.FormDraftRepository
import kpt.core.base.store.submit.draft.SavedFormDraft

/**
 * In-memory [FormDraftRepository] — one row per (form, slot), the same replace-the-slot semantics
 * as `RoomFormDraftRepository`, so the add form's Save & exit / Resume / Discard can be asserted
 * without Room.
 */
internal class InMemoryFormDraftRepository : FormDraftRepository {
    private val rows = MutableStateFlow<Map<Pair<String, String>, SavedFormDraft>>(emptyMap())
    private var nextId = 1L

    /** Every kept draft, for raw assertions. */
    val current: List<SavedFormDraft> get() = rows.value.values.toList()

    override fun observe(form: String, slot: String): Flow<SavedFormDraft?> =
        rows.map { it[form to slot] }

    override fun observeAll(): Flow<List<SavedFormDraft>> =
        rows.map { it.values.sortedByDescending { d -> d.updatedAtMs } }

    override suspend fun save(slot: String, draft: FormDraft, failure: String?) =
        put(slot, draft, if (failure == null) SubmitOutboxStatus.PENDING else SubmitOutboxStatus.FAILED, failure)

    override suspend fun saveResumeOnly(slot: String, draft: FormDraft) =
        put(slot, draft, SubmitOutboxStatus.DRAFT, failure = null)

    override suspend fun delete(form: String, slot: String) {
        rows.value = rows.value - (form to slot)
    }

    private fun put(slot: String, draft: FormDraft, status: SubmitOutboxStatus, failure: String?) {
        val saved = SavedFormDraft(
            id = nextId++,
            slot = slot,
            draft = draft,
            status = status,
            updatedAtMs = nextId,
            errorMessage = failure,
        )
        rows.value = rows.value + ((draft.form to slot) to saved)
    }
}
