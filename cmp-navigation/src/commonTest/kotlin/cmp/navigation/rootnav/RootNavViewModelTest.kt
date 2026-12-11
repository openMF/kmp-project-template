/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package cmp.navigation.rootnav

import cmp.navigation.testing.FakeUserDataRepository
import cmp.navigation.testing.defaultUserData
import cmp.navigation.testing.testVault
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kpt.core.base.security.SecureVault
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Locks the [RootNavViewModel] gate ordering.
 *
 * This ViewModel decides, on every user-data or vault emission, whether the app shows onboarding, the
 * auth screen, the lock screen, or the authenticated graph. The `when` is ORDERED and the order IS the
 * policy — each branch is asserted with the LATER branches' conditions also satisfied, so a reordering
 * cannot pass.
 *
 * Since KMPPT-106 the lock is the VAULT's state, not a preference flag: `UserData.isUnlocked == true`
 * must not open a locked vault, because a flag can say "unlocked" while the data key is not in memory.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RootNavViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(dispatcher)

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.drain() {
        repeat(3) {
            runCurrent()
            advanceUntilIdle()
        }
    }

    /** A vault holding a credential, locked — what a cold start with app lock on looks like. */
    private suspend fun lockedVault(): SecureVault = testVault().apply {
        setCredential("2580")
        lock()
    }

    @Test
    fun startsOnSplashBeforeAnyUserDataArrives() = runTest(dispatcher) {
        val vm = RootNavViewModel(FakeUserDataRepository(), testVault())

        assertEquals(RootNavState.Splash, vm.stateFlow.value)
    }

    @Test
    fun firstTimeUserOutranksEveryOtherGate() = runTest(dispatcher) {
        // Authenticated + vault locked — everything that would otherwise route elsewhere. Onboarding wins.
        val repo = FakeUserDataRepository(defaultUserData(firstTimeUser = true))
        val vm = RootNavViewModel(repo, lockedVault())
        drain()

        assertEquals(RootNavState.ShowOnboarding, vm.stateFlow.value)
    }

    @Test
    fun unauthenticatedUserGoesToAuthEvenWhenTheVaultIsLocked() = runTest(dispatcher) {
        val repo = FakeUserDataRepository(defaultUserData(isAuthenticated = false))
        val vm = RootNavViewModel(repo, lockedVault())
        drain()

        assertEquals(RootNavState.Auth, vm.stateFlow.value)
    }

    @Test
    fun aLockedVaultLocksTheAppEvenWhenThePreferenceSaysUnlocked() = runTest(dispatcher) {
        // The security-relevant case: the old gate trusted `isUnlocked`. A locked vault must win over it.
        val repo = FakeUserDataRepository(defaultUserData(isUnlocked = true))
        val vm = RootNavViewModel(repo, lockedVault())
        drain()

        assertEquals(RootNavState.UserLocked, vm.stateFlow.value)
    }

    @Test
    fun appLockOnWithoutAPasscodeShowsTheLockScreenToCreateOne() = runTest(dispatcher) {
        // Passcode lock is on (defaultUserData) but the vault has no credential yet.
        val repo = FakeUserDataRepository(defaultUserData(passcode = "", isUnlocked = true))
        val vm = RootNavViewModel(repo, testVault())
        drain()

        assertEquals(RootNavState.UserLocked, vm.stateFlow.value)
    }

    @Test
    fun noPasscodeWithPasscodeLockOffIsNotLocked() = runTest(dispatcher) {
        // A fresh install: no credential and lock off. It must reach the app, not stall on a lock screen.
        val repo = FakeUserDataRepository(
            defaultUserData(passcode = "", isUnlocked = true).copy(isPasscodeEnabled = false),
        )
        val vm = RootNavViewModel(repo, testVault())
        drain()

        assertEquals(RootNavState.UserUnlocked("user-1"), vm.stateFlow.value)
    }

    @Test
    fun anUnlockedVaultReachesTheAuthenticatedGraphCarryingTheUserId() = runTest(dispatcher) {
        val vault = testVault().apply { setCredential("2580") }
        val repo = FakeUserDataRepository(defaultUserData(activeUserId = "user-42"))
        val vm = RootNavViewModel(repo, vault)
        drain()

        assertEquals(RootNavState.UserUnlocked("user-42"), vm.stateFlow.value)
    }

    @Test
    fun reEvaluatesWhenTheVaultLocksAndUnlocks() = runTest(dispatcher) {
        // Locking is not a one-shot decision at startup: the session timeout locks the vault mid-session,
        // and the authenticated UI must leave the screen.
        val vault = testVault().apply { setCredential("2580") }
        val vm = RootNavViewModel(FakeUserDataRepository(defaultUserData(activeUserId = "user-7")), vault)
        drain()
        assertEquals(RootNavState.UserUnlocked("user-7"), vm.stateFlow.value)

        vault.lock()
        drain()
        assertEquals(RootNavState.UserLocked, vm.stateFlow.value)

        vault.unlock("2580")
        drain()
        assertEquals(RootNavState.UserUnlocked("user-7"), vm.stateFlow.value)
    }
}
