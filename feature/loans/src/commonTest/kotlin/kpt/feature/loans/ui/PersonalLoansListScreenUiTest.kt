/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.loans.ui

import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kpt.core.designsystem.theme.KptTheme
import kotlin.test.Test
import kotlin.test.assertNull

/**
 * Compose Multiplatform UI test for [PersonalLoansListScreen] — the harness proof that
 * `runComposeUiTest` (commonTest) executes against a real feature screen in this template.
 *
 * Renders the real screen with a fake-backed [PersonalLoansListViewModel] (no Koin) wrapped
 * in [KptTheme] (spacing + MaterialTheme), and asserts a stable `testTag` node. Per-screen
 * UI tests live in the screen's OWN module `commonTest`, so `internal` ScreenContent is
 * reachable — no visibility change needed (RULE-KMP-COMPOSE-UITEST-001 CU-1..CU-3).
 */
@OptIn(ExperimentalTestApi::class)
class PersonalLoansListScreenUiTest {

    @Test
    fun fabIsDisplayed() = runComposeUiTest {
        val viewModel = PersonalLoansListViewModel(FakeLoanRepository(), recordingLoansTracker())
        setContent {
            KptTheme {
                PersonalLoansListScreen(
                    onBackClick = {},
                    onAddLoanClick = {},
                    onLoanClick = {},
                    onEditLoanClick = {},
                    onAmortizationClick = {},
                    viewModel = viewModel,
                    toast = RecordingToast(),
                )
            }
        }
        onNodeWithTag(TestTags.LoansList.FAB).assertIsDisplayed()
    }

    /**
     * Adaptive-panes showcase. The default test window is wider than the expanded breakpoint, so the
     * list-detail scaffold shows both panes: tapping a row selects it IN the detail pane (the
     * placeholder gives way to the pane) instead of pushing the detail route.
     */
    @Test
    fun onAWideWindowTappingARowOpensTheDetailBesideTheList() = runComposeUiTest {
        val repository = FakeLoanRepository().apply { seed(sampleLoan(id = "loan-1")) }
        val viewModel = PersonalLoansListViewModel(repository, recordingLoansTracker())
        var pushed: String? = null
        setContent {
            KptTheme {
                PersonalLoansListScreen(
                    onBackClick = {},
                    onAddLoanClick = {},
                    onLoanClick = { pushed = it },
                    onEditLoanClick = {},
                    onAmortizationClick = {},
                    viewModel = viewModel,
                    toast = RecordingToast(),
                    detailPane = { loanId, _ -> Text("detail:$loanId", Modifier.testTag("detail_$loanId")) },
                )
            }
        }
        onNodeWithTag(TestTags.LoansList.PANES).assertExists()
        onNodeWithTag(TestTags.LoansList.DETAIL_PLACEHOLDER).assertIsDisplayed()

        onNodeWithTag("${TestTags.LoansList.ROW}_loan-1").performClick()

        onNodeWithTag("detail_loan-1").assertIsDisplayed()
        assertNull(pushed)
    }
}
