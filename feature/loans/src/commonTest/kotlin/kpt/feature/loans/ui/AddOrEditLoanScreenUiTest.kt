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

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlinx.coroutines.runBlocking
import kpt.core.base.store.submit.draft.FormDraft
import kpt.core.base.store.submit.draft.FormDraftJson
import kpt.core.base.ui.submit.FormDraftTestTags
import kpt.core.designsystem.theme.KptTheme
import kotlin.test.Test

/**
 * Compose Multiplatform UI test for [AddOrEditLoanScreen].
 *
 * Renders the real screen with a fake-backed [EditLoanViewModel] (no Koin) wrapped in
 * [KptTheme], and asserts the root scaffold test-tag is visible.
 *
 * Two tests cover the two code paths of [AddOrEditLoanScreen]: "add new loan" (`loanId = null`)
 * and "edit existing loan" (`loanId` non-null). In both paths the Scaffold is always composed
 * regardless of form state (RULE-KMP-COMPOSE-UITEST-001 CU-1..CU-3).
 */
@OptIn(ExperimentalTestApi::class)
class AddOrEditLoanScreenUiTest {

    /**
     * "Add new loan" path — [loanId] is null, [EditLoanViewModel] starts with a blank form.
     */
    @Test
    fun scaffoldIsDisplayedInAddMode() = runComposeUiTest {
        val vm = EditLoanViewModel(
            repository = FakeLoanRepository(),
            outbox = InMemorySubmitOutbox(),
            drafts = InMemoryFormDraftRepository(),
            tracker = recordingLoansTracker(),
            loanId = null,
        )
        setContent {
            KptTheme {
                AddOrEditLoanScreen(
                    loanId = null,
                    onBackClick = {},
                    onSaved = {},
                    viewModel = vm,
                )
            }
        }
        onNodeWithTag(TestTags.AddOrEditLoan.SCAFFOLD).assertIsDisplayed()
    }

    /**
     * Submit-button showcase: the form's `SubmitButton` carries the validity gate — a blank add
     * form is Idle (not Submitting), yet the button stays disabled until the form is valid.
     */
    @Test
    fun submitButtonIsDisabledWhileTheFormIsInvalid() = runComposeUiTest {
        val vm = EditLoanViewModel(
            repository = FakeLoanRepository(),
            outbox = InMemorySubmitOutbox(),
            drafts = InMemoryFormDraftRepository(),
            tracker = recordingLoansTracker(),
            loanId = null,
        )
        setContent {
            KptTheme {
                AddOrEditLoanScreen(loanId = null, onBackClick = {}, onSaved = {}, viewModel = vm)
            }
        }
        // The long form scrolls; the button sits below the fold, so assert existence + state.
        onNodeWithTag(TestTags.AddOrEditLoan.SUBMIT).assertExists().assertIsNotEnabled()
    }

    /**
     * "Edit existing loan" path — [loanId] is non-null. The repo has no matching record so the
     * form stays at its defaults; the Scaffold is still composed and tagged correctly.
     */
    @Test
    fun scaffoldIsDisplayedInEditMode() = runComposeUiTest {
        val repo = FakeLoanRepository()
        val vm = EditLoanViewModel(
            repository = repo,
            outbox = InMemorySubmitOutbox(),
            drafts = InMemoryFormDraftRepository(),
            tracker = recordingLoansTracker(),
            loanId = "loan-edit-id",
        )
        setContent {
            KptTheme {
                AddOrEditLoanScreen(
                    loanId = "loan-edit-id",
                    onBackClick = {},
                    onSaved = {},
                    viewModel = vm,
                )
            }
        }
        onNodeWithTag(TestTags.AddOrEditLoan.SCAFFOLD).assertIsDisplayed()
    }

    /**
     * Form-draft resume: a kept resume-only draft shows the banner in add mode; typing enables
     * "Save & exit"; Discard hides the banner. Edit mode shows neither.
     */
    @Test
    fun addModeOffersTheKeptDraftAndSaveExit() = runComposeUiTest {
        val drafts = InMemoryFormDraftRepository()
        runBlocking {
            drafts.saveResumeOnly(
                slot = EditLoanViewModel.NEW_LOAN_KEY,
                draft = FormDraft(
                    form = EditLoanViewModel.FORM_KEY,
                    title = "Car loan",
                    payload = "{}",
                    state = FormDraftJson.encode(LoanFormState.serializer(), LoanFormState(name = "Car loan")),
                ),
            )
        }
        val vm = EditLoanViewModel(
            repository = FakeLoanRepository(),
            outbox = InMemorySubmitOutbox(),
            drafts = drafts,
            tracker = recordingLoansTracker(),
            loanId = null,
        )
        setContent {
            KptTheme {
                AddOrEditLoanScreen(loanId = null, onBackClick = {}, onSaved = {}, viewModel = vm)
            }
        }

        onNodeWithTag(FormDraftTestTags.BANNER).assertIsDisplayed()
        onNodeWithTag(TestTags.AddOrEditLoan.SAVE_EXIT).assertIsNotEnabled()

        vm.onResumeSavedForm()
        waitForIdle()
        onNodeWithTag(FormDraftTestTags.BANNER).assertDoesNotExist()
        onNodeWithTag(TestTags.AddOrEditLoan.SAVE_EXIT).assertIsEnabled()
    }

    @Test
    fun editModeHasNoSaveExitAction() = runComposeUiTest {
        val vm = EditLoanViewModel(
            repository = FakeLoanRepository(),
            outbox = InMemorySubmitOutbox(),
            drafts = InMemoryFormDraftRepository(),
            tracker = recordingLoansTracker(),
            loanId = "loan-edit-id",
        )
        setContent {
            KptTheme {
                AddOrEditLoanScreen(loanId = "loan-edit-id", onBackClick = {}, onSaved = {}, viewModel = vm)
            }
        }
        onNodeWithTag(TestTags.AddOrEditLoan.SAVE_EXIT).assertDoesNotExist()
    }
}
