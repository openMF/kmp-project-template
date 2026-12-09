/*
 * Copyright 2025 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.base.crypto

import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec

private const val AES_GCM = "AES/GCM/NoPadding"
private const val GCM_TAG_LENGTH = 128
private const val GCM_IV_LENGTH = 12

/**
 * Android — AES-256-GCM with the Keystore key handle. The cipher is initialised with the handle
 * itself; the key's bytes never enter app memory (they cannot: the key is non-exportable). The
 * Keystore chooses the IV, which is stored in front of the ciphertext.
 */
actual class FieldEncryptor(private val keyProvider: SecureKeyProvider) {

    /** Android always encrypts. */
    actual val isSupported: Boolean = true

    /** `encrypt` on Android — AES-256-GCM under the Keystore key, Base64-encoded. */
    actual fun encrypt(plaintext: String): String =
        Base64.encodeToString(encrypt(plaintext.encodeToByteArray()), Base64.NO_WRAP)

    /** `decrypt` on Android — reverses [encrypt]. */
    actual fun decrypt(ciphertext: String): String =
        decrypt(Base64.decode(ciphertext, Base64.NO_WRAP)).decodeToString()

    /** `encrypt` on Android — returns `iv || ciphertext`. */
    actual fun encrypt(data: ByteArray): ByteArray {
        val cipher = Cipher.getInstance(AES_GCM)
        cipher.init(Cipher.ENCRYPT_MODE, keyProvider.getOrCreateKey())
        return cipher.iv + cipher.doFinal(data)
    }

    /** `decrypt` on Android — throws if the key is gone or the data was altered (GCM tag check). */
    actual fun decrypt(data: ByteArray): ByteArray {
        require(data.size > GCM_IV_LENGTH) { "Ciphertext too short" }
        val key = keyProvider.existingKey()
            ?: throw SecurityException("Encryption key not found — data unrecoverable")
        val cipher = Cipher.getInstance(AES_GCM)
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH, data, 0, GCM_IV_LENGTH))
        return cipher.doFinal(data, GCM_IV_LENGTH, data.size - GCM_IV_LENGTH)
    }
}
