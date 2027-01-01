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
import androidx.compose.ui.test.v2.runComposeUiTest
import kpt.core.designsystem.theme.KptTheme
import kotlin.test.Test

/** Compose UI test for [AddOrEditAccountScreen] (RULE-KMP-COMPOSE-UITEST-001). */
@OptIn(ExperimentalTestApi::class)
class AddOrEditAccountScreenUiTest {

    @Test
    fun formFieldsAndSaveAreDisplayed() = runComposeUiTest {
        val repo = FakeAccountRepository()
        val viewModel = EditAccountViewModel(repo, accountId = null)
        setContent {
            KptTheme {
                AddOrEditAccountScreen(
                    accountId = null,
                    onBackClick = {},
                    onSaved = {},
                    viewModel = viewModel,
                )
            }
        }
        onNodeWithTag(TestTags.AddOrEditAccount.SCAFFOLD).assertIsDisplayed()
        onNodeWithTag(TestTags.AddOrEditAccount.NAME).assertIsDisplayed()
        onNodeWithTag(TestTags.AddOrEditAccount.KIND).assertIsDisplayed()
        onNodeWithTag(TestTags.AddOrEditAccount.CURRENCY).assertIsDisplayed()
        onNodeWithTag(TestTags.AddOrEditAccount.BALANCE).assertIsDisplayed()
        onNodeWithTag(TestTags.AddOrEditAccount.SAVE).assertIsDisplayed()
    }
}
