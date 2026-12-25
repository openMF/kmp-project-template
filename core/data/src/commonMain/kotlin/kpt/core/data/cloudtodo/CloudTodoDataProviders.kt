/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.data.cloudtodo

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kpt.core.base.data.annotation.DataProvider
import kpt.core.base.data.annotation.FromQualifier
import kpt.core.base.data.annotation.FromStore
import kpt.core.base.data.infra.NetworkMonitor
import kpt.core.base.database.infra.dao.BookkeeperDao
import kpt.core.base.observability.CrashReporter
import kpt.core.base.store.infra.impl.RoomBookkeeper
import kpt.core.base.store.mutation.delete.DeleteSync
import kpt.core.base.store.submit.RetryOnNetworkStatus
import kpt.core.database.cloudtodo.CloudTodoDao
import kpt.core.database.cloudtodo.toDomain
import kpt.core.model.cloudtodo.CloudTodo
import kpt.core.network.jsonplaceholder.api.JsonPlaceholderApi
import kpt.core.store.cloudtodo.impl.CLOUD_TODO_DELETE_KEY_PREFIX
import kpt.core.store.cloudtodo.impl.CLOUD_TODO_KEY_PREFIX
import kpt.core.store.cloudtodo.impl.CloudTodoKey
import kpt.core.store.cloudtodo.impl.CloudTodoSyncOrchestrator
import kpt.core.store.config.AppStoreIds
import org.mobilenativefoundation.store.store5.Bookkeeper
import org.mobilenativefoundation.store.store5.Store
import kotlin.time.Clock

/**
 * MUTABLE (offline-write) archetype wiring.
 *
 * The bookkeeper records failed writes for retry-on-reconnect and is injected into the core/store
 * MutableStore via Koin. Its `keySerializer` must stay in step with the prefix the store uses — the
 * lambda lives here, in a function body, rather than in an annotation.
 */
@DataProvider
fun provideCloudTodoBookkeeper(dao: BookkeeperDao): Bookkeeper<CloudTodoKey> =
    RoomBookkeeper(dao = dao, keySerializer = { "$CLOUD_TODO_KEY_PREFIX${it.id}" })

/**
 * A SECOND bookkeeper, for pending DELETE tombstones, under its own prefix and qualifier.
 *
 * Writes and deletes must not share one tombstone: the write replay rebuilds its payload from the
 * local row, and a deleted row has none — the two would be indistinguishable and the write replay
 * would silently drop the delete. Qualified because Koin matches `Bookkeeper<*>` by raw class.
 */
@DataProvider(qualifier = CLOUD_TODO_DELETE_BOOKKEEPER)
fun provideCloudTodoDeleteBookkeeper(dao: BookkeeperDao): Bookkeeper<CloudTodoKey> =
    RoomBookkeeper(dao = dao, keySerializer = { "$CLOUD_TODO_DELETE_KEY_PREFIX${it.id}" })

/**
 * The local-first delete (the `delete-sync` showcase): clears the row THROUGH the read store (its
 * source-of-truth `delete`, so every reader over `cloud_todos` drops it at once — never a DAO call
 * from the data layer), then syncs `DELETE /todos/{id}`; offline or on failure the key is tombstoned
 * in the delete bookkeeper and replayed by [provideCloudTodoSyncOrchestrator] on reconnect.
 *
 * Built once and shared by the repository (which calls `delete`) and the orchestrator (which calls
 * `retry`), so both act on the same tombstones.
 */
@DataProvider
fun provideCloudTodoDeleteSync(
    @FromStore(AppStoreIds.CloudTodo) readStore: Store<CloudTodoKey, CloudTodo>,
    api: JsonPlaceholderApi,
    @FromQualifier(CLOUD_TODO_DELETE_BOOKKEEPER) deleteBookkeeper: Bookkeeper<CloudTodoKey>,
    networkMonitor: NetworkMonitor,
): DeleteSync<CloudTodoKey> = DeleteSync(
    clearLocal = { key -> readStore.clear(key) },
    deleteEndpoint = { key -> api.deleteTodo(key.id) },
    bookkeeper = deleteBookkeeper,
    isOnline = { RetryOnNetworkStatus.OnlineOnly.shouldRetry(networkMonitor.networkStatus.first()) },
    now = { Clock.System.now().toEpochMilliseconds() },
)

/**
 * Eager: drains the cloud-todo write backlog on the offline -> online edge.
 *
 * The sibling features drain a SubmitOutbox of PAYLOADS via OfflineSubmitSyncer; the MutableStore
 * path records KEYS in the bookkeeper instead, so it needs this store-side counterpart. Without it
 * the bookkeeper recorded every failed offline write and nothing ever retried them (S5-SYNC). The
 * same drain replays pending DELETE tombstones through [DeleteSync.retry].
 *
 * `crashReporter` is nullable on purpose — it resolves with `getOrNull()`, so a fork that installs
 * no reporter still constructs the graph.
 */
@DataProvider(createdAtStart = true)
fun provideCloudTodoSyncOrchestrator(
    scope: CoroutineScope,
    networkMonitor: NetworkMonitor,
    bookkeeperDao: BookkeeperDao,
    bookkeeper: Bookkeeper<CloudTodoKey>,
    todoDao: CloudTodoDao,
    repository: CloudTodoRepository,
    deleteSync: DeleteSync<CloudTodoKey>,
    crashReporter: CrashReporter?,
): CloudTodoSyncOrchestrator = CloudTodoSyncOrchestrator(
    scope = scope,
    networkMonitor = networkMonitor,
    bookkeeperDao = bookkeeperDao,
    bookkeeper = bookkeeper,
    loadLocal = { key -> todoDao.getById(key.id)?.toDomain() },
    writeBlock = { todo -> repository.toggleCompleted(todo) },
    retryDelete = { key -> deleteSync.retry(key) },
    onReplayError = { t -> crashReporter?.recordException(t) },
).also { it.start() }

/** Koin qualifier of the delete-tombstone bookkeeper (see [provideCloudTodoDeleteBookkeeper]). */
const val CLOUD_TODO_DELETE_BOOKKEEPER: String = "bookkeeper.cloudTodoDelete"
