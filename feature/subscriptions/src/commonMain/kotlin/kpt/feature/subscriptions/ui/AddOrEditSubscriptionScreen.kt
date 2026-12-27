/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.subscriptions.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kpt.core.base.store.submit.SubmitState
import kpt.core.base.ui.submit.SubmitButton
import kpt.core.designsystem.theme.spacing
import kpt.core.model.subscriptions.Cadence
import kpt.core.model.subscriptions.SubscriptionKind
import kpt.feature.subscriptions.generated.resources.Res
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_cadence_monthly
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_cadence_weekly
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_cadence_yearly
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_form_add_title
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_form_amount_label
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_form_cadence_label
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_form_cancel_cd
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_form_category_label
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_form_due_label
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_form_edit_title
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_form_kind_label
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_form_name_label
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_form_save
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_kind_bill
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_kind_subscription
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * Add or edit a bill / subscription: name, a Bill/Subscription toggle, amount, a Weekly/Monthly/
 * Yearly cadence toggle, an optional next-due date, and an optional category. Save upserts via
 * `SubmitButton`; on success the screen pops back. Built to the Stitch `subscription-addedit` frame.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOrEditSubscriptionScreen(
    subscriptionId: String?,
    onBackClick: () -> Unit,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditSubscriptionViewModel = koinViewModel(key = subscriptionId) { parametersOf(subscriptionId) },
) {
    val sp = MaterialTheme.spacing
    val submitState by viewModel.saveSubmit.state.collectAsStateWithLifecycle()

    LaunchedEffect(submitState) {
        if (submitState is SubmitState.Submitted<*>) onSaved()
    }

    Scaffold(
        modifier = modifier.testTag(TestTags.AddOrEditSubscription.SCAFFOLD),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (viewModel.isEditMode) {
                                Res.string.screens_subscriptions_form_edit_title
                            } else {
                                Res.string.screens_subscriptions_form_add_title
                            },
                        ),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.Close, stringResource(Res.string.screens_subscriptions_form_cancel_cd))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = sp.lg, vertical = sp.md)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(sp.lg),
        ) {
            OutlinedTextField(
                value = viewModel.nameText,
                onValueChange = viewModel::onNameChange,
                label = { Text(stringResource(Res.string.screens_subscriptions_form_name_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.AddOrEditSubscription.NAME),
            )
            Column(verticalArrangement = Arrangement.spacedBy(sp.xs)) {
                Text(
                    text = stringResource(Res.string.screens_subscriptions_form_kind_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth().testTag(TestTags.AddOrEditSubscription.KIND),
                ) {
                    SegmentedButton(
                        selected = viewModel.kind == SubscriptionKind.BILL,
                        onClick = { viewModel.onKindChange(SubscriptionKind.BILL) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    ) { Text(stringResource(Res.string.screens_subscriptions_kind_bill)) }
                    SegmentedButton(
                        selected = viewModel.kind == SubscriptionKind.SUBSCRIPTION,
                        onClick = { viewModel.onKindChange(SubscriptionKind.SUBSCRIPTION) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    ) { Text(stringResource(Res.string.screens_subscriptions_kind_subscription)) }
                }
            }
            OutlinedTextField(
                value = viewModel.amountText,
                onValueChange = viewModel::onAmountChange,
                label = { Text(stringResource(Res.string.screens_subscriptions_form_amount_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.AddOrEditSubscription.AMOUNT),
            )
            Column(verticalArrangement = Arrangement.spacedBy(sp.xs)) {
                Text(
                    text = stringResource(Res.string.screens_subscriptions_form_cadence_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth().testTag(TestTags.AddOrEditSubscription.CADENCE),
                ) {
                    SegmentedButton(
                        selected = viewModel.cadence == Cadence.WEEKLY,
                        onClick = { viewModel.onCadenceChange(Cadence.WEEKLY) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                    ) { Text(stringResource(Res.string.screens_subscriptions_cadence_weekly)) }
                    SegmentedButton(
                        selected = viewModel.cadence == Cadence.MONTHLY,
                        onClick = { viewModel.onCadenceChange(Cadence.MONTHLY) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                    ) { Text(stringResource(Res.string.screens_subscriptions_cadence_monthly)) }
                    SegmentedButton(
                        selected = viewModel.cadence == Cadence.YEARLY,
                        onClick = { viewModel.onCadenceChange(Cadence.YEARLY) },
                        shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                    ) { Text(stringResource(Res.string.screens_subscriptions_cadence_yearly)) }
                }
            }
            OutlinedTextField(
                value = viewModel.dueText,
                onValueChange = viewModel::onDueChange,
                label = { Text(stringResource(Res.string.screens_subscriptions_form_due_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.AddOrEditSubscription.DUE),
            )
            OutlinedTextField(
                value = viewModel.categoryText,
                onValueChange = viewModel::onCategoryChange,
                label = { Text(stringResource(Res.string.screens_subscriptions_form_category_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            SubmitButton(
                state = submitState,
                onClick = viewModel::save,
                enabled = viewModel.canSave,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.AddOrEditSubscription.SAVE),
            ) {
                Text(stringResource(Res.string.screens_subscriptions_form_save))
            }
        }
    }
}
