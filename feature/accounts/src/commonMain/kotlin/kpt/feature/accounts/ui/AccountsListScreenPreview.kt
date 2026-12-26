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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kpt.core.designsystem.theme.KptTheme
import kpt.core.model.money.Account
import kpt.core.model.money.AccountKind

/*
 * @Preview siblings for the device-free CMP render tier (SCREENSHOT_TEST.md CMP-PRIMARY).
 * The render tier's `AndroidComposablePreviewScanner` auto-discovers these from commonMain and renders
 * them off `desktopTest` — no emulator, no Robolectric.
 *
 * `AccountsListScreen` / `AccountDetailScreen` / `AddOrEditAccountScreen` are not previewed directly:
 * they resolve their ViewModels through Koin. The stateless pieces below — the net-worth hero and the
 * account row — are what carry the design, so they are the render-tier goldens.
 *
 * Literals below are PREVIEW FIXTURE DATA — never reachable from the running app.
 */

internal fun previewAccount(
    id: String = "acct-1",
    name: String = "Checking Account",
    kind: AccountKind = AccountKind.BANK,
    currentBalance: Double = 11_738.25,
) = Account(
    id = id,
    name = name,
    kind = kind,
    currencyCode = "USD",
    currentBalance = currentBalance,
    createdAtMs = 1_700_000_000_000L,
    updatedAtMs = 1_700_000_000_000L,
)

private fun previewAccounts() = listOf(
    previewAccount(),
    previewAccount(id = "acct-2", name = "Cash Wallet", kind = AccountKind.CASH, currentBalance = 420.0),
    previewAccount(id = "acct-3", name = "Rainy-day Fund", kind = AccountKind.SAVINGS, currentBalance = 8_500.0),
    previewAccount(id = "acct-4", name = "Car Loan", kind = AccountKind.LOAN, currentBalance = 14_200.0),
)

private fun previewUiState(accounts: List<Account>) = AccountsListUiState(
    accounts = accounts,
    netWorth = accounts.sumOf { it.netWorthContribution },
    totalAssets = accounts.filterNot { it.isLiability }.sumOf { it.currentBalance },
    totalLiabilities = accounts.filter { it.isLiability }.sumOf { it.currentBalance },
)

@Preview
@Composable
internal fun NetWorthHeroPreview() {
    KptTheme {
        NetWorthHero(
            ui = previewUiState(previewAccounts()),
            trend = listOf(4_200.0, 4_800.0, 5_500.0, 6_000.0, 6_458.25),
        )
    }
}

@Preview
@Composable
internal fun NetWorthHeroEmptyPreview() {
    // Zero accounts still renders the hero — zeroed net worth and no sparkline (fewer than two
    // trend points) rather than a blank card. This is the first thing a new user sees, and the
    // state a populated-only fixture never covers.
    KptTheme {
        NetWorthHero(
            ui = previewUiState(emptyList()),
            trend = emptyList(),
        )
    }
}

@Preview
@Composable
internal fun AccountRowCardPreview() {
    // An asset row and a liability (loan) row together — the loan tints its balance negative, the
    // one visual rule the row has to get right.
    KptTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AccountRowCard(account = previewAccount(), onClick = {})
            AccountRowCard(
                account = previewAccount(
                    id = "acct-4",
                    name = "Car Loan",
                    kind = AccountKind.LOAN,
                    currentBalance = 14_200.0,
                ),
                onClick = {},
            )
        }
    }
}
