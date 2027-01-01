/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.transactions.ui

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
import kpt.core.model.ledger.TransactionCategory
import kpt.core.model.ledger.TransactionType
import kpt.feature.transactions.generated.resources.Res
import kpt.feature.transactions.generated.resources.screens_transactions_form_account_label
import kpt.feature.transactions.generated.resources.screens_transactions_form_account_none
import kpt.feature.transactions.generated.resources.screens_transactions_form_add_title
import kpt.feature.transactions.generated.resources.screens_transactions_form_amount_label
import kpt.feature.transactions.generated.resources.screens_transactions_form_cancel_cd
import kpt.feature.transactions.generated.resources.screens_transactions_form_category_label
import kpt.feature.transactions.generated.resources.screens_transactions_form_edit_title
import kpt.feature.transactions.generated.resources.screens_transactions_form_note_label
import kpt.feature.transactions.generated.resources.screens_transactions_form_save
import kpt.feature.transactions.generated.resources.screens_transactions_form_type_expense
import kpt.feature.transactions.generated.resources.screens_transactions_form_type_income
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * Add or edit a transaction: an income/expense segmented toggle, amount, category picker, optional
 * account picker (F1 accounts), and a note. Save wraps a local Room commit in `SubmitButton`
 * (`SubmitState`) and adjusts the linked account's balance via the repository seam; on success the
 * screen pops back.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOrEditTransactionScreen(
    transactionId: String?,
    onBackClick: () -> Unit,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditTransactionViewModel = koinViewModel(key = transactionId) { parametersOf(transactionId) },
) {
    val sp = MaterialTheme.spacing
    val submitState by viewModel.saveSubmit.state.collectAsStateWithLifecycle()
    val accounts by viewModel.accountOptions.collectAsStateWithLifecycle()

    LaunchedEffect(submitState) {
        if (submitState is SubmitState.Submitted<*>) onSaved()
    }

    Scaffold(
        modifier = modifier.testTag(TestTags.AddOrEditTransaction.SCAFFOLD),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (viewModel.isEditMode) {
                                Res.string.screens_transactions_form_edit_title
                            } else {
                                Res.string.screens_transactions_form_add_title
                            },
                        ),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.Close, stringResource(Res.string.screens_transactions_form_cancel_cd))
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
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.fillMaxWidth().testTag(TestTags.AddOrEditTransaction.TYPE),
            ) {
                SegmentedButton(
                    selected = viewModel.type == TransactionType.INCOME,
                    onClick = { viewModel.onTypeChange(TransactionType.INCOME) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                ) { Text(stringResource(Res.string.screens_transactions_form_type_income)) }
                SegmentedButton(
                    selected = viewModel.type == TransactionType.EXPENSE,
                    onClick = { viewModel.onTypeChange(TransactionType.EXPENSE) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                ) { Text(stringResource(Res.string.screens_transactions_form_type_expense)) }
            }

            OutlinedTextField(
                value = viewModel.amountText,
                onValueChange = viewModel::onAmountChange,
                label = { Text(stringResource(Res.string.screens_transactions_form_amount_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.AddOrEditTransaction.AMOUNT),
            )

            EnumDropdownField(
                label = stringResource(Res.string.screens_transactions_form_category_label),
                selectedLabel = transactionCategoryLabel(viewModel.category),
                options = TransactionCategory.entries,
                optionLabel = { transactionCategoryLabel(it) },
                onSelect = viewModel::onCategoryChange,
                testTag = TestTags.AddOrEditTransaction.CATEGORY,
            )

            AccountDropdownField(
                label = stringResource(Res.string.screens_transactions_form_account_label),
                noneLabel = stringResource(Res.string.screens_transactions_form_account_none),
                selectedName = viewModel.accountId?.let { id -> accounts.firstOrNull { it.id == id }?.name },
                accountIds = accounts.map { it.id to it.name },
                onSelect = viewModel::onAccountChange,
                testTag = TestTags.AddOrEditTransaction.ACCOUNT,
            )

            OutlinedTextField(
                value = viewModel.note,
                onValueChange = viewModel::onNoteChange,
                label = { Text(stringResource(Res.string.screens_transactions_form_note_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.AddOrEditTransaction.NOTE),
            )

            SubmitButton(
                state = submitState,
                onClick = viewModel::save,
                enabled = viewModel.canSave,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.AddOrEditTransaction.SAVE),
            ) {
                Text(stringResource(Res.string.screens_transactions_form_save))
            }
        }
    }
}
