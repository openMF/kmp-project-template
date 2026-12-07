/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.showcase.stategallery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import io.github.alexzhirkevich.compottie.LottieCompositionSpec
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.ui.screen.DefaultErrorContent
import kpt.core.base.ui.screen.DefaultNoNetworkContent
import kpt.core.base.ui.screen.LocalScreenStateDefaults
import kpt.core.base.ui.screen.ScreenStateVisual
import kpt.core.designsystem.component.state.CardLoadingSkeleton
import kpt.core.designsystem.component.state.CardStateBox
import kpt.core.designsystem.component.state.ErrorChip
import kpt.core.designsystem.component.state.InlineErrorPill
import kpt.core.designsystem.component.state.RowLoadingShimmer
import kpt.core.designsystem.theme.spacing
import kpt.core.ui.scaffold.KptScaffold
import kpt.feature.showcase.TestTags
import kpt.feature.showcase.generated.resources.Res
import kpt.feature.showcase.generated.resources.screens_showcase_state_gallery_content
import kpt.feature.showcase.generated.resources.screens_showcase_state_gallery_empty
import kpt.feature.showcase.generated.resources.screens_showcase_state_gallery_error
import kpt.feature.showcase.generated.resources.screens_showcase_state_gallery_error_chip_tapped
import kpt.feature.showcase.generated.resources.screens_showcase_state_gallery_intro
import kpt.feature.showcase.generated.resources.screens_showcase_state_gallery_loading
import kpt.feature.showcase.generated.resources.screens_showcase_state_gallery_nonet
import kpt.feature.showcase.generated.resources.screens_showcase_state_gallery_preview_empty
import kpt.feature.showcase.generated.resources.screens_showcase_state_gallery_preview_error
import kpt.feature.showcase.generated.resources.screens_showcase_state_gallery_preview_error_401
import kpt.feature.showcase.generated.resources.screens_showcase_state_gallery_preview_error_403
import kpt.feature.showcase.generated.resources.screens_showcase_state_gallery_preview_error_404
import kpt.feature.showcase.generated.resources.screens_showcase_state_gallery_preview_error_502
import kpt.feature.showcase.generated.resources.screens_showcase_state_gallery_preview_error_broken_lottie
import kpt.feature.showcase.generated.resources.screens_showcase_state_gallery_preview_nonet_captive
import kpt.feature.showcase.generated.resources.screens_showcase_state_gallery_preview_nonet_offline
import org.jetbrains.compose.resources.stringResource

/**
 * Dev-only screen exhibiting every [ScreenState] variant and each of the 5 component-scale
 * primitives ([InlineErrorPill], [ErrorChip], [CardLoadingSkeleton], [RowLoadingShimmer],
 * [CardStateBox]). Visual smoke test for the state-UI surface area.
 *
 * Not meant for production builds — gate the entry point on `!isReleaseBuild()`.
 */
@Composable
fun StateGalleryScreen(onBackClick: () -> Unit, modifier: Modifier = Modifier) {
    val sp = MaterialTheme.spacing
    val defaults = LocalScreenStateDefaults.current
    KptScaffold(
        onNavigationIconClick = onBackClick,
        title = "State Gallery (dev)",
        modifier = modifier.testTag(TestTags.StateGallery.SCREEN),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = sp.lg, vertical = sp.md),
            verticalArrangement = Arrangement.spacedBy(sp.lg),
        ) {
            Text(
                text = stringResource(Res.string.screens_showcase_state_gallery_intro),
                style = MaterialTheme.typography.bodyMedium,
            )

            SectionHeader("Component-scale primitives")

            // ── InlineErrorPill ─────────────────────────────────────────
            LabelRow("InlineErrorPill (no retry)") {
                InlineErrorPill(message = "Couldn't refresh balance")
            }
            LabelRow("InlineErrorPill (with retry)") {
                InlineErrorPill(message = "Network error", onRetry = {})
            }

            // ── ErrorChip ───────────────────────────────────────────────
            // Gallery demo: a live tap that increments a local counter and
            // shows a small acknowledgement, so the chip is genuinely
            // interactive rather than a dead placeholder.
            var errorChipTaps by remember { mutableIntStateOf(0) }
            LabelRow("ErrorChip") {
                ErrorChip(message = "Failed to load", onClick = { errorChipTaps++ })
                if (errorChipTaps > 0) {
                    Text(
                        text = stringResource(
                            Res.string.screens_showcase_state_gallery_error_chip_tapped,
                            errorChipTaps,
                        ),
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }

            // ── RowLoadingShimmer ───────────────────────────────────────
            SectionHeader("RowLoadingShimmer")
            Card(modifier = Modifier.fillMaxWidth()) {
                Column {
                    repeat(3) {
                        RowLoadingShimmer()
                        if (it < 2) HorizontalDivider()
                    }
                }
            }

            // ── CardLoadingSkeleton ─────────────────────────────────────
            SectionHeader("CardLoadingSkeleton")
            CardLoadingSkeleton()

            // ── CardStateBox ────────────────────────────────────────────
            SectionHeader("CardStateBox — every variant")
            Text(
                stringResource(Res.string.screens_showcase_state_gallery_loading),
                style = MaterialTheme.typography.labelMedium,
            )
            CardStateBox<String>(state = ScreenState.Loading) { Text(it) }
            Text(
                stringResource(Res.string.screens_showcase_state_gallery_empty),
                style = MaterialTheme.typography.labelMedium,
            )
            CardStateBox<String>(state = ScreenState.Empty) { Text(it) }
            Text(
                stringResource(Res.string.screens_showcase_state_gallery_error),
                style = MaterialTheme.typography.labelMedium,
            )
            CardStateBox<String>(state = ScreenState.Error(RuntimeException("balance fetch failed"))) {
                Text(it)
            }
            Text(
                stringResource(Res.string.screens_showcase_state_gallery_nonet),
                style = MaterialTheme.typography.labelMedium,
            )
            CardStateBox<String>(state = ScreenState.NoNetwork(isCaptivePortal = false)) {
                Text(it)
            }
            Text(
                stringResource(Res.string.screens_showcase_state_gallery_content),
                style = MaterialTheme.typography.labelMedium,
            )
            CardStateBox<String>(
                state = ScreenState.Content(
                    data = "Account: \$1,234.56",
                ),
            ) { Card { Text(it, modifier = Modifier.padding(16.dp)) } }

            // ── Full-screen states (compact preview) ─────────────────────
            SectionHeader("Full-screen state defaults (compact preview)")

            PreviewBox(label = stringResource(Res.string.screens_showcase_state_gallery_preview_empty)) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    defaults.empty.title?.let {
                        Text(it, style = MaterialTheme.typography.titleMedium)
                    }
                    Text(defaults.empty.message, style = MaterialTheme.typography.bodyMedium)
                }
            }

            PreviewBox(label = stringResource(Res.string.screens_showcase_state_gallery_preview_error)) {
                DefaultErrorContent(
                    error = RuntimeException("Demo error: server unreachable"),
                    onRetry = {},
                    modifier = Modifier.fillMaxWidth().height(280.dp),
                )
            }

            // One preview per HTTP status the error state tells apart, so each look can be checked here.
            listOf(
                Res.string.screens_showcase_state_gallery_preview_error_404 to "HTTP 404",
                Res.string.screens_showcase_state_gallery_preview_error_502 to "HTTP 502",
                Res.string.screens_showcase_state_gallery_preview_error_401 to "HTTP 401",
                Res.string.screens_showcase_state_gallery_preview_error_403 to "HTTP 403",
            ).forEach { (label, status) ->
                PreviewBox(label = stringResource(label)) {
                    DefaultErrorContent(
                        error = RuntimeException(status),
                        onRetry = {},
                        modifier = Modifier.fillMaxWidth().height(280.dp),
                    )
                }
            }

            PreviewBox(label = stringResource(Res.string.screens_showcase_state_gallery_preview_error_broken_lottie)) {
                DefaultErrorContent(
                    error = RuntimeException("Demo error: server unreachable"),
                    onRetry = {},
                    modifier = Modifier.fillMaxWidth().height(280.dp),
                    config = defaults.error.copy(
                        visual = ScreenStateVisual.Lottie(
                            spec = { LottieCompositionSpec.JsonString("not a lottie file") },
                            fallback = Icons.Default.Error,
                        ),
                    ),
                )
            }

            PreviewBox(label = stringResource(Res.string.screens_showcase_state_gallery_preview_nonet_captive)) {
                DefaultNoNetworkContent(
                    onRetry = {},
                    isCaptivePortal = true,
                    modifier = Modifier.fillMaxWidth().height(320.dp),
                )
            }

            PreviewBox(label = stringResource(Res.string.screens_showcase_state_gallery_preview_nonet_offline)) {
                DefaultNoNetworkContent(
                    onRetry = {},
                    isCaptivePortal = false,
                    modifier = Modifier.fillMaxWidth().height(280.dp),
                )
            }
        }
    }
}

@Composable
internal fun SectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(top = 8.dp),
    )
}

@Composable
internal fun LabelRow(label: String, content: @Composable () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        content()
    }
}

@Composable
internal fun PreviewBox(label: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Card(modifier = Modifier.fillMaxWidth()) { content() }
    }
}
