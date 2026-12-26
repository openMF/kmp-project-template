/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.macro.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kpt.core.base.store.screen.ScreenState
import kpt.core.designsystem.theme.KptTheme
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Compose Multiplatform UI test for [CountryMacroScreen].
 *
 * Builds the real [CountryMacroViewModel] with a [FakeMacroIndicatorsRepository]
 * (returns persistent Loading streams — no network, no Koin), wraps the screen in
 * [KptTheme], and asserts the always-rendered scaffold root is displayed.
 *
 * The assertion targets [TestTags.CountryMacro.SCREEN] which is applied to the
 * outermost [androidx.compose.material3.Scaffold] modifier — rendered in every
 * load state (Loading / Error / Content).
 */
@OptIn(ExperimentalTestApi::class)
class CountryMacroScreenUiTest {

    @Test
    fun screenIsDisplayed() = runComposeUiTest {
        val viewModel = CountryMacroViewModel(
            initialCountryCode = "US",
            repository = FakeMacroIndicatorsRepository(),
        )
        setContent {
            KptTheme {
                CountryMacroScreen(
                    countryCode = "US",
                    onBackClick = {},
                    onPickCountry = {},
                    onOpenIndicator = {},
                    viewModel = viewModel,
                )
            }
        }
        onNodeWithTag(TestTags.CountryMacro.SCREEN).assertIsDisplayed()
    }

    /**
     * Screen-state-cta showcase: a card whose read succeeded with nothing to show renders the
     * framework empty slot with a "Pick another country" CTA, and the CTA opens the picker.
     */
    @Test
    fun emptyCardOffersPickAnotherCountry() = runComposeUiTest {
        var pickerOpened = false
        setContent {
            KptTheme {
                // The stateless body is the designated test seam: the unemployment cell is Empty
                // while the other two still load, exactly the per-card independence the layout gives.
                CountryMacroScreenContent(
                    uiState = MacroUiState(countryCode = "US", unemployment = ScreenState.Empty),
                    onBackClick = {},
                    onPickCountry = { pickerOpened = true },
                    onOpenIndicator = {},
                    onRefreshAll = {},
                    onRetryIndicator = {},
                )
            }
        }
        // Index 2 is the unemployment card. The card chrome is clickable, which merges its
        // descendants' semantics, so the slot and its CTA are addressed on the unmerged tree.
        onNodeWithTag(TestTags.CountryMacro.EMPTY_PREFIX + 2, useUnmergedTree = true).assertIsDisplayed()
        onNodeWithText("Pick another country", useUnmergedTree = true).assertIsDisplayed().performClick()
        assertTrue(pickerOpened, "the empty slot's CTA opens the country picker")
    }
}
