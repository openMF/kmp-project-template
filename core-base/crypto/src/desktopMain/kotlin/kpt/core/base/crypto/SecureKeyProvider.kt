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

import java.io.File
import java.nio.file.Files
import java.nio.file.StandardOpenOption
import java.nio.file.attribute.PosixFilePermission
import java.nio.file.attribute.PosixFilePermissions
import java.security.SecureRandom as JSecureRandom

private const val KEY_SIZE_BYTES = 32

/**
 * Desktop — a 256-bit key in a file readable by its owner only (`0600`, in a `0700` directory).
 *
 * This keeps the key out of backups, sync folders and other local accounts, but not away from a
 * process already running as this user. Moving it into the OS credential store (macOS Keychain,
 * Windows DPAPI, Linux Secret Service) is planned work, not something this file does.
 *
 * The directory keeps its historical name so existing installs keep decrypting their settings;
 * renaming it needs a migration and is tracked separately.
 *
 * @param dir where the key file lives. Tests pass a temporary directory.
 */
actual class SecureKeyProvider(
    private val dir: File = File(System.getProperty("user.home"), ".mifos-secure"),
) {
    private val keyFile: File get() = File(dir, "field_key.bin")

    /** `hasKey` on Desktop — whether the key file exists. */
    actual fun hasKey(): Boolean = keyFile.exists()

    /** `deleteKey` on Desktop — overwrites the key file with zeros, then deletes it. */
    actual fun deleteKey() {
        val file = keyFile
        if (!file.exists()) return
        runCatching { file.writeBytes(ByteArray(file.length().toInt())) }
        check(file.delete() || !file.exists()) { "Could not delete the encryption key at $file" }
    }

    /** The key bytes, or null if none exists yet. Re-applies owner-only permissions on every read. */
    internal fun existingKeyBytes(): ByteArray? {
        val file = keyFile
        if (!file.exists()) return null
        restrictToOwner(file)
        return file.readBytes().also { check(it.size == KEY_SIZE_BYTES) { "Encryption key file is corrupt" } }
    }

    /** The key, created on first use. Never replaces an existing key. */
    internal fun getOrCreateKeyBytes(): ByteArray = existingKeyBytes() ?: create()

    private fun create(): ByteArray {
        val key = ByteArray(KEY_SIZE_BYTES).also { JSecureRandom().nextBytes(it) }
        dir.mkdirs()
        restrictToOwner(dir, directory = true)
        val path = keyFile.toPath()
        if (supportsPosix(path.parent)) {
            Files.createFile(path, PosixFilePermissions.asFileAttribute(OWNER_FILE))
            Files.write(path, key, StandardOpenOption.WRITE)
        } else {
            Files.write(path, key, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)
            restrictToOwner(keyFile)
        }
        return key
    }

    private fun restrictToOwner(file: File, directory: Boolean = false) {
        val path = file.toPath()
        if (supportsPosix(path)) {
            Files.setPosixFilePermissions(path, if (directory) OWNER_DIR else OWNER_FILE)
        } else {
            // Windows: no POSIX bits. Drop access for everyone, then grant it back to the owner only.
            file.setReadable(false, false)
            file.setWritable(false, false)
            file.setReadable(true, true)
            file.setWritable(true, true)
            if (directory) {
                file.setExecutable(false, false)
                file.setExecutable(true, true)
            }
        }
    }

    private fun supportsPosix(path: java.nio.file.Path): Boolean =
        runCatching { "posix" in path.fileSystem.supportedFileAttributeViews() }.getOrDefault(false)

    private companion object {
        val OWNER_FILE: Set<PosixFilePermission> = PosixFilePermissions.fromString("rw-------")
        val OWNER_DIR: Set<PosixFilePermission> = PosixFilePermissions.fromString("rwx------")
    }
}
