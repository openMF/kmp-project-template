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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.security.VaultRepository
import kpt.core.model.security.VaultSummary

/**
 * ViewModel for `SecurityHomeScreen` (F9). Surfaces the vault roll-up + the analytics-consent flag and
 * the data actions (export / wipe). App lock itself is the existing app-lock feature, which the screen
 * links to. `S = Unit`.
 */
class SecurityHomeViewModel(
    private val vaultRepository: VaultRepository,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** Vault roll-up (count + total size) for the entry card. */
    val summary: StateFlow<VaultSummary> = vaultRepository.summary()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            VaultSummary(count = 0, totalBytes = 0L),
        )

    /** The analytics-consent flag. */
    val analyticsConsent: StateFlow<Boolean> = vaultRepository.analyticsConsent()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), false)

    /** Set the analytics-consent flag. */
    fun setAnalyticsConsent(enabled: Boolean) {
        viewModelScope.launch { vaultRepository.setAnalyticsConsent(enabled) }
    }

    /** Wipe all local vault data + settings. */
    fun wipeAllData() {
        viewModelScope.launch { vaultRepository.wipeAllData() }
    }

    /** Build the plain-text data export for the platform share sheet. */
    suspend fun exportText(): String = vaultRepository.exportData()

    override fun handleAction(action: Nothing) = Unit

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
