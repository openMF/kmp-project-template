/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.investments.ui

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
import kpt.feature.investments.generated.resources.Res
import kpt.feature.investments.generated.resources.screens_investments_form_add_title
import kpt.feature.investments.generated.resources.screens_investments_form_cancel_cd
import kpt.feature.investments.generated.resources.screens_investments_form_cost_label
import kpt.feature.investments.generated.resources.screens_investments_form_edit_title
import kpt.feature.investments.generated.resources.screens_investments_form_quantity_label
import kpt.feature.investments.generated.resources.screens_investments_form_save
import kpt.feature.investments.generated.resources.screens_investments_form_symbol_label
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

/**
 * Add or edit a holding: symbol (price-feed id), quantity, and cost basis per unit. Save upserts via
 * `SubmitButton`; on success the screen pops back. Built to the Stitch `holding-addedit` frame.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOrEditHoldingScreen(
    holdingId: String?,
    onBackClick: () -> Unit,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditHoldingViewModel = koinViewModel(key = holdingId) { parametersOf(holdingId) },
) {
    val sp = MaterialTheme.spacing
    val submitState by viewModel.saveSubmit.state.collectAsStateWithLifecycle()

    LaunchedEffect(submitState) {
        if (submitState is SubmitState.Submitted<*>) onSaved()
    }

    Scaffold(
        modifier = modifier.testTag(TestTags.AddOrEditHolding.SCAFFOLD),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (viewModel.isEditMode) {
                                Res.string.screens_investments_form_edit_title
                            } else {
                                Res.string.screens_investments_form_add_title
                            },
                        ),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.Close, stringResource(Res.string.screens_investments_form_cancel_cd))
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
                value = viewModel.symbolText,
                onValueChange = viewModel::onSymbolChange,
                label = { Text(stringResource(Res.string.screens_investments_form_symbol_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.AddOrEditHolding.SYMBOL),
            )
            OutlinedTextField(
                value = viewModel.quantityText,
                onValueChange = viewModel::onQuantityChange,
                label = { Text(stringResource(Res.string.screens_investments_form_quantity_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.AddOrEditHolding.QUANTITY),
            )
            OutlinedTextField(
                value = viewModel.costText,
                onValueChange = viewModel::onCostChange,
                label = { Text(stringResource(Res.string.screens_investments_form_cost_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.AddOrEditHolding.COST),
            )
            SubmitButton(
                state = submitState,
                onClick = viewModel::save,
                enabled = viewModel.canSave,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.AddOrEditHolding.SAVE),
            ) {
                Text(stringResource(Res.string.screens_investments_form_save))
            }
        }
    }
}
