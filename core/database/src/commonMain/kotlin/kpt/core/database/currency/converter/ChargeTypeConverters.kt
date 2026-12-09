/*
 * Copyright 2024 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.database.currency.converter

import androidx.room3.ColumnTypeConverter
import co.touchlab.kermit.Logger
import kotlinx.serialization.json.Json
import kpt.core.base.crypto.FieldEncryptor
import kpt.core.base.database.annotation.DbConverters

private const val ENC_PREFIX = "ENC:"

/**
 * Room 3 [TypeConverter] collection for JSON-backed column types.
 *
 * Supports optional field-level encryption via [FieldEncryptor]. When an encryptor
 * is installed via [install], JSON strings are encrypted before storage and prefixed
 * with "ENC:" for format detection. Unencrypted (legacy) values are read transparently,
 * enabling crash-safe encrypt-on-write migration.
 *
 * Room 3 KMP instantiates converters via no-arg constructor. The [FieldEncryptor]
 * is injected post-construction through the [Companion.install] method, which must
 * be called before the first database operation.
 */
@DbConverters
class ChargeTypeConverters {

    /** Shared JSON codec. */
    companion object {
        @kotlin.concurrent.Volatile
        private var encryptor: FieldEncryptor? = null

        /**
         * Install a [FieldEncryptor] for all converter instances.
         * Call once during app initialization, before any database access.
         */
        fun install(fieldEncryptor: FieldEncryptor) {
            encryptor = fieldEncryptor
        }
    }

    /**
     * Fails closed: an encryption error propagates and fails the write. It used to be caught and the
     * PLAINTEXT stored instead — which, with Android encryption failing on every call, meant these
     * columns were plaintext on every Android install while the code claimed otherwise (KMPPT-102).
     * Only a platform that declares it cannot encrypt ([FieldEncryptor.isSupported] false: web)
     * stores the value unencrypted, and then without the [ENC_PREFIX] marker.
     */
    private fun encryptString(value: String): String {
        val enc = encryptor?.takeIf { it.isSupported } ?: return value
        return ENC_PREFIX + enc.encrypt(value)
    }

    private fun decryptString(value: String): String {
        if (!value.startsWith(ENC_PREFIX)) return value
        val raw = value.removePrefix(ENC_PREFIX)
        return encryptor?.runCatching { decrypt(raw) }
            ?.onFailure { Logger.d(tag = "ChargeTypeConverters") { "Decryption failed: ${it.message}" } }
            ?.getOrDefault(raw)
            ?: raw
    }

    /** Deserializes a JSON string to a nullable-int list. */
    @ColumnTypeConverter
    fun fromIntList(value: String): ArrayList<Int?> {
        return try {
            Json.decodeFromString(decryptString(value))
        } catch (e: Exception) {
            Logger.d(tag = "ChargeTypeConverters") { "Failed to decode int list: ${e.message}" }
            arrayListOf()
        }
    }

    /** Serializes a nullable-int list to a JSON string. */
    @ColumnTypeConverter
    fun toIntList(list: ArrayList<Int?>): String {
        return encryptString(Json.encodeToString(list))
    }
}
