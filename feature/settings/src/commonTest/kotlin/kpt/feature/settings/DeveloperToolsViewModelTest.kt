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

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kpt.core.data.devtools.DatabaseHealth
import kpt.core.data.devtools.DatabaseMaintenance
import kpt.core.data.devtools.FineractSandbox
import kpt.core.data.devtools.FineractSignIn
import kpt.core.data.devtools.ServerOption
import kpt.core.data.devtools.ServerSwitcher
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The server-picker half of the Developer tools VM: selecting a server re-reads the list through the port so
 * the active mark moves, and reset clears it. Maintenance and sandbox are stubbed — this exercises only the
 * runtime-network-config path.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class DeveloperToolsViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    /** A main slot that can point at "main" (the declared main, first) or "staging". */
    private class FakeServerSwitcher : ServerSwitcher {
        var active = "main"
        override fun servers(): List<ServerOption> = listOf(
            ServerOption("main", "https://api.example.com/", active == "main"),
            ServerOption("staging", "https://staging.example.com/", active == "staging"),
        )
        override fun select(id: String) {
            active = id
        }
        override fun reset() {
            active = "main"
        }
        override val changed: Boolean get() = active != "main"
    }

    private val noopMaintenance = object : DatabaseMaintenance {
        override suspend fun inspect(): DatabaseHealth = HEALTH
        override suspend fun optimize(): DatabaseHealth = HEALTH
    }
    private val noopSandbox = object : FineractSandbox {
        override suspend fun signIn(username: String, password: String): FineractSignIn =
            FineractSignIn.Rejected("unused")
        override suspend fun signOut() = Unit
    }

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(switcher: ServerSwitcher) =
        DeveloperToolsViewModel(noopMaintenance, noopSandbox, switcher)

    @Test
    fun theDeclaredMainStartsActive() = runTest(dispatcher) {
        val vm = viewModel(FakeServerSwitcher())
        assertEquals("main", vm.stateFlow.value.servers.single { it.active }.id)
    }

    @Test
    fun selectingAServerMovesTheActiveMark() = runTest(dispatcher) {
        val vm = viewModel(FakeServerSwitcher())
        vm.trySendAction(DeveloperToolsAction.SelectServer("staging"))
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals("staging", vm.stateFlow.value.servers.single { it.active }.id)
        assertTrue(vm.stateFlow.value.serverChanged)
    }

    @Test
    fun resetReturnsToTheDeclaredMain() = runTest(dispatcher) {
        val vm = viewModel(FakeServerSwitcher())
        vm.trySendAction(DeveloperToolsAction.SelectServer("staging"))
        vm.trySendAction(DeveloperToolsAction.ResetServer)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals("main", vm.stateFlow.value.servers.single { it.active }.id)
    }

    private companion object {
        val HEALTH = DatabaseHealth(integrityOk = true, sizeBytes = 0, schemaVersion = 1)
    }
}
