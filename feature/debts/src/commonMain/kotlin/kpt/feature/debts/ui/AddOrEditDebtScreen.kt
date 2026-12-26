/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.debts.ui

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
import kpt.core.model.debts.DebtKind
import kpt.feature.debts.generated.resources.Res
import kpt.feature.debts.generated.resources.screens_debts_form_add_title
import kpt.feature.debts.generated.resources.screens_debts_form_apr_label
import kpt.feature.debts.generated.resources.screens_debts_form_balance_label
import kpt.feature.debts.generated.resources.screens_debts_form_cancel_cd
import kpt.feature.debts.generated.resources.screens_debts_form_due_day_label
import kpt.feature.debts.generated.resources.screens_debts_form_edit_title
import kpt.feature.debts.generated.resources.screens_debts_form_kind_label
import kpt.feature.debts.generated.resources.screens_debts_form_min_label
import kpt.feature.debts.generated.resources.screens_debts_form_name_label
import kpt.feature.debts.generated.resources.screens_debts_form_save
import kpt.feature.debts.generated.resources.screens_debts_kind_credit_card
import kpt.feature.debts.generated.resources.screens_debts_kind_loan
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * Add or edit a debt: name, a Loan/Credit-card toggle, current balance, APR, minimum payment, and
 * an optional due day. Save upserts via `SubmitButton`; on success the screen pops back. Built to
 * the Stitch `debt-addedit` frame.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOrEditDebtScreen(
    debtId: String?,
    onBackClick: () -> Unit,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditDebtViewModel = koinViewModel(key = debtId) { parametersOf(debtId) },
) {
    val sp = MaterialTheme.spacing
    val submitState by viewModel.saveSubmit.state.collectAsStateWithLifecycle()

    LaunchedEffect(submitState) {
        if (submitState is SubmitState.Submitted<*>) onSaved()
    }

    Scaffold(
        modifier = modifier.testTag(TestTags.AddOrEditDebt.SCAFFOLD),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (viewModel.isEditMode) {
                                Res.string.screens_debts_form_edit_title
                            } else {
                                Res.string.screens_debts_form_add_title
                            },
                        ),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.Close, stringResource(Res.string.screens_debts_form_cancel_cd))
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
                label = { Text(stringResource(Res.string.screens_debts_form_name_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.AddOrEditDebt.NAME),
            )
            Column(verticalArrangement = Arrangement.spacedBy(sp.xs)) {
                Text(
                    text = stringResource(Res.string.screens_debts_form_kind_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth().testTag(TestTags.AddOrEditDebt.KIND),
                ) {
                    SegmentedButton(
                        selected = viewModel.kind == DebtKind.LOAN,
                        onClick = { viewModel.onKindChange(DebtKind.LOAN) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    ) { Text(stringResource(Res.string.screens_debts_kind_loan)) }
                    SegmentedButton(
                        selected = viewModel.kind == DebtKind.CREDIT_CARD,
                        onClick = { viewModel.onKindChange(DebtKind.CREDIT_CARD) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    ) { Text(stringResource(Res.string.screens_debts_kind_credit_card)) }
                }
            }
            OutlinedTextField(
                value = viewModel.balanceText,
                onValueChange = viewModel::onBalanceChange,
                label = { Text(stringResource(Res.string.screens_debts_form_balance_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.AddOrEditDebt.BALANCE),
            )
            OutlinedTextField(
                value = viewModel.aprText,
                onValueChange = viewModel::onAprChange,
                label = { Text(stringResource(Res.string.screens_debts_form_apr_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.AddOrEditDebt.APR),
            )
            OutlinedTextField(
                value = viewModel.minPaymentText,
                onValueChange = viewModel::onMinPaymentChange,
                label = { Text(stringResource(Res.string.screens_debts_form_min_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.AddOrEditDebt.MIN_PAYMENT),
            )
            OutlinedTextField(
                value = viewModel.dueDayText,
                onValueChange = viewModel::onDueDayChange,
                label = { Text(stringResource(Res.string.screens_debts_form_due_day_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            SubmitButton(
                state = submitState,
                onClick = viewModel::save,
                enabled = viewModel.canSave,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.AddOrEditDebt.SAVE),
            ) {
                Text(stringResource(Res.string.screens_debts_form_save))
            }
        }
    }
}
