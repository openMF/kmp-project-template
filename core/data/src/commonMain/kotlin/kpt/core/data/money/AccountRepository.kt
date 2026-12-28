/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.data.money

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.model.money.Account
import kpt.core.model.money.BalanceSnapshot

/**
 * User's manual accounts and their balance history — purely local persistence, no remote sync.
 *
 * Backs the F1 Accounts & net worth feature (Money Toolkit). Reads are reactive: the list and
 * detail screens consume [ScreenDataStream]s; the net-worth figures and the sparkline series are
 * plain [Flow]s folded at the data layer. Writes are `suspend`: [upsert] / [delete] manage the
 * account record, and [recordBalance] appends a [BalanceSnapshot] and updates the account's
 * current balance in one call. Edit UX wraps [upsert] in a `SubmitHandler`.
 */
interface AccountRepository {

    /** Observe all accounts as a Store5-backed [ScreenDataStream] (offline-local) for the list screen. */
    fun accountsStream(scope: CoroutineScope): ScreenDataStream<List<Account>>

    /** Observe a single account as a [ScreenDataStream] (absent id → Empty) for the detail screen. */
    fun accountDetailStream(id: String, scope: CoroutineScope): ScreenDataStream<Account>

    /**
     * Plain list flow of all accounts — for a FORM's account picker, where the caller needs the
     * values (not a screen's loading/empty/error states). Offline-local, same source as
     * [accountsStream], so a ViewModel reads a flow rather than re-wrapping the stream's `.state`.
     */
    fun accounts(): Flow<List<Account>>

    /** Net worth: assets add their balance, liabilities subtract it. Reactive, computed in SQL. */
    fun netWorth(): Flow<Double>

    /** Sum of asset balances (every kind that is not a liability). */
    fun totalAssets(): Flow<Double>

    /** Sum of liability balances. */
    fun totalLiabilities(): Flow<Double>

    /** Reactive account count. */
    fun accountCount(): Flow<Int>

    /** Observe one account's balance snapshots, newest first — the detail trend + history. */
    fun accountSnapshots(accountId: String): Flow<List<BalanceSnapshot>>

    /**
     * The net-worth trend as a chronological series of points, oldest first — folded from every
     * account's balance snapshots (liabilities subtract). Drives the Home net-worth sparkline.
     */
    fun netWorthTrend(): Flow<List<Double>>

    /** Insert-or-replace an account by [Account.id]. Idempotent. */
    suspend fun upsert(account: Account)

    /** Delete an account by id and remove its balance snapshots. No-op if absent. */
    suspend fun delete(id: String)

    /**
     * Record a new balance for an account: append a [BalanceSnapshot] and update the account's
     * current balance. [recordedAtMs] defaults to now at the call site.
     */
    suspend fun recordBalance(accountId: String, amount: Double, recordedAtMs: Long)

    /**
     * Move an account's current balance by [delta] (signed: positive raises it, negative lowers it)
     * without recording a history snapshot. The cross-feature seam the F2 ledger uses when a linked
     * transaction is added, edited or removed. No-op when [accountId] is absent.
     */
    suspend fun adjustBalance(accountId: String, delta: Double, atMs: Long)
}
