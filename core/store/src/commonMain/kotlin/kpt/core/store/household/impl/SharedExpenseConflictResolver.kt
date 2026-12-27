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

import kpt.core.base.store.infra.ConflictStrategy
import kpt.core.model.household.SharedExpense

/**
 * The named conflict surface for the household cloud-sync showcase (S5-CONFLICT), mirroring
 * `CloudTodoConflictResolver`.
 *
 * When a shared-expense write is mirrored to the remote, the server echo is reconciled against the
 * client value HERE — the one point both exist. [resolve] returns the winning value AND whether the
 * two sides genuinely diverged on a user-visible field, so the caller can tell "server echoed what we
 * sent" (plain success) from "server had something else" (a conflict the user must resolve). The
 * default [ConflictStrategy.ClientWins] keeps the user's local amount authoritative (offline-first).
 */
class SharedExpenseConflictResolver(
    private val strategy: ConflictStrategy<SharedExpense> = ConflictStrategy.ClientWins(),
) {

    /** Outcome of reconciling one server echo against the client value. */
    data class Resolution(
        /** The value to persist — whichever side [strategy] selected. */
        val value: SharedExpense,
        /** True when server and client disagreed on a user-visible field (amount or description). */
        val diverged: Boolean,
    )

    /**
     * Reconciles a server echo against the client value. Divergence is judged on the user-visible
     * fields (amount, description) only, so a server that rewrites a timestamp is not a conflict.
     *
     * @param server the value the remote returned.
     * @param client the value optimistically written locally.
     */
    fun resolve(server: SharedExpense, client: SharedExpense): Resolution = Resolution(
        value = strategy.resolve(server = server, client = client),
        diverged = server.amount != client.amount || server.description != client.description,
    )
}
