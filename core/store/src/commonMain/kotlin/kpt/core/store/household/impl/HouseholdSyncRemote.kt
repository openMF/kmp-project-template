/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.store.household.impl

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kpt.core.model.household.SharedExpense

/**
 * The household cloud-sync DEMO remote (F8).
 *
 * The template ships no backend of its own, so this in-app, in-memory service stands in for the
 * "Supabase-style" remote the design calls for — it lets the MUTABLE write-sync + conflict machinery
 * be shown end-to-end without a server, secrets or sign-in (the same spirit as the keyless public
 * APIs the other demos use). A fork that wants real sync replaces this one class with a Ktorfit client.
 *
 * [push] mirrors one local write and returns the AUTHORITATIVE server echo. If the server already
 * holds a newer value for that id — which the demo seeds once via [seed] to showcase conflict
 * resolution — it returns THAT value, and the caller's [SharedExpenseConflictResolver] detects the
 * divergence. Otherwise it stores and echoes the client value. Idempotent by id, so a replayed write
 * (same [idempotencyKey]) is applied once.
 */
class HouseholdSyncRemote {
    private val mutex = Mutex()
    private val server = mutableMapOf<String, SharedExpense>()
    private val appliedKeys = mutableSetOf<String>()

    /** Pre-seed a server-side value — the demo's one conflict injection. */
    suspend fun seed(expense: SharedExpense) {
        mutex.withLock { server[expense.id] = expense }
    }

    /** Overwrite the server value unconditionally — the "keep mine" conflict resolution. */
    suspend fun forcePush(expense: SharedExpense, idempotencyKey: String) {
        mutex.withLock {
            server[expense.id] = expense
            appliedKeys += idempotencyKey
        }
    }

    /**
     * Mirror a local write to the demo remote.
     *
     * @param expense the client value to push.
     * @param idempotencyKey the same key across retries of one intent (accepted for the showcase; the
     *   in-memory map is already idempotent by id).
     * @return the server echo — a pre-seeded diverging value when one is newer, else [expense].
     */
    suspend fun push(expense: SharedExpense, idempotencyKey: String): SharedExpense = mutex.withLock {
        val existing = server[expense.id]
        when {
            // Server holds a newer (seeded) value — return theirs; the resolver flags the divergence.
            existing != null && existing.updatedAtMs > expense.updatedAtMs -> existing
            // The same intent already landed (a Bookkeeper-style replay) — apply once, echo the stored value.
            idempotencyKey in appliedKeys -> server[expense.id] ?: expense
            else -> {
                server[expense.id] = expense
                appliedKeys += idempotencyKey
                expense
            }
        }
    }
}
