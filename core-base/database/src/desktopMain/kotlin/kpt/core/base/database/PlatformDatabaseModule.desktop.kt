/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.base.database

import androidx.room3.RoomDatabase
import androidx.sqlite.SQLiteDriver
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import io.github.pasichdev.sealite.SealiteDriver
import io.github.pasichdev.sealite.SealiteKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Desktop (JVM) Koin module that builds the fork's [RoomDatabase] singleton [T].
 *
 * INFRA (owner: template). The OS-appropriate data directory is derived from the
 * generated [naming].desktopDirName (per-fork, collision-free); driver, dispatcher and
 * destructive-migration fallback are template-owned here so `core/database` stays free
 * of platform builder code. See `kpt.core.database.di.DatabaseModule`.
 *
 * The driver is [desktopDatabaseDriver]: a plaintext [BundledSQLiteDriver] by default, or a
 * SQLCipher-encrypted [SealiteDriver] when a [DatabaseKeyProvider] is bound (KMPPT-107 F1).
 */
inline fun <reified T : RoomDatabase> platformDatabaseModule(naming: DatabaseNaming): Module = module {
    includes(databaseWipeModule(naming))
    single<T> {
        AppDatabaseFactory(databaseDirName = naming.desktopDirName)
            .createDatabase<T>(databaseName = naming.fileName)
            .fallbackToDestructiveMigration(dropAllTables = true)
            .fallbackToDestructiveMigrationOnDowngrade(false)
            .setDriver(desktopDatabaseDriver(getOrNull()))
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    }
}

/**
 * Picks the SQLite driver for desktop: plaintext [BundledSQLiteDriver] when no [keyProvider] is bound
 * (the neutral template), else a SQLCipher [SealiteDriver] keyed by the provider's 32-byte key. The
 * key is resolved with [runBlocking] because Room's `build()` is synchronous; it is read once per
 * process and held by the driver for the life of the connection pool (SQLCipher re-keys every open),
 * so it is not zeroed here. `@PublishedApi` because the public inline builder above calls it.
 */
@PublishedApi
internal fun desktopDatabaseDriver(keyProvider: DatabaseKeyProvider?): SQLiteDriver =
    if (keyProvider == null) {
        BundledSQLiteDriver()
    } else {
        SealiteKey.raw(runBlocking { keyProvider.key() }).use { SealiteDriver(it) }
    }
