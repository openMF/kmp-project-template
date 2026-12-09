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

/**
 * Encrypts individual fields BEFORE they are stored in Room or Settings, with the key held by
 * [SecureKeyProvider].
 *
 * Output is Base64 of `iv || ciphertext`; callers add their own format marker (e.g. `ENC:`).
 * Android and desktop use AES-256-GCM; iOS currently uses AES-256-CBC, moving to an authenticated
 * mode in a later phase.
 *
 * **Fails closed.** Where [isSupported] is true, [encrypt] either returns ciphertext or throws — it
 * never returns its input. A caller must let that exception fail the write; storing the plaintext
 * instead is the defect this contract exists to prevent.
 */
expect class FieldEncryptor {
    /**
     * Whether this platform encrypts. False on web, where WebCrypto is async-only and cannot back
     * this synchronous API; there [encrypt] and [decrypt] throw, and callers store values unencrypted
     * without marking them as encrypted.
     */
    val isSupported: Boolean

    /** Encrypts [plaintext] to Base64 of `iv || ciphertext`. Throws if encryption fails. */
    fun encrypt(plaintext: String): String

    /** Decrypts Base64 produced by [encrypt]. Throws if the key is missing or the data was altered. */
    fun decrypt(ciphertext: String): String

    /** Encrypts raw bytes to `iv || ciphertext`. Throws if encryption fails. */
    fun encrypt(data: ByteArray): ByteArray

    /** Decrypts bytes produced by [encrypt]. Throws if the key is missing or the data was altered. */
    fun decrypt(data: ByteArray): ByteArray
}
