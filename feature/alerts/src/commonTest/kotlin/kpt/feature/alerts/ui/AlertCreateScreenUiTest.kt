/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.alerts.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.submit.SubmitState
import kpt.core.base.ui.submit.SubmitButtonTestTags
import kpt.core.designsystem.theme.KptTheme
import kpt.core.model.alerts.AlertDirection
import kpt.core.model.alerts.PriceAlert
import kotlin.test.Test

/**
 * Compose UI tests for [AlertCreateScreenContent] — the stateless body is the designated test seam
 * (no Koin, no repository). Locks the submit-button showcase: the form's submit is the framework
 * `SubmitButton`, so its enabled flag is the form's gate ANDed with "not Submitting", and the
 * in-flight progress ring appears without the screen wiring either.
 */
@OptIn(ExperimentalTestApi::class)
class AlertCreateScreenUiTest {

    private val payload = PriceAlert(
        id = "draft",
        coinId = "bitcoin",
        direction = AlertDirection.ABOVE,
        targetValue = 1.0,
        createdAtMs = 0L,
    )

    @Test
    fun submitIsDisabledUntilTheFormCanSubmit() = runComposeUiTest {
        setContent {
            KptTheme {
                content(form = AlertFormState(), submit = SubmitState.Idle)
            }
        }
        onNodeWithTag(TestTags.AlertCreate.SUBMIT).assertIsNotEnabled()
    }

    @Test
    fun submitIsEnabledForAValidIdleForm() = runComposeUiTest {
        setContent {
            KptTheme {
                content(form = AlertFormState(coinId = "bitcoin", targetValueText = "65000"), submit = SubmitState.Idle)
            }
        }
        onNodeWithTag(TestTags.AlertCreate.SUBMIT).assertIsEnabled()
    }

    @Test
    fun submittingDisablesTheButtonAndShowsProgress() = runComposeUiTest {
        setContent {
            KptTheme {
                content(
                    form = AlertFormState(coinId = "bitcoin", targetValueText = "65000"),
                    submit = SubmitState.Submitting(),
                )
            }
        }
        onNodeWithTag(TestTags.AlertCreate.SUBMIT).assertIsNotEnabled()
        onNodeWithTag(SubmitButtonTestTags.PROGRESS, useUnmergedTree = true).assertExists()
    }

    @androidx.compose.runtime.Composable
    private fun content(form: AlertFormState, submit: SubmitState<PriceAlert>) {
        AlertCreateScreenContent(
            form = form,
            screenState = ScreenState.Content(payload),
            submitState = submit,
            hasResumableDraft = false,
            onBackClick = {},
            onSubmitted = {},
            onCoinIdChange = {},
            onDirectionChange = {},
            onTargetValueChange = {},
            onSubmit = {},
            onRetry = {},
            onResume = {},
            onDiscardSavedDraft = {},
            onStartFresh = {},
        )
    }
}
