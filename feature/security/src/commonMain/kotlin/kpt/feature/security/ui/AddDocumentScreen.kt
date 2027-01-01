/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.security.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kpt.core.base.store.submit.SubmitState
import kpt.core.base.ui.submit.SubmitButton
import kpt.core.designsystem.theme.spacing
import kpt.core.model.security.DocumentType
import kpt.feature.security.generated.resources.Res
import kpt.feature.security.generated.resources.screens_document_cancel_cd
import kpt.feature.security.generated.resources.screens_document_pick
import kpt.feature.security.generated.resources.screens_document_picked
import kpt.feature.security.generated.resources.screens_document_save
import kpt.feature.security.generated.resources.screens_document_title_label
import kpt.feature.security.generated.resources.screens_document_title_screen
import kpt.feature.security.generated.resources.screens_document_type_label
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Add a document to the vault (F9). The "Choose file or photo" button is a demo stand-in for the
 * platform picker; with a file picked + a title, Save stores the document metadata. On success the
 * screen pops. Built to the Stitch `document-add` frame.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddDocumentScreen(
    onBackClick: () -> Unit,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AddDocumentViewModel = koinViewModel(),
) {
    val sp = MaterialTheme.spacing
    val submitState by viewModel.saveSubmit.state.collectAsStateWithLifecycle()

    LaunchedEffect(submitState) {
        if (submitState is SubmitState.Submitted<*>) onSaved()
    }

    Scaffold(
        modifier = modifier.testTag(TestTags.AddDocument.SCAFFOLD),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(Res.string.screens_document_title_screen),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Filled.Close, stringResource(Res.string.screens_document_cancel_cd))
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
            OutlinedButton(
                onClick = viewModel::pickDemo,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.AddDocument.PICK),
            ) {
                val picked = viewModel.pickedSizeBytes
                Text(
                    text = if (picked == null) {
                        stringResource(Res.string.screens_document_pick)
                    } else {
                        stringResource(Res.string.screens_document_picked, formatSize(picked))
                    },
                )
            }
            OutlinedTextField(
                value = viewModel.title,
                onValueChange = viewModel::onTitleChange,
                label = { Text(stringResource(Res.string.screens_document_title_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.AddDocument.TITLE),
            )
            Column(verticalArrangement = Arrangement.spacedBy(sp.xs)) {
                Text(
                    text = stringResource(Res.string.screens_document_type_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val types = DocumentType.entries
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier.fillMaxWidth().testTag(TestTags.AddDocument.TYPE),
                ) {
                    types.forEachIndexed { index, docType ->
                        SegmentedButton(
                            selected = viewModel.type == docType,
                            onClick = { viewModel.onTypeChange(docType) },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = types.size),
                        ) {
                            Text(stringResource(documentTypeLabel(docType)))
                        }
                    }
                }
            }
            SubmitButton(
                state = submitState,
                onClick = viewModel::save,
                enabled = viewModel.canSave,
                modifier = Modifier.fillMaxWidth().testTag(TestTags.AddDocument.SAVE),
            ) {
                Text(stringResource(Res.string.screens_document_save))
            }
        }
    }
}
