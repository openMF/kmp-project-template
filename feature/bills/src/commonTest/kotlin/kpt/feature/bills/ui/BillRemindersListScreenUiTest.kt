/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.bills.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlinx.coroutines.runBlocking
import kpt.core.designsystem.theme.KptTheme
import kpt.feature.bills.testing.FakeBillReminderRepository
import kpt.feature.bills.testing.FakeBillReminderScheduler
import kpt.feature.bills.testing.RecordingToast
import kpt.feature.bills.testing.bill
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Compose Multiplatform UI test for [BillRemindersListScreen] (RULE-KMP-COMPOSE-UITEST-001
 * CU-1..CU-3).
 *
 * Renders the real screen with a fake-backed [BillRemindersListViewModel] (no Koin) wrapped
 * in [KptTheme] (spacing + MaterialTheme), and asserts the FAB is displayed. The FAB lives
 * in `Scaffold.floatingActionButton` and is always present regardless of repository state,
 * making it the most stable anchor for CU-1.
 *
 * Per-screen tests live in the screen's OWN module `commonTest`, so `internal` composables
 * in `kpt.feature.bills.ui` are reachable — no visibility change needed. The fakes in
 * `kpt.feature.bills.testing` are also `internal` and visible from this same module.
 */
@OptIn(ExperimentalTestApi::class)
class BillRemindersListScreenUiTest {

    @Test
    fun fabIsDisplayed() = runComposeUiTest {
        val viewModel = BillRemindersListViewModel(
            repository = FakeBillReminderRepository(),
            scheduler = FakeBillReminderScheduler(),
        )
        setContent {
            KptTheme {
                BillRemindersListScreen(
                    onBackClick = {},
                    onAddBillClick = {},
                    onEditBillClick = {},
                    viewModel = viewModel,
                    toast = RecordingToast(),
                )
            }
        }
        onNodeWithTag(TestTags.BillsList.FAB).assertIsDisplayed()
    }

    /** Motion showcase: the summary hero (its amount bounces on total change) renders over seeded bills. */
    @Test
    fun summaryHeroIsDisplayedWithSeededBills() = runComposeUiTest {
        val repo = FakeBillReminderRepository()
        runBlocking { repo.upsert(bill(id = "a", name = "Rent")) }
        val viewModel = BillRemindersListViewModel(
            repository = repo,
            scheduler = FakeBillReminderScheduler(),
        )
        setContent {
            KptTheme {
                BillRemindersListScreen(
                    onBackClick = {},
                    onAddBillClick = {},
                    onEditBillClick = {},
                    viewModel = viewModel,
                    toast = RecordingToast(),
                )
            }
        }
        onNodeWithTag(TestTags.BillsList.SUMMARY_HERO).assertIsDisplayed()
    }

    @Test
    fun selectingTwoBillsAndMarkingPaidShowsBatchBarAndClearsSelection() = runComposeUiTest {
        val repo = FakeBillReminderRepository()
        runBlocking {
            repo.upsert(bill(id = "a", name = "Rent"))
            repo.upsert(bill(id = "b", name = "Power"))
            repo.upsert(bill(id = "c", name = "Water"))
        }
        val viewModel = BillRemindersListViewModel(
            repository = repo,
            scheduler = FakeBillReminderScheduler(),
        )
        val toast = RecordingToast()
        setContent {
            KptTheme {
                BillRemindersListScreen(
                    onBackClick = {},
                    onAddBillClick = {},
                    onEditBillClick = {},
                    viewModel = viewModel,
                    toast = toast,
                )
            }
        }
        onNodeWithTag(TestTags.BillsList.BATCH_BAR).assertDoesNotExist()

        onNodeWithTag(TestTags.BillsList.SELECT_MODE).performClick()
        onNodeWithTag(TestTags.BillsList.BATCH_BAR).assertIsDisplayed()
        onNodeWithTag(TestTags.BillsList.FAB).assertDoesNotExist()
        onNodeWithTag(TestTags.BillsList.MARK_SELECTED_PAID).assertIsNotEnabled()

        onNodeWithTag("${TestTags.BillsList.ROW_CHECKBOX}_a").performClick()
        onNodeWithTag("${TestTags.BillsList.ROW_CHECKBOX}_b").performClick()
        onNodeWithTag(TestTags.BillsList.MARK_SELECTED_PAID).assertIsEnabled().performClick()
        waitForIdle()

        onNodeWithTag(TestTags.BillsList.BATCH_BAR).assertDoesNotExist()
        onNodeWithTag(TestTags.BillsList.FAB).assertIsDisplayed()
        waitUntil(timeoutMillis = 5_000) { toast.messages.isNotEmpty() }
        assertEquals(listOf("2 bills marked paid"), toast.messages)
    }
}
