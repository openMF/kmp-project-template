/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.household.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kpt.core.base.store.submit.SubmitState
import kpt.core.base.ui.submit.SubmitButton
import kpt.core.designsystem.theme.spacing
import kpt.core.model.household.SplitKind
import kpt.feature.household.generated.resources.Res
import kpt.feature.household.generated.resources.screens_household_expense_amount
import kpt.feature.household.generated.resources.screens_household_expense_cancel_cd
import kpt.feature.household.generated.resources.screens_household_expense_description
import kpt.feature.household.generated.resources.screens_household_expense_paidby
import kpt.feature.household.generated.resources.screens_household_expense_save
import kpt.feature.household.generated.resources.screens_household_expense_split
import kpt.feature.household.generated.resources.screens_household_expense_title
import kpt.feature.household.generated.resources.screens_household_split_equal
import kpt.feature.household.generated.resources.screens_household_split_others
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Log a shared expense (F8): amount, description, who paid (member picker) and the split. Submit writes
 * through the MutableStore; on success the screen pops. Built to the Stitch `shared-expense-add` frame.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSharedExpenseScreen(
    onBackClick: () -> Unit,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AddSharedExpenseViewModel = koinViewModel(),
) {
    val sp = MaterialTheme.spacing
    val members by viewModel.members.collectAsStateWithLifecycle()
    val submitState by viewModel.saveSubmit.state.collectAsStateWithLifecycle()

    LaunchedEffect(submitState) {
        if (submitState is SubmitState.Submitted<*>) onSaved()
    }

    Scaffold(
        modifier = modifier.testTag(TestTags.AddSharedExpense.SCAFFOLD),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(Res.string.screens_household_expense_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.Close, stringResource(Res.string.screens_household_expense_cancel_cd))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize()
                .padding(padding)
                .padding(horizontal = sp.lg, vertical = sp.md)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(sp.lg),
        ) {
            OutlinedTextField(
                value = viewModel.amountText,
                onValueChange = viewModel::onAmountChange,
                label = { Text(stringResource(Res.string.screens_household_expense_amount)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth().testTag(TestTags.AddSharedExpense.AMOUNT),
            )
            OutlinedTextField(
                value = viewModel.description,
                onValueChange = viewModel::onDescriptionChange,
                label = { Text(stringResource(Res.string.screens_household_expense_description)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.AddSharedExpense.DESCRIPTION),
            )
            PaidByDropdown(
                members = members.map { it.id to it.name },
                selectedId = viewModel.paidByMemberId,
                onSelect = viewModel::onPaidByChange,
            )
            Column(verticalArrangement = Arrangement.spacedBy(sp.xs)) {
                Text(
                    text = stringResource(Res.string.screens_household_expense_split),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth().testTag(TestTags.AddSharedExpense.SPLIT),
                ) {
                    SegmentedButton(
                        selected = viewModel.split == SplitKind.EQUAL,
                        onClick = { viewModel.onSplitChange(SplitKind.EQUAL) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    ) { Text(stringResource(Res.string.screens_household_split_equal)) }
                    SegmentedButton(
                        selected = viewModel.split == SplitKind.OTHERS,
                        onClick = { viewModel.onSplitChange(SplitKind.OTHERS) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    ) { Text(stringResource(Res.string.screens_household_split_others)) }
                }
            }
            SubmitButton(
                state = submitState,
                onClick = viewModel::save,
                enabled = viewModel.canSave,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.AddSharedExpense.SAVE),
            ) {
                Text(stringResource(Res.string.screens_household_expense_save))
            }
        }
    }
}

@Composable
private fun PaidByDropdown(
    members: List<Pair<String, String>>,
    selectedId: String?,
    onSelect: (String) -> Unit,
) {
    val sp = MaterialTheme.spacing
    var expanded by remember { mutableStateOf(false) }
    val selectedName = members.firstOrNull { it.first == selectedId }?.second
    Column(verticalArrangement = Arrangement.spacedBy(sp.xs)) {
        Text(
            text = stringResource(Res.string.screens_household_expense_paidby),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Box {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth().testTag(TestTags.AddSharedExpense.PAID_BY),
            ) {
                Text(
                    text = selectedName ?: stringResource(Res.string.screens_household_expense_paidby),
                    modifier = Modifier.weight(1f),
                )
                Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                members.forEach { (id, name) ->
                    DropdownMenuItem(
                        text = { Text(name) },
                        onClick = {
                            onSelect(id)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}
