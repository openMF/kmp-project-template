/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.store.cloudtodo

import kotlinx.coroutines.test.runTest
import kpt.core.store.cloudtodo.impl.CloudTodoIdempotency
import kpt.core.store.cloudtodo.impl.CloudTodoKey
import kpt.core.store.cloudtodo.impl.toCloudTodoDeleteKeyOrNull
import kpt.core.store.cloudtodo.impl.toCloudTodoKeyOrNull
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

/** The idempotency-key contract and the two bookkeeper namespaces that must never be confused. */
class CloudTodoIdempotencyTest {

    @Test
    fun sameKeyUntilCleared_thenAFreshOne() = runTest {
        val idempotency = CloudTodoIdempotency()
        val first = idempotency.keyFor(CloudTodoKey(1))
        assertEquals(first, idempotency.keyFor(CloudTodoKey(1)), "a retry of the same intent reuses the key")
        assertNotEquals(first, idempotency.keyFor(CloudTodoKey(2)), "another todo is another intent")

        idempotency.clear(CloudTodoKey(1))
        assertNotEquals(first, idempotency.keyFor(CloudTodoKey(1)), "once landed, a new intent gets a new key")
    }

    @Test
    fun writeAndDeleteTombstonesLiveInDisjointNamespaces() {
        assertEquals(CloudTodoKey(7), "cloudTodo:7".toCloudTodoKeyOrNull())
        assertNull("cloudTodo:7".toCloudTodoDeleteKeyOrNull())

        assertEquals(CloudTodoKey(7), "cloudTodoDelete:7".toCloudTodoDeleteKeyOrNull())
        assertNull("cloudTodoDelete:7".toCloudTodoKeyOrNull(), "a delete tombstone is never replayed as a write")

        assertNull("alerts:7".toCloudTodoKeyOrNull())
        assertNull("alerts:7".toCloudTodoDeleteKeyOrNull())
    }
}
