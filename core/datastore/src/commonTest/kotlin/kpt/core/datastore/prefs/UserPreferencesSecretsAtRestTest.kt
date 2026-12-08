/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
@file:OptIn(ExperimentalSerializationApi::class, ExperimentalSettingsApi::class)

package kpt.core.datastore.prefs

import com.russhwolf.settings.ExperimentalSettingsApi
import com.russhwolf.settings.MapSettings
import com.russhwolf.settings.serialization.encodeValue
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainCoroutineDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.ExperimentalSerializationApi
import kpt.core.base.common.manager.DispatcherManager
import kpt.core.base.security.PasscodeHasher
import kpt.core.model.user.UserData
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * KMPPT-102 (C1): the app-lock passcode and the signed-in identity never reach the PLAIN store.
 *
 * The plain store is unencrypted (SharedPreferences, NSUserDefaults, desktop prefs, localStorage).
 * Every preference write used to put the whole [UserData] there, passcode included, so the passcode
 * was readable on disk whatever the encrypted store did. These tests read what is actually stored,
 * key by key, rather than what the repository returns: a repository can return the right value while
 * the disk still holds the wrong one.
 */
class UserPreferencesSecretsAtRestTest {

    private val plain = MapSettings()
    private val secure = MapSettings()

    private val dispatchers = object : DispatcherManager {
        override val default: CoroutineDispatcher = Dispatchers.Unconfined
        override val main: MainCoroutineDispatcher = Dispatchers.Main
        override val io: CoroutineDispatcher = Dispatchers.Unconfined
        override val unconfined: CoroutineDispatcher = Dispatchers.Unconfined
        override val appScope: CoroutineScope = CoroutineScope(Dispatchers.Unconfined)
    }

    // Few iterations keep the suite fast; the stored format and the verify path are the production ones.
    private val hasher = PasscodeHasher(randomBytes = { Random.nextBytes(it) }, iterations = 1_000)

    private fun repo() = UserPreferencesRepositoryImpl(plain, secure, dispatchers, hasher)

    /** Every string value the store holds, whatever its key. */
    private fun MapSettings.storedStrings(): List<String> = keys.mapNotNull { getStringOrNull(it) }

    private val signedIn = UserData.DEFAULT.copy(
        activeUserId = "user-7731",
        passcode = "4711",
        isAuthenticated = true,
        isUnlocked = true,
    )

    @Test
    fun aPasscodeWriteNeverReachesThePlainStore() = runTest {
        val repo = repo()
        repo.setPasscode("9182")
        repo.setThemeBrand(UserData.DEFAULT.themeBrand) // any later preference write re-saves the record

        assertFalse("9182" in plain.storedStrings(), "passcode must not be on disk in the plain store")
        assertFalse("9182" in secure.storedStrings(), "nor as itself in the encrypted store: only its hash")
        assertTrue(repo().verifyPasscode("9182"), "the stored hash still verifies the passcode")
    }

    @Test
    fun aLegacySingleStoreRecordIsMovedAndPurgedFromThePlainStore() = runTest {
        // Before the split, everything lived in the plain store only.
        plain.encodeValue(key = USER_DATA_KEY, serializer = UserData.serializer(), value = signedIn)

        val data = repo().userData.value

        assertTrue(repo().verifyPasscode("4711"), "the migrated passcode still works")
        assertTrue(PasscodeHasher.isHash(data.passcode), "and is stored only as a hash")
        assertEquals("user-7731", data.activeUserId)
        val onDisk = plain.storedStrings()
        assertFalse("4711" in onDisk, "the plaintext passcode must be purged after migration")
        assertFalse("user-7731" in onDisk, "the user id must be purged after migration")
    }

    @Test
    fun anUpgradedInstallLosesThePlaintextCopyOnFirstLaunch() = runTest {
        // What every existing install holds today: the record written to BOTH stores.
        plain.encodeValue(key = USER_DATA_KEY, serializer = UserData.serializer(), value = signedIn)
        secure.encodeValue(key = SECURE_DATA_KEY, serializer = UserData.serializer(), value = signedIn)

        val data = repo().userData.value

        assertTrue(repo().verifyPasscode("4711"))
        assertFalse("4711" in plain.storedStrings(), "the plaintext copy must not survive the upgrade")
        assertFalse("4711" in secure.storedStrings(), "the encrypted copy is hashed on upgrade too")
        assertTrue(PasscodeHasher.isHash(data.passcode))
    }

    @Test
    fun aLostEncryptedStoreDoesNotResurrectSecretsFromThePlainStore() = runTest {
        repo().setPasscode("9182")
        secure.clear() // e.g. the Keystore key was reset and the encrypted file recreated empty

        val data = repo().userData.value

        assertEquals(UserData.DEFAULT.passcode, data.passcode)
        assertFalse(data.isUnlocked, "a lost encrypted store must not leave the app unlocked")
    }
}
