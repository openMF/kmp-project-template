/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
@file:OptIn(ExperimentalTime::class, ExperimentalUuidApi::class)

package kpt.feature.investments.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import kpt.core.base.store.submit.SubmitHandler
import kpt.core.base.store.submit.submitHandler
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.investments.HoldingRepository
import kpt.core.model.investments.WatchSymbol
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * ViewModel for `AddWatchSymbolScreen` (INPUT/FORM). Adds a symbol to the watchlist (no position).
 * [symbolText] is the price-feed id; the display name is derived from it. [saveSubmit] inserts a
 * [WatchSymbol] via the repository.
 */
class AddWatchSymbolViewModel(
    private val holdingRepository: HoldingRepository,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** Symbol (price-feed id) as typed. */
    var symbolText by mutableStateOf("")
        private set

    /** Write side. */
    val saveSubmit: SubmitHandler<WatchSymbol> = viewModelScope.submitHandler()

    /** Update the symbol field. */
    fun onSymbolChange(value: String) {
        symbolText = value
    }

    /** Submittable: a non-blank symbol. */
    val canSave: Boolean get() = symbolText.isNotBlank()

    /** Validate and add the watchlist symbol. */
    fun save() {
        val symbol = symbolText.trim().lowercase()
        if (symbol.isEmpty()) return
        saveSubmit.submit {
            val now = Clock.System.now().toEpochMilliseconds()
            val watch = WatchSymbol(
                id = Uuid.random().toString(),
                symbol = symbol,
                name = symbol.replaceFirstChar { it.uppercase() },
                createdAtMs = now,
            )
            holdingRepository.addToWatchlist(watch)
            watch
        }
    }

    /** Reset any terminal mutation state. */
    fun dismissSaveResult() {
        saveSubmit.reset()
    }

    override fun handleAction(action: Nothing) = Unit
}
