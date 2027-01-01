/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.accounts.ui

import kpt.core.model.money.Account
import kpt.core.model.money.AccountKind
import kpt.core.model.money.BalanceSnapshot

/** Build a sample [Account] with sensible defaults; override only the fields a test cares about. */
internal fun sampleAccount(
    id: String = "acct-1",
    name: String = "Checking Account",
    kind: AccountKind = AccountKind.BANK,
    currencyCode: String = "USD",
    currentBalance: Double = 1_000.0,
    createdAtMs: Long = 1_700_000_000_000L,
    updatedAtMs: Long = 1_700_000_000_000L,
): Account = Account(
    id = id,
    name = name,
    kind = kind,
    currencyCode = currencyCode,
    currentBalance = currentBalance,
    createdAtMs = createdAtMs,
    updatedAtMs = updatedAtMs,
)

/** Build a sample [BalanceSnapshot]. */
internal fun sampleSnapshot(
    id: String = "snap-1",
    accountId: String = "acct-1",
    amount: Double = 1_000.0,
    recordedAtMs: Long = 1_700_000_000_000L,
): BalanceSnapshot = BalanceSnapshot(
    id = id,
    accountId = accountId,
    amount = amount,
    recordedAtMs = recordedAtMs,
)
