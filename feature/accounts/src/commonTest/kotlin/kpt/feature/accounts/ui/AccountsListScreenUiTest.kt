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

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kpt.core.designsystem.theme.KptTheme
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Compose Multiplatform UI test for [AccountsListScreen] — renders the real screen with a
 * fake-backed [AccountsListViewModel] (no Koin) wrapped in [KptTheme], and asserts stable
 * `testTag` nodes. Per-screen UI tests live in the screen's OWN module `commonTest`
 * (RULE-KMP-COMPOSE-UITEST-001 CU-1..CU-3).
 */
@OptIn(ExperimentalTestApi::class)
class AccountsListScreenUiTest {

    @Test
    fun fabAndNetWorthHeroAreDisplayed() = runComposeUiTest {
        val repo = FakeAccountRepository().apply { seedAccounts(sampleAccount(id = "a1")) }
        val viewModel = AccountsListViewModel(repo)
        setContent {
            KptTheme {
                AccountsListScreen(
                    onBackClick = {},
                    onAddAccountClick = {},
                    onAccountClick = {},
                    viewModel = viewModel,
                )
            }
        }
        onNodeWithTag(TestTags.AccountsList.FAB).assertIsDisplayed()
        onNodeWithTag(TestTags.AccountsList.NET_WORTH).assertIsDisplayed()
    }

    @Test
    fun tappingAnAccountRowInvokesTheClickCallback() = runComposeUiTest {
        val repo = FakeAccountRepository().apply { seedAccounts(sampleAccount(id = "a1")) }
        val viewModel = AccountsListViewModel(repo)
        var clicked: String? = null
        setContent {
            KptTheme {
                AccountsListScreen(
                    onBackClick = {},
                    onAddAccountClick = {},
                    onAccountClick = { clicked = it },
                    viewModel = viewModel,
                )
            }
        }
        onNodeWithTag("${TestTags.AccountsList.ROW}_a1").performClick()
        assertEquals("a1", clicked)
    }
}
