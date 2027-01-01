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
import kotlin.test.assertTrue

/** Compose UI test for [AccountDetailScreen] (RULE-KMP-COMPOSE-UITEST-001). */
@OptIn(ExperimentalTestApi::class)
class AccountDetailScreenUiTest {

    @Test
    fun detailActionsAreDisplayed() = runComposeUiTest {
        val repo = FakeAccountRepository().apply { seedAccounts(sampleAccount(id = "a1", name = "Checking")) }
        val viewModel = AccountDetailViewModel(repo, accountId = "a1")
        setContent {
            KptTheme {
                AccountDetailScreen(
                    accountId = "a1",
                    onBackClick = {},
                    onEditClick = {},
                    onDeleted = {},
                    viewModel = viewModel,
                )
            }
        }
        onNodeWithTag(TestTags.AccountDetail.SCAFFOLD).assertIsDisplayed()
        onNodeWithTag(TestTags.AccountDetail.EDIT).assertIsDisplayed()
        onNodeWithTag(TestTags.AccountDetail.DELETE).assertIsDisplayed()
        onNodeWithTag(TestTags.AccountDetail.UPDATE_BALANCE).assertIsDisplayed()
    }

    @Test
    fun confirmingDeleteInvokesOnDeleted() = runComposeUiTest {
        val repo = FakeAccountRepository().apply { seedAccounts(sampleAccount(id = "a1")) }
        val viewModel = AccountDetailViewModel(repo, accountId = "a1")
        var deleted = false
        setContent {
            KptTheme {
                AccountDetailScreen(
                    accountId = "a1",
                    onBackClick = {},
                    onEditClick = {},
                    onDeleted = { deleted = true },
                    viewModel = viewModel,
                )
            }
        }
        onNodeWithTag(TestTags.AccountDetail.DELETE).performClick()
        onNodeWithTag(TestTags.AccountDetail.DELETE_CONFIRM).assertIsDisplayed()
        onNodeWithTag(TestTags.AccountDetail.DELETE_CONFIRM).performClick()
        assertTrue(deleted)
    }
}
