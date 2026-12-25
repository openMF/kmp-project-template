/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.data.cloudtodo.impl

import kotlinx.coroutines.CoroutineScope
import kpt.core.base.data.annotation.FromStore
import kpt.core.base.data.annotation.RepositoryBinding
import kpt.core.base.store.mutation.MutationGateway
import kpt.core.base.store.mutation.MutationPolicy
import kpt.core.base.store.mutation.MutationResult
import kpt.core.base.store.mutation.delete.DeleteSync
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.asScreenStream
import kpt.core.data.cloudtodo.CloudTodoRepository
import kpt.core.model.cloudtodo.CloudTodo
import kpt.core.store.cloudtodo.impl.CloudTodoKey
import kpt.core.store.config.AppCacheKeys
import kpt.core.store.config.AppStoreIds
import org.mobilenativefoundation.store.store5.MutableStore
import org.mobilenativefoundation.store.store5.Store
import org.mobilenativefoundation.store.store5.StoreWriteRequest

/**
 * The MUTABLE (offline-write) Store5 archetype, wired end to end: reads stream from Room, a toggle
 * writes through the Updater, and a write that fails offline is left to the Bookkeeper to retry.
 *
 * Split into a read half and a write half because Store5 models them as separate types. Both sit on
 * the same table, which is what makes an optimistic write visible in the read stream immediately.
 *
 * Also the home of the `delete-sync` showcase: [delete] runs the framework [DeleteSync] — the row is
 * cleared through the read store (so every reader over `cloud_todos` drops it at once) and the
 * network DELETE is synced, or tombstoned for the sync orchestrator to retry on reconnect.
 *
 * @param readStore `createStore` read half — drives `asScreenStream`.
 * @param writeStore `createMutableStore` write half — drives the Updater (PUT) + Bookkeeper.
 *   Both are backed by the same `cloud_todos` Room table, so a write is reflected in the read stream.
 * @param gateway the single write door for policy-bearing mutations.
 * @param deleteSync the local-first delete, built once in `CloudTodoDataProviders` so the sync
 *   orchestrator retries the SAME tombstones this repository writes.
 * @param listStore the owner-scoped list. Declared `scope = Owner`, so store-ksp hands this class a
 *   `Store<Unit, …>` already wrapped in `OwnerScopedStore` — the owner is injected, not passed.
 */
@RepositoryBinding(binds = CloudTodoRepository::class)
class CloudTodoRepositoryImpl(
    @FromStore(AppStoreIds.CloudTodo) private val readStore: Store<CloudTodoKey, CloudTodo>,
    @FromStore(AppStoreIds.CloudTodoMutable) private val writeStore: MutableStore<CloudTodoKey, CloudTodo>,
    private val gateway: MutationGateway,
    private val deleteSync: DeleteSync<CloudTodoKey>,
    @FromStore(AppStoreIds.CloudTodoList) private val listStore: Store<Unit, List<CloudTodo>>,
) : CloudTodoRepository {

    override fun todoStream(id: Int, scope: CoroutineScope): ScreenDataStream<CloudTodo> =
        readStore.asScreenStream(
            key = CloudTodoKey(id),
            cacheKey = AppCacheKeys.CloudTodo.item(id),
            scope = scope,
        )

    override fun myTodosStream(scope: CoroutineScope): ScreenDataStream<List<CloudTodo>> =
        listStore.asScreenStream(
            key = Unit,
            cacheKey = AppCacheKeys.CloudTodoList.LIST,
            scope = scope,
        )

    override suspend fun toggleCompleted(todo: CloudTodo) {
        val updated = todo.copy(completed = !todo.completed)
        // MutableStore.write drives the Updater (PUT); on failure the Bookkeeper records it for
        // retry on reconnect. The optimistic local value is persisted to the Room SoT immediately,
        // so the read store's asScreenStream re-emits it (same `cloud_todos` table).
        writeStore.write(
            StoreWriteRequest.of<CloudTodoKey, CloudTodo, Any>(
                key = CloudTodoKey(updated.id),
                value = updated,
            ),
        )
    }

    override suspend fun completeOnline(todo: CloudTodo): MutationResult<CloudTodo> =
        // OnlineRequired: the gateway awaits the network PUT (via writeStore's Updater) and ingests the
        // server record; offline it returns Blocked WITHOUT writing locally — no unconfirmed optimistic
        // state, unlike toggleCompleted. The single write door owns the connectivity + ingest decision.
        gateway.upsert(
            store = writeStore,
            key = CloudTodoKey(todo.id),
            value = todo.copy(completed = true),
            policy = MutationPolicy.OnlineRequired,
        )

    override suspend fun delete(todo: CloudTodo): Boolean = deleteSync.delete(CloudTodoKey(todo.id))
}
