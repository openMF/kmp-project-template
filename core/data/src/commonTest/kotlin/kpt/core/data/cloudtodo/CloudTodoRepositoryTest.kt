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

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kpt.core.base.store.mutation.BlockReason
import kpt.core.base.store.mutation.MutationResult
import kpt.core.base.store.mutation.delete.DeleteSync
import kpt.core.base.store.scope.CurrentOwner
import kpt.core.base.store.scope.OwnerScope
import kpt.core.base.store.scope.OwnerScopedStore
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.screen.ScreenStreamContext
import kpt.core.data.cloudtodo.impl.CloudTodoRepositoryImpl
import kpt.core.data.infra.InMemoryFetchedAtRepository
import kpt.core.data.infra.onlineNetworkMonitor
import kpt.core.data.infra.testMutationGateway
import kpt.core.database.cloudtodo.CloudTodoDao
import kpt.core.database.cloudtodo.CloudTodoEntity
import kpt.core.model.cloudtodo.CloudTodo
import kpt.core.network.jsonplaceholder.api.JsonPlaceholderApi
import kpt.core.network.jsonplaceholder.dto.CloudTodoDto
import kpt.core.store.cloudtodo.impl.CloudTodoKey
import kpt.core.store.cloudtodo.impl.provideCloudTodoListStore
import kpt.core.store.cloudtodo.impl.provideCloudTodoReadStore
import kpt.core.store.cloudtodo.impl.provideCloudTodoStore
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.mobilenativefoundation.store.store5.Bookkeeper
import org.mobilenativefoundation.store.store5.StoreReadResponse
import org.mobilenativefoundation.store.store5.StoreReadResponseOrigin
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Locks the MUTABLE-archetype demo repo's gateway-routed write path — the one place a demo repository
 * routes a mutation through the [kpt.core.base.store.mutation.MutationGateway] (`OnlineRequired`) rather
 * than a plain `MutableStore.write`. Exercises the REAL gateway seam via [testMutationGateway] (no fake
 * gateway), so the OnlineRequired contract is asserted end-to-end at the repository boundary.
 *
 * Also locks the two write-side showcases that live here: the idempotency key is the SAME across a
 * failed write and its retry and changes once the write lands; the local-first delete clears the row
 * before the network is consulted and tombstones the DELETE when offline.
 */
class CloudTodoRepositoryTest {

    private val api = FakeJsonPlaceholderApi()
    private val dao = FakeCloudTodoDao()
    private val bookkeeper = FakeBookkeeper<CloudTodoKey>()
    private val deleteBookkeeper = FakeBookkeeper<CloudTodoKey>()

    // asScreenStream self-resolves its ScreenStreamContext from Koin, so a test that collects a
    // stream registers the read-path infra bundle for the duration of the test.
    @BeforeTest
    fun startKoinForScreenStream() {
        startKoin {
            modules(
                module {
                    single { ScreenStreamContext(onlineNetworkMonitor(), InMemoryFetchedAtRepository()) }
                },
            )
        }
    }

    @AfterTest
    fun stopKoinAfterTest() = stopKoin()

    private fun repo(online: Boolean, ownerId: Long = 1L): CloudTodoRepositoryImpl {
        val readStore = provideCloudTodoReadStore(api, dao)
        return CloudTodoRepositoryImpl(
            readStore = readStore,
            writeStore = provideCloudTodoStore(api, dao, bookkeeper),
            gateway = testMutationGateway(isOnline = online),
            deleteSync = DeleteSync(
                clearLocal = { key -> readStore.clear(key) },
                deleteEndpoint = { key -> api.deleteTodo(key.id) },
                bookkeeper = deleteBookkeeper,
                isOnline = { online },
                now = { 1L },
            ),
            // In production store-ksp performs exactly this wrapping from `scope = Owner`.
            listStore = OwnerScopedStore(
                owner = CurrentOwner {
                    flowOf(StoreReadResponse.Data(OwnerScope(ownerId), StoreReadResponseOrigin.SourceOfTruth))
                },
                byOwner = provideCloudTodoListStore(api),
            ),
        )
    }

    // ─── owner-scoped-store ──────────────────────────────────────────────────

    @Test
    fun myTodos_areFetchedForTheSignedInOwnerOnly() = runTest {
        val list = repo(online = true, ownerId = 2L).myTodosStream(backgroundScope)
        val settled = list.state.first { it is ScreenState.Content<*> }

        @Suppress("UNCHECKED_CAST")
        val content = settled as ScreenState.Content<List<CloudTodo>>
        assertEquals(listOf<Int?>(2), api.todosRequestedFor, "the owner is injected as the fetch key, never passed")
        assertEquals(listOf("todo-2-a", "todo-2-b"), content.data.map { it.title })
    }

    @Test
    fun completeOnline_whenOffline_isBlocked_andWritesNothing() = runTest {
        val r = repo(online = false)
            .completeOnline(CloudTodo(id = 1, title = "buy milk", completed = false))
        val blocked = assertIs<MutationResult.Blocked>(r)
        assertEquals(BlockReason.OFFLINE, blocked.reason)
        assertFalse(api.updateCalled, "OnlineRequired offline must not touch the network")
        assertNull(dao.getById(1), "OnlineRequired offline must not write locally (no optimistic state)")
    }

    @Test
    fun completeOnline_whenOnline_appliesAndMarksCompleted() = runTest {
        val r = repo(online = true)
            .completeOnline(CloudTodo(id = 2, title = "pay rent", completed = false))
        val applied = assertIs<MutationResult.Applied<CloudTodo>>(r)
        assertTrue(applied.value.completed, "the applied value is the completed todo")
        assertTrue(applied.synced, "an online OnlineRequired write is synced")
        assertTrue(api.updateCalled, "OnlineRequired online must reach the network")
        assertEquals(true, dao.getById(2)?.completed, "the write-through persists the completed row")
    }

    // ─── idempotent-submit ───────────────────────────────────────────────────

    @Test
    fun idempotencyKey_isReusedAcrossAFailedWriteAndItsRetry_thenRotatesOnceLanded() = runTest {
        val r = repo(online = true)
        val todo = CloudTodo(id = 3, title = "call bank", completed = false)

        api.failNextUpdate = true
        r.toggleCompleted(todo) // the PUT throws → the Bookkeeper records it, the key stays in flight
        r.toggleCompleted(todo) // the replay (here: a second attempt) carries the SAME header
        assertEquals(2, api.idempotencyKeys.size)
        assertEquals(api.idempotencyKeys[0], api.idempotencyKeys[1], "a retried intent keeps its key")

        r.toggleCompleted(todo) // a new intent after the write landed
        assertEquals(3, api.idempotencyKeys.size)
        assertNotEquals(api.idempotencyKeys[1], api.idempotencyKeys[2], "a landed write ends the intent")
    }

    // ─── delete-sync ─────────────────────────────────────────────────────────

    @Test
    fun delete_whenOnline_clearsTheRowAndLandsTheNetworkDelete() = runTest {
        dao.upsert(CloudTodoEntity(id = 4, title = "old", completed = false))
        val landed = repo(online = true).delete(CloudTodo(id = 4, title = "old", completed = false))

        assertTrue(landed)
        assertNull(dao.getById(4), "the row is gone from the source of truth")
        assertEquals(listOf(4), api.deleted, "the network DELETE was issued")
        assertNull(deleteBookkeeper.getLastFailedSync(CloudTodoKey(4)), "nothing left to retry")
    }

    @Test
    fun delete_whenOffline_clearsTheRowAndTombstonesTheNetworkDelete() = runTest {
        dao.upsert(CloudTodoEntity(id = 5, title = "old", completed = false))
        val landed = repo(online = false).delete(CloudTodo(id = 5, title = "old", completed = false))

        assertFalse(landed)
        assertNull(dao.getById(5), "local-first: the row is gone even offline")
        assertTrue(api.deleted.isEmpty(), "offline, the network is not touched")
        assertEquals(1L, deleteBookkeeper.getLastFailedSync(CloudTodoKey(5)), "the DELETE is tombstoned for the drain")
    }
}

private class FakeCloudTodoDao : CloudTodoDao {
    private val rows = mutableMapOf<Int, CloudTodoEntity>()
    override fun observeById(id: Int): Flow<CloudTodoEntity?> = flow { emit(rows[id]) }
    override suspend fun getById(id: Int): CloudTodoEntity? = rows[id]
    override suspend fun upsert(entity: CloudTodoEntity) {
        rows[entity.id] = entity
    }
    override suspend fun deleteById(id: Int) {
        rows.remove(id)
    }
    override suspend fun deleteAll() {
        rows.clear()
    }
}

private class FakeJsonPlaceholderApi : JsonPlaceholderApi {
    var updateCalled = false
    var failNextUpdate = false
    val idempotencyKeys = mutableListOf<String>()
    val deleted = mutableListOf<Int>()
    val todosRequestedFor = mutableListOf<Int?>()
    override suspend fun getTodo(id: Int): CloudTodoDto =
        CloudTodoDto(id = id, title = "todo-$id", completed = false)
    override suspend fun getTodos(userId: Int?): List<CloudTodoDto> {
        todosRequestedFor += userId
        return listOf(
            CloudTodoDto(id = 10, title = "todo-$userId-a", completed = false, userId = userId ?: 0),
            CloudTodoDto(id = 11, title = "todo-$userId-b", completed = true, userId = userId ?: 0),
        )
    }
    override suspend fun updateTodo(id: Int, todo: CloudTodoDto, idempotencyKey: String): CloudTodoDto {
        updateCalled = true
        idempotencyKeys += idempotencyKey
        if (failNextUpdate) {
            failNextUpdate = false
            error("network down")
        }
        return todo // the server echoes the write back
    }
    override suspend fun deleteTodo(id: Int) {
        deleted += id
    }
}

private class FakeBookkeeper<K : Any> : Bookkeeper<K> {
    private val failed = mutableMapOf<K, Long>()
    override suspend fun getLastFailedSync(key: K): Long? = failed[key]
    override suspend fun setLastFailedSync(key: K, timestamp: Long): Boolean {
        failed[key] = timestamp
        return true
    }
    override suspend fun clear(key: K): Boolean = failed.remove(key) != null
    override suspend fun clearAll(): Boolean {
        failed.clear()
        return true
    }
}
