/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kpt.core.base.designsystem.component.KptButton
import kpt.core.base.designsystem.component.KptOutlinedButton
import kpt.core.base.designsystem.component.KptTextButton
import kpt.core.data.devtools.DatabaseHealth
import kpt.core.data.devtools.FineractSignIn
import kpt.core.data.devtools.ServerOption
import kpt.core.designsystem.theme.spacing
import kpt.core.ui.scaffold.KptScaffold
import kpt.feature.settings.generated.resources.Res
import kpt.feature.settings.generated.resources.feature_settings_devtools_db_inspect
import kpt.feature.settings.generated.resources.feature_settings_devtools_db_integrity
import kpt.feature.settings.generated.resources.feature_settings_devtools_db_integrity_bad
import kpt.feature.settings.generated.resources.feature_settings_devtools_db_integrity_ok
import kpt.feature.settings.generated.resources.feature_settings_devtools_db_optimize
import kpt.feature.settings.generated.resources.feature_settings_devtools_db_schema
import kpt.feature.settings.generated.resources.feature_settings_devtools_db_section
import kpt.feature.settings.generated.resources.feature_settings_devtools_db_size
import kpt.feature.settings.generated.resources.feature_settings_devtools_db_size_kb
import kpt.feature.settings.generated.resources.feature_settings_devtools_sandbox_intro
import kpt.feature.settings.generated.resources.feature_settings_devtools_sandbox_office
import kpt.feature.settings.generated.resources.feature_settings_devtools_sandbox_password
import kpt.feature.settings.generated.resources.feature_settings_devtools_sandbox_section
import kpt.feature.settings.generated.resources.feature_settings_devtools_sandbox_sign_in
import kpt.feature.settings.generated.resources.feature_settings_devtools_sandbox_sign_out
import kpt.feature.settings.generated.resources.feature_settings_devtools_sandbox_signed_in
import kpt.feature.settings.generated.resources.feature_settings_devtools_sandbox_username
import kpt.feature.settings.generated.resources.feature_settings_devtools_server_active
import kpt.feature.settings.generated.resources.feature_settings_devtools_server_intro
import kpt.feature.settings.generated.resources.feature_settings_devtools_server_reset
import kpt.feature.settings.generated.resources.feature_settings_devtools_server_section
import kpt.feature.settings.generated.resources.feature_settings_devtools_server_use
import kpt.feature.settings.generated.resources.feature_settings_devtools_title
import kpt.feature.settings.generated.resources.feature_settings_devtools_working
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private const val BYTES_PER_KB = 1024L

/**
 * Settings → Developer tools (debug builds only, reached from the dev menu). Two `core-base` proofs with
 * no product surface: database maintenance over raw SQL and the Fineract sandbox sign-in that exercises
 * the runtime `Authorization` header pipeline.
 */
@Composable
internal fun DeveloperToolsScreen(
    onBackClick: () -> Unit,
    viewModel: DeveloperToolsViewModel = koinViewModel(),
) {
    val state by viewModel.stateFlow.collectAsStateWithLifecycle()
    DeveloperToolsContent(state = state, onBackClick = onBackClick, onAction = viewModel::trySendAction)
}

/** The stateless body — the preview and test seam. */
@Composable
internal fun DeveloperToolsContent(
    state: DeveloperToolsUiState,
    onBackClick: () -> Unit,
    onAction: (DeveloperToolsAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val sp = MaterialTheme.spacing
    KptScaffold(
        title = stringResource(Res.string.feature_settings_devtools_title),
        onNavigationIconClick = onBackClick,
        modifier = modifier.testTag(TestTags.DeveloperTools.SCREEN),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(sp.lg),
            verticalArrangement = Arrangement.spacedBy(sp.md),
        ) {
            DatabaseCard(health = state.health, busy = state.databaseBusy, onAction = onAction)
            ServerCard(state = state, onAction = onAction)
            SandboxCard(state = state, onAction = onAction)
        }
    }
}

@Composable
private fun DatabaseCard(health: DatabaseHealth?, busy: Boolean, onAction: (DeveloperToolsAction) -> Unit) {
    val sp = MaterialTheme.spacing
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(sp.md), verticalArrangement = Arrangement.spacedBy(sp.sm)) {
            Text(
                text = stringResource(Res.string.feature_settings_devtools_db_section),
                style = MaterialTheme.typography.titleMedium,
            )
            if (health == null) {
                Text(
                    text = stringResource(Res.string.feature_settings_devtools_working),
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                HealthRows(health)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(sp.sm)) {
                KptOutlinedButton(
                    onClick = { onAction(DeveloperToolsAction.InspectDatabase) },
                    enabled = !busy,
                    modifier = Modifier.testTag(TestTags.DeveloperTools.DB_CHECK),
                ) { Text(stringResource(Res.string.feature_settings_devtools_db_inspect)) }
                KptButton(
                    onClick = { onAction(DeveloperToolsAction.OptimizeDatabase) },
                    enabled = !busy,
                    modifier = Modifier.testTag(TestTags.DeveloperTools.DB_OPTIMIZE),
                ) { Text(stringResource(Res.string.feature_settings_devtools_db_optimize)) }
            }
        }
    }
}

@Composable
private fun HealthRows(health: DatabaseHealth) {
    val sp = MaterialTheme.spacing
    Column(verticalArrangement = Arrangement.spacedBy(sp.xs)) {
        val integrity = if (health.integrityOk) {
            Res.string.feature_settings_devtools_db_integrity_ok
        } else {
            Res.string.feature_settings_devtools_db_integrity_bad
        }
        HealthRow(
            label = stringResource(Res.string.feature_settings_devtools_db_integrity),
            value = stringResource(integrity),
            modifier = Modifier.testTag(TestTags.DeveloperTools.DB_INTEGRITY),
        )
        HealthRow(
            label = stringResource(Res.string.feature_settings_devtools_db_size),
            value = stringResource(Res.string.feature_settings_devtools_db_size_kb, health.sizeBytes / BYTES_PER_KB),
        )
        HealthRow(
            label = stringResource(Res.string.feature_settings_devtools_db_schema),
            value = health.schemaVersion.toString(),
        )
    }
}

@Composable
private fun HealthRow(label: String, value: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ServerCard(state: DeveloperToolsUiState, onAction: (DeveloperToolsAction) -> Unit) {
    if (state.servers.isEmpty()) return
    val sp = MaterialTheme.spacing
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(sp.md), verticalArrangement = Arrangement.spacedBy(sp.sm)) {
            Text(
                text = stringResource(Res.string.feature_settings_devtools_server_section),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(Res.string.feature_settings_devtools_server_intro),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            state.servers.forEach { server ->
                ServerRow(server = server, onSelect = { onAction(DeveloperToolsAction.SelectServer(server.id)) })
            }
            if (state.serverChanged) {
                KptOutlinedButton(
                    onClick = { onAction(DeveloperToolsAction.ResetServer) },
                    modifier = Modifier.testTag(TestTags.DeveloperTools.SERVER_RESET),
                ) { Text(stringResource(Res.string.feature_settings_devtools_server_reset)) }
            }
        }
    }
}

@Composable
private fun ServerRow(server: ServerOption, onSelect: () -> Unit) {
    val sp = MaterialTheme.spacing
    Row(
        modifier = Modifier.fillMaxWidth().testTag(TestTags.DeveloperTools.serverRow(server.id)),
        horizontalArrangement = Arrangement.spacedBy(sp.sm),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = server.id, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = server.baseUrl,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (server.active) {
            Text(
                text = stringResource(Res.string.feature_settings_devtools_server_active),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        } else {
            KptTextButton(onClick = onSelect) {
                Text(stringResource(Res.string.feature_settings_devtools_server_use))
            }
        }
    }
}

@Composable
private fun SandboxCard(state: DeveloperToolsUiState, onAction: (DeveloperToolsAction) -> Unit) {
    val sp = MaterialTheme.spacing
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(sp.md), verticalArrangement = Arrangement.spacedBy(sp.sm)) {
            Text(
                text = stringResource(Res.string.feature_settings_devtools_sandbox_section),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(Res.string.feature_settings_devtools_sandbox_intro),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            when (val outcome = state.sandbox) {
                is FineractSignIn.SignedIn -> SignedInBlock(outcome, state.sandboxBusy, onAction)
                is FineractSignIn.Rejected -> SignInForm(state, onAction, rejection = outcome.message)
                null -> SignInForm(state, onAction)
            }
        }
    }
}

@Composable
private fun SignedInBlock(
    outcome: FineractSignIn.SignedIn,
    busy: Boolean,
    onAction: (DeveloperToolsAction) -> Unit,
) {
    val sp = MaterialTheme.spacing
    Column(verticalArrangement = Arrangement.spacedBy(sp.sm)) {
        Text(
            text = stringResource(
                Res.string.feature_settings_devtools_sandbox_signed_in,
                outcome.username,
                outcome.officeCount,
            ),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.testTag(TestTags.DeveloperTools.SANDBOX_RESULT),
        )
        outcome.officeName?.let { office ->
            Text(
                text = stringResource(Res.string.feature_settings_devtools_sandbox_office, office),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        KptOutlinedButton(
            onClick = { onAction(DeveloperToolsAction.SignOut) },
            enabled = !busy,
            modifier = Modifier.testTag(TestTags.DeveloperTools.SIGN_OUT),
        ) { Text(stringResource(Res.string.feature_settings_devtools_sandbox_sign_out)) }
    }
}

@Composable
private fun SignInForm(
    state: DeveloperToolsUiState,
    onAction: (DeveloperToolsAction) -> Unit,
    rejection: String? = null,
) {
    val sp = MaterialTheme.spacing
    Column(verticalArrangement = Arrangement.spacedBy(sp.sm)) {
        rejection?.let { message ->
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.testTag(TestTags.DeveloperTools.SANDBOX_RESULT),
            )
        }
        OutlinedTextField(
            value = state.username,
            onValueChange = { onAction(DeveloperToolsAction.SetUsername(it)) },
            label = { Text(stringResource(Res.string.feature_settings_devtools_sandbox_username)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag(TestTags.DeveloperTools.USERNAME),
        )
        OutlinedTextField(
            value = state.password,
            onValueChange = { onAction(DeveloperToolsAction.SetPassword(it)) },
            label = { Text(stringResource(Res.string.feature_settings_devtools_sandbox_password)) },
            singleLine = true,
            // Unmasked on purpose: this is a debug-only screen signing in to a public SANDBOX with throwaway
            // credentials, never a real account — no need for the deprecated VisualTransformation masking path.
            modifier = Modifier.fillMaxWidth().testTag(TestTags.DeveloperTools.PASSWORD),
        )
        val signInLabel = if (state.sandboxBusy) {
            Res.string.feature_settings_devtools_working
        } else {
            Res.string.feature_settings_devtools_sandbox_sign_in
        }
        KptButton(
            onClick = { onAction(DeveloperToolsAction.SignIn) },
            enabled = state.canSignIn,
            modifier = Modifier.testTag(TestTags.DeveloperTools.SIGN_IN),
        ) { Text(stringResource(signInLabel)) }
    }
}
