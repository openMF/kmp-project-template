/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.settings

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.devtools.DatabaseHealth
import kpt.core.data.devtools.DatabaseMaintenance
import kpt.core.data.devtools.FineractSandbox
import kpt.core.data.devtools.FineractSignIn
import kpt.core.data.devtools.ServerOption
import kpt.core.data.devtools.ServerSwitcher

/**
 * Settings → Developer tools (debug builds only): the two `core-base` proofs that have no product
 * surface — database maintenance over raw SQL (`PRAGMA`s a DAO cannot declare) and a Fineract sandbox
 * sign-in that drives the runtime `Authorization` header pipeline end to end.
 */
class DeveloperToolsViewModel(
    private val maintenance: DatabaseMaintenance,
    private val sandbox: FineractSandbox,
    private val serverSwitcher: ServerSwitcher,
) : BaseViewModel<DeveloperToolsUiState, Nothing, DeveloperToolsAction>(DeveloperToolsUiState()) {

    init {
        trySendAction(DeveloperToolsAction.InspectDatabase)
        updateState { copy(servers = serverSwitcher.servers()) }
    }

    override fun handleAction(action: DeveloperToolsAction) {
        when (action) {
            DeveloperToolsAction.InspectDatabase -> runMaintenance { maintenance.inspect() }
            DeveloperToolsAction.OptimizeDatabase -> runMaintenance { maintenance.optimize() }
            is DeveloperToolsAction.SetUsername -> updateState { copy(username = action.value) }
            is DeveloperToolsAction.SetPassword -> updateState { copy(password = action.value) }
            DeveloperToolsAction.SignIn -> signIn()
            DeveloperToolsAction.SignOut -> signOut()
            is DeveloperToolsAction.SelectServer -> {
                serverSwitcher.select(action.id)
                updateState { copy(servers = serverSwitcher.servers()) }
            }
            DeveloperToolsAction.ResetServer -> {
                serverSwitcher.reset()
                updateState { copy(servers = serverSwitcher.servers()) }
            }
        }
    }

    private fun runMaintenance(pass: suspend () -> DatabaseHealth) {
        updateState { copy(databaseBusy = true) }
        viewModelScope.launch {
            val health = pass()
            updateState { copy(health = health, databaseBusy = false) }
        }
    }

    private fun signIn() {
        val (username, password) = state.username to state.password
        updateState { copy(sandboxBusy = true, sandbox = null) }
        viewModelScope.launch {
            val result = sandbox.signIn(username, password)
            updateState { copy(sandbox = result, sandboxBusy = false, password = "") }
        }
    }

    private fun signOut() {
        updateState { copy(sandboxBusy = true) }
        viewModelScope.launch {
            sandbox.signOut()
            updateState { copy(sandbox = null, sandboxBusy = false) }
        }
    }
}

/**
 * What the Developer tools screen shows.
 *
 * @property health the last maintenance pass, null until the first one lands
 * @property databaseBusy a maintenance pass is running — the two database buttons are disabled
 * @property username the sandbox username being typed
 * @property password the sandbox password being typed, cleared after every sign-in attempt
 * @property sandbox the last sign-in outcome, null when signed out or not yet tried
 * @property sandboxBusy a sandbox call is in flight — the sign-in/out buttons are disabled
 * @property servers the configs the main access point can switch between, the active one marked
 */
data class DeveloperToolsUiState(
    val health: DatabaseHealth? = null,
    val databaseBusy: Boolean = false,
    val username: String = "",
    val password: String = "",
    val sandbox: FineractSignIn? = null,
    val sandboxBusy: Boolean = false,
    val servers: List<ServerOption> = emptyList(),
) {
    /** The sandbox accepted the last sign-in — the Sign out button replaces the form. */
    val signedIn: Boolean get() = sandbox is FineractSignIn.SignedIn

    /** Both credential fields are filled and nothing is in flight. */
    val canSignIn: Boolean get() = !sandboxBusy && username.isNotBlank() && password.isNotBlank()

    /** True once a non-declared main is in effect — the Reset button appears. */
    val serverChanged: Boolean get() = servers.any { it.active && it.id != servers.firstOrNull()?.id }
}

/** Everything the Developer tools screen can ask for. */
sealed interface DeveloperToolsAction {
    /** Re-read the database health pragmas. */
    data object InspectDatabase : DeveloperToolsAction

    /** `PRAGMA optimize` + WAL checkpoint, then re-read. */
    data object OptimizeDatabase : DeveloperToolsAction

    /**
     * The sandbox username changed.
     *
     * @property value the new text
     */
    data class SetUsername(val value: String) : DeveloperToolsAction

    /**
     * The sandbox password changed.
     *
     * @property value the new text
     */
    data class SetPassword(val value: String) : DeveloperToolsAction

    /** Sign in to the Fineract sandbox with the typed credentials. */
    data object SignIn : DeveloperToolsAction

    /** Clear the stored sandbox credential. */
    data object SignOut : DeveloperToolsAction

    /**
     * Point the main access point at the config [id].
     *
     * @property id the config to make main
     */
    data class SelectServer(val id: String) : DeveloperToolsAction

    /** Clear every runtime network override — back to the app-profile declared main. */
    data object ResetServer : DeveloperToolsAction
}
