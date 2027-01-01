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

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import kpt.core.base.designsystem.component.AppCard
import kpt.core.base.ui.util.ShareUtils
import kpt.core.designsystem.theme.spacing
import kpt.feature.security.generated.resources.Res
import kpt.feature.security.generated.resources.screens_security_analytics
import kpt.feature.security.generated.resources.screens_security_app_lock_subtitle
import kpt.feature.security.generated.resources.screens_security_app_lock_title
import kpt.feature.security.generated.resources.screens_security_data_title
import kpt.feature.security.generated.resources.screens_security_export
import kpt.feature.security.generated.resources.screens_security_home_back_cd
import kpt.feature.security.generated.resources.screens_security_home_title
import kpt.feature.security.generated.resources.screens_security_vault_subtitle
import kpt.feature.security.generated.resources.screens_security_vault_title
import kpt.feature.security.generated.resources.screens_security_wipe
import kpt.feature.security.generated.resources.screens_security_wipe_cancel
import kpt.feature.security.generated.resources.screens_security_wipe_confirm
import kpt.feature.security.generated.resources.screens_security_wipe_dialog_message
import kpt.feature.security.generated.resources.screens_security_wipe_dialog_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel as retainedKoinViewModel

/**
 * The security home: a link to the existing app-lock setup, an analytics-consent switch, the document
 * vault entry, and the data actions (export / wipe). App lock itself is NOT re-implemented here — this
 * delegates to the app-lock feature. Built to the Stitch `security-home` frame.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecurityHomeScreen(
    onBackClick: () -> Unit,
    onAppLockClick: () -> Unit,
    onVaultClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SecurityHomeViewModel = retainedKoinViewModel(),
) {
    val sp = MaterialTheme.spacing
    val scope = rememberCoroutineScope()
    val summary by viewModel.summary.collectAsStateWithLifecycle()
    val analytics by viewModel.analyticsConsent.collectAsStateWithLifecycle()
    var showWipeDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.testTag(TestTags.Home.SCAFFOLD),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(Res.string.screens_security_home_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.screens_security_home_back_cd),
                        )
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
            verticalArrangement = Arrangement.spacedBy(sp.md),
        ) {
            NavCard(
                title = stringResource(Res.string.screens_security_app_lock_title),
                subtitle = stringResource(Res.string.screens_security_app_lock_subtitle),
                onClick = onAppLockClick,
                modifier = Modifier.testTag(TestTags.Home.APP_LOCK),
            )
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(Res.string.screens_security_analytics),
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        modifier = Modifier.weight(1f),
                    )
                    Switch(
                        checked = analytics,
                        onCheckedChange = viewModel::setAnalyticsConsent,
                        modifier = Modifier.testTag(TestTags.Home.ANALYTICS),
                    )
                }
            }
            NavCard(
                title = stringResource(Res.string.screens_security_vault_title),
                subtitle = stringResource(
                    Res.string.screens_security_vault_subtitle,
                    summary.count,
                    formatSize(summary.totalBytes),
                ),
                onClick = onVaultClick,
                modifier = Modifier.testTag(TestTags.Home.VAULT),
            )
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(sp.sm)) {
                    Text(
                        text = stringResource(Res.string.screens_security_data_title),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    )
                    OutlinedButton(
                        onClick = { scope.launch { ShareUtils.shareText(viewModel.exportText()) } },
                        modifier = Modifier.fillMaxWidth().testTag(TestTags.Home.EXPORT),
                    ) {
                        Text(stringResource(Res.string.screens_security_export))
                    }
                    OutlinedButton(
                        onClick = { showWipeDialog = true },
                        modifier = Modifier.fillMaxWidth().testTag(TestTags.Home.WIPE),
                    ) {
                        Text(
                            text = stringResource(Res.string.screens_security_wipe),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
    }

    if (showWipeDialog) {
        AlertDialog(
            onDismissRequest = { showWipeDialog = false },
            title = { Text(stringResource(Res.string.screens_security_wipe_dialog_title)) },
            text = { Text(stringResource(Res.string.screens_security_wipe_dialog_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.wipeAllData()
                        showWipeDialog = false
                    },
                    modifier = Modifier.testTag(TestTags.Home.WIPE_CONFIRM),
                ) {
                    Text(
                        text = stringResource(Res.string.screens_security_wipe_confirm),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showWipeDialog = false }) {
                    Text(stringResource(Res.string.screens_security_wipe_cancel))
                }
            },
        )
    }
}

@Composable
private fun NavCard(title: String, subtitle: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val sp = MaterialTheme.spacing
    AppCard(modifier = modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(sp.xs)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
