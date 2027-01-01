/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
@file:OptIn(kpt.core.base.store.screen.ExperimentalScreenDataStreamTestingApi::class)

package kpt.feature.goals.ui

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.screen.screenDataStreamForTesting
import kpt.core.data.money.AccountRepository
import kpt.core.model.money.Account
import kpt.core.model.money.BalanceSnapshot

/**
 * Minimal [AccountRepository] stub for the contribution-form test — only [accountsStream] (the
 * optional source-account picker's options) carries data; the rest return empty. The real
 * cross-feature balance seam (the account debit) lives in `core/data` and is exercised there +
 * on-device; [lastAdjust] records a debit if one is ever routed through this stub.
 */
internal class FakeAccountRepositoryStub(accounts: List<Account> = emptyList()) : AccountRepository {
    private val state = MutableStateFlow(accounts)

    /** The last (accountId, delta) passed to [adjustBalance], or null. */
    var lastAdjust: Pair<String, Double>? = null
        private set

    override fun accountsStream(scope: CoroutineScope): ScreenDataStream<List<Account>> =
        screenDataStreamForTesting(
            state.map { if (it.isEmpty()) ScreenState.Empty else ScreenState.Content(it) },
        )

    override fun accountDetailStream(id: String, scope: CoroutineScope): ScreenDataStream<Account> =
        screenDataStreamForTesting(flowOf(ScreenState.Empty))

    override fun netWorth(): Flow<Double> = flowOf(0.0)
    override fun totalAssets(): Flow<Double> = flowOf(0.0)
    override fun totalLiabilities(): Flow<Double> = flowOf(0.0)
    override fun accountCount(): Flow<Int> = flowOf(0)
    override fun accounts(): Flow<List<Account>> = state
    override fun accountSnapshots(accountId: String): Flow<List<BalanceSnapshot>> = flowOf(emptyList())
    override fun netWorthTrend(): Flow<List<Double>> = flowOf(emptyList())
    override suspend fun upsert(account: Account) = Unit
    override suspend fun delete(id: String) = Unit
    override suspend fun recordBalance(accountId: String, amount: Double, recordedAtMs: Long) = Unit
    override suspend fun adjustBalance(accountId: String, delta: Double, atMs: Long) {
        lastAdjust = accountId to delta
    }
}
