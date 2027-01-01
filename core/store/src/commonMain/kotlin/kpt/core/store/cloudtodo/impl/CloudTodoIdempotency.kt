/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.store.cloudtodo.impl

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kpt.core.base.store.submit.IdempotencyKey

/**
 * One idempotency key per in-flight cloud-todo write — the `idempotent-submit` showcase.
 *
 * The contract [IdempotencyKey] documents: generate ONE key per user intent and send the SAME key on
 * every retry of that intent. The Updater asks [keyFor] before each `PUT`; while the write has not
 * landed the key is kept, so the Bookkeeper replay on reconnect re-sends the identical header and a
 * de-duplicating server applies the toggle once. [clear] forgets the key once the server answered.
 *
 * In-memory on purpose, like [IdempotencyKey] itself: a key must survive a retry, not a process death
 * (a restart re-reads the row from Room and starts a new intent).
 */
class CloudTodoIdempotency {
    private val mutex = Mutex()
    private val inFlight = mutableMapOf<CloudTodoKey, String>()

    /** The key for [key]'s current intent: the one still in flight, or a fresh one. */
    suspend fun keyFor(key: CloudTodoKey): String = mutex.withLock {
        inFlight.getOrPut(key) { IdempotencyKey.generate() }
    }

    /** The write landed: the next write for [key] is a new intent. */
    suspend fun clear(key: CloudTodoKey) {
        mutex.withLock { inFlight.remove(key) }
    }
}
