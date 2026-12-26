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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kpt.core.base.store.submit.SubmitState
import kpt.core.designsystem.theme.spacing
import kpt.core.model.money.AccountKind
import kpt.feature.accounts.generated.resources.Res
import kpt.feature.accounts.generated.resources.screens_accounts_form_add_title
import kpt.feature.accounts.generated.resources.screens_accounts_form_balance_label
import kpt.feature.accounts.generated.resources.screens_accounts_form_currency_label
import kpt.feature.accounts.generated.resources.screens_accounts_form_edit_title
import kpt.feature.accounts.generated.resources.screens_accounts_form_kind_label
import kpt.feature.accounts.generated.resources.screens_accounts_form_name_label
import kpt.feature.accounts.generated.resources.screens_accounts_form_save
import kpt.feature.accounts.generated.resources.screens_accounts_list_back_cd
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

private const val FORM_MAX_WIDTH_DP = 400

/**
 * Combined add/edit account form. `accountId == null` → add; non-null → edit (the VM hydrates once).
 * Save runs the `SubmitHandler`; on [SubmitState.Submitted] the screen calls [onSaved] to pop back.
 * The fields cap at 400dp and centre, per the design system's form layout.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOrEditAccountScreen(
    accountId: String?,
    onBackClick: () -> Unit,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditAccountViewModel = koinViewModel(key = accountId) { parametersOf(accountId) },
) {
    val sp = MaterialTheme.spacing.md
    val submitState by viewModel.saveSubmit.state.collectAsStateWithLifecycle()
    val isSubmitting = submitState is SubmitState.Submitting

    LaunchedEffect(submitState) {
        if (submitState is SubmitState.Submitted<*>) onSaved()
    }

    Scaffold(
        modifier = modifier.testTag(TestTags.AddOrEditAccount.SCAFFOLD),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (viewModel.isEditMode) {
                                Res.string.screens_accounts_form_edit_title
                            } else {
                                Res.string.screens_accounts_form_add_title
                            },
                        ),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.screens_accounts_list_back_cd),
                        )
                    }
                },
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = sp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = FORM_MAX_WIDTH_DP.dp)
                    .padding(vertical = sp),
                verticalArrangement = Arrangement.spacedBy(sp),
            ) {
                OutlinedTextField(
                    value = viewModel.name,
                    onValueChange = viewModel::onNameChange,
                    label = { Text(stringResource(Res.string.screens_accounts_form_name_label)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(TestTags.AddOrEditAccount.NAME),
                )
                KindPicker(
                    selected = viewModel.kind,
                    onSelect = viewModel::onKindChange,
                )
                OutlinedTextField(
                    value = viewModel.currency,
                    onValueChange = viewModel::onCurrencyChange,
                    label = { Text(stringResource(Res.string.screens_accounts_form_currency_label)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(TestTags.AddOrEditAccount.CURRENCY),
                )
                OutlinedTextField(
                    value = viewModel.balanceText,
                    onValueChange = viewModel::onBalanceChange,
                    label = { Text(stringResource(Res.string.screens_accounts_form_balance_label)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(TestTags.AddOrEditAccount.BALANCE),
                )
                Button(
                    onClick = viewModel::save,
                    enabled = viewModel.canSave && !isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(TestTags.AddOrEditAccount.SAVE),
                ) {
                    Text(stringResource(Res.string.screens_accounts_form_save))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KindPicker(selected: AccountKind, onSelect: (AccountKind) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = accountKindLabel(selected),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(Res.string.screens_accounts_form_kind_label)) },
            trailingIcon = {
                IconButton(onClick = { expanded = true }) {
                    Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag(TestTags.AddOrEditAccount.KIND),
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            AccountKind.entries.forEach { kind ->
                DropdownMenuItem(
                    text = { Text(accountKindLabel(kind)) },
                    onClick = {
                        onSelect(kind)
                        expanded = false
                    },
                )
            }
        }
    }
}
