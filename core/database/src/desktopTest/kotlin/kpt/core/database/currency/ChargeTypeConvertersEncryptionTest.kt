/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.database.currency

import kpt.core.base.crypto.FieldEncryptor
import kpt.core.base.crypto.SecureKeyProvider
import kpt.core.database.currency.converter.ChargeTypeConverters
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * KMPPT-102: the Room converter encrypts with a real [FieldEncryptor] and fails CLOSED.
 *
 * It used to catch an encryption error and store the plaintext instead — and with Android and iOS
 * encryption failing on every call, that meant these columns were plaintext everywhere while the code
 * looked encrypted. An encryption failure must now fail the write.
 */
class ChargeTypeConvertersEncryptionTest {

    private val dir: File = createTempDirectory("kpt-converter-test").toFile()
    private val converters = ChargeTypeConverters()

    @AfterTest
    fun restoreAWorkingEncryptor() {
        // The encryptor is installed process-wide; leave a working one for every other test.
        ChargeTypeConverters.install(FieldEncryptor(SecureKeyProvider(createTempDirectory("kpt-converter").toFile())))
        dir.deleteRecursively()
    }

    @Test
    fun storedValuesAreCiphertextAndStillRoundTrip() {
        ChargeTypeConverters.install(FieldEncryptor(SecureKeyProvider(dir)))
        val original = arrayListOf<Int?>(250000, 7, null)

        val stored = converters.toIntList(original)

        assertTrue(stored.startsWith("ENC:"), "the column holds ciphertext, marked as such")
        assertFalse("250000" in stored, "the plaintext value never reaches the column")
        assertEquals(original, converters.fromIntList(stored))
    }

    @Test
    fun anEncryptionFailureFailsTheWriteInsteadOfStoringPlaintext() {
        dir.mkdirs()
        File(dir, "field_key.bin").writeBytes(byteArrayOf(1, 2, 3)) // a corrupt key: encryption cannot run
        ChargeTypeConverters.install(FieldEncryptor(SecureKeyProvider(dir)))

        assertFailsWith<IllegalStateException> { converters.toIntList(arrayListOf(250000)) }
    }
}
