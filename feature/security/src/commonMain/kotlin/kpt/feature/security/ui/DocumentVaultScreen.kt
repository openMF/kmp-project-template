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

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kpt.core.base.ui.screen.ScreenContent
import kpt.core.designsystem.component.MoneyText
import kpt.core.designsystem.component.MoneyTone
import kpt.core.designsystem.theme.spacing
import kpt.core.model.security.DocumentType
import kpt.core.model.security.VaultDocument
import kpt.feature.security.generated.resources.Res
import kpt.feature.security.generated.resources.screens_vault_back_cd
import kpt.feature.security.generated.resources.screens_vault_empty
import kpt.feature.security.generated.resources.screens_vault_fab
import kpt.feature.security.generated.resources.screens_vault_title
import kpt.feature.security.generated.resources.screens_vault_type_other
import kpt.feature.security.generated.resources.screens_vault_type_receipt
import kpt.feature.security.generated.resources.screens_vault_type_statement
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * The encrypted document vault list: per-document title, type chip, date and size; an "Add document"
 * FAB. Empty → a prompt to add the first document. Built to the Stitch `document-vault` frame.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentVaultScreen(
    onBackClick: () -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DocumentVaultViewModel = koinViewModel(),
) {
    val sp = MaterialTheme.spacing

    Scaffold(
        modifier = modifier.testTag(TestTags.Vault.SCAFFOLD),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(Res.string.screens_vault_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.screens_vault_back_cd),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(Res.string.screens_vault_fab)) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag(TestTags.Vault.FAB),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        ScreenContent(
            stream = viewModel.documents,
            modifier = Modifier.fillMaxSize().padding(padding),
        ) { documents, _ ->
            if (documents.isEmpty()) {
                Text(
                    text = stringResource(Res.string.screens_vault_empty),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = sp.lg, vertical = sp.xl),
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = sp.lg).testTag(TestTags.Vault.LIST),
                    contentPadding = PaddingValues(top = sp.sm, bottom = sp.xxl),
                    verticalArrangement = Arrangement.spacedBy(sp.md),
                ) {
                    items(items = documents, key = { it.id }) { document ->
                        DocumentRow(
                            document = document,
                            modifier = Modifier.testTag("${TestTags.Vault.ROW}_${document.id}"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DocumentRow(document: VaultDocument, modifier: Modifier = Modifier) {
    val sp = MaterialTheme.spacing
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(sp.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(sp.xs)) {
                Text(
                    text = document.title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(sp.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TypeChip(type = document.type)
                    Text(
                        text = formatDate(document.addedAtMs),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            MoneyText(
                text = formatSize(document.sizeBytes),
                tone = MoneyTone.Neutral,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

@Composable
private fun TypeChip(type: DocumentType) {
    val sp = MaterialTheme.spacing
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Text(
            text = stringResource(documentTypeLabel(type)),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = sp.sm, vertical = sp.xs),
        )
    }
}

/** The compose-resource label for a [DocumentType]. */
internal fun documentTypeLabel(type: DocumentType): StringResource = when (type) {
    DocumentType.STATEMENT -> Res.string.screens_vault_type_statement
    DocumentType.RECEIPT -> Res.string.screens_vault_type_receipt
    DocumentType.OTHER -> Res.string.screens_vault_type_other
}
