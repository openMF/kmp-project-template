/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.store.money.impl

import kotlinx.coroutines.flow.map
import kpt.core.base.store.annotation.CacheKey
import kpt.core.base.store.annotation.StoreProvider
import kpt.core.base.store.infra.StoreFactory
import kpt.core.database.money.dao.AccountDao
import kpt.core.database.money.entity.AccountEntity
import kpt.core.model.money.Account
import org.mobilenativefoundation.store.store5.MutableStore
import org.mobilenativefoundation.store.store5.SourceOfTruth
import org.mobilenativefoundation.store.store5.Store

/**
 * Build an offline-only [Store] for the user's manual accounts.
 *
 * Backed exclusively by [AccountDao] (OFFLINE_LOCAL_ONLY archetype) — accounts are
 * user-managed local records with no remote sync. The repository layer writes via the
 * mutable store below; this store surfaces the full list reactively, grouped by kind.
 *
 * Key: [Unit] — returns all accounts in the DAO's default order (kind, then name). Per-account
 * observation (`observeById`) and the balance-snapshot reads are handled by the repository.
 *
 * The DAO reader is a plain Room `Flow`; Room's InvalidationTracker re-emits to live collectors
 * after writes even when Room 3 alpha05's async InvalidationTracker fails to fan out on wasmJs
 * (see `core-base/database/.../invalidation/README.md`). A no-op on Android/Desktop/iOS.
 */
@StoreProvider(id = "accounts")
@CacheKey(name = "LIST", key = "accounts")
@CacheKey(fn = "item", key = "account:{id}", params = ["id:String"])
fun provideAccountsStore(dao: AccountDao): Store<Unit, List<Account>> = StoreFactory.createOfflineStore(
    sourceOfTruth = SourceOfTruth.of(
        // Emit the DOMAIN model — the entity→domain map lives in the SourceOfTruth (read-path contract).
        reader = { _: Unit ->
            dao.observeAll().map { rows -> rows.map(AccountEntity::toDomain) }
        },
        writer = { _: Unit, accounts: List<Account> -> accounts.forEach { dao.upsert(it.toEntity()) } },
        delete = { _: Unit -> dao.deleteAll() },
        deleteAll = { dao.deleteAll() },
    ),
)

/**
 * Keyed per-account detail [Store] (`Store<String, Account>`) — emits the DOMAIN [Account] for a
 * single id, or no-data (→ Empty) when absent. Backs the detail screen's account read.
 * Repository-internal (not DI-registered) — reads the same DAO the list store clears.
 */
// store-binding: internal — repository-internal; AccountRepository calls it directly.
fun provideAccountDetailStore(dao: AccountDao): Store<String, Account> = StoreFactory.createOfflineStore(
    sourceOfTruth = SourceOfTruth.of(
        reader = { id: String -> dao.observeById(id).map { it?.toDomain() } },
        writer = { _: String, _: Account -> },
        delete = { id: String -> dao.deleteById(id) },
        deleteAll = { dao.deleteAll() },
    ),
)

/**
 * Per-item WRITE store for accounts (keyed by account id). Every account mutation flows through
 * `store.write` / `store.clear`, so the repository never touches the DAO for upsert/delete — the
 * SoT writer/delete are the single DAO callers. Local-only
 * ([StoreFactory.createOfflineMutableStore] — no-op Updater); the writer/delete are plain DAO
 * writes so the paired [provideAccountsStore] read collectors re-emit on wasmJs.
 */
@StoreProvider(id = "accountsMutable", logout = false)
fun provideAccountsWriteStore(dao: AccountDao): MutableStore<String, Account> =
    StoreFactory.createOfflineMutableStore(
        sourceOfTruth = SourceOfTruth.of(
            reader = { id: String -> dao.observeById(id).map { it?.toDomain() } },
            writer = { _: String, account: Account -> dao.upsert(account.toEntity()) },
            delete = { id: String -> dao.deleteById(id) },
            deleteAll = { dao.deleteAll() },
        ),
    )
