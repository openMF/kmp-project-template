/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.watchlist.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kpt.core.base.store.submit.SubmitState
import kpt.core.base.ui.screen.ScreenContent
import kpt.core.model.watchlist.WatchlistItem
import kpt.feature.watchlist.generated.resources.Res
import kpt.feature.watchlist.generated.resources.screens_watchlist_back_cd
import kpt.feature.watchlist.generated.resources.screens_watchlist_remove_cd
import kpt.feature.watchlist.generated.resources.screens_watchlist_remove_dismiss
import kpt.feature.watchlist.generated.resources.screens_watchlist_remove_failed
import kpt.feature.watchlist.generated.resources.screens_watchlist_remove_retry
import kpt.feature.watchlist.generated.resources.screens_watchlist_removing_cd
import kpt.feature.watchlist.generated.resources.screens_watchlist_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/**
 * Watchlist — the toolkit's `read_local_list` demo and the mutation-stream showcase. Renders the
 * user's saved coins as an offline Room-backed reactive list (non-paged) from ONE
 * `CombinedState`: its read half drives [ScreenContent], its mutation half drives the per-row
 * progress star while a removal is in flight and the inline [RemovalFailedBanner] when one fails.
 * The list itself only ever changes when Room re-emits it. No network.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WatchlistScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: WatchlistViewModel = koinViewModel(),
) {
    val combined by viewModel.combined.collectAsStateWithLifecycle()
    val requested by viewModel.lastRequestedCoinId.collectAsStateWithLifecycle()
    // The mutation half of the ONE combined value, read where it is rendered: the requested row
    // shows progress while Submitting; the banner names it while Failed.
    val removing = requested.takeIf { combined.mutation is SubmitState.Submitting }

    Scaffold(
        modifier = modifier.testTag(TestTags.Watchlist.SCREEN),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(Res.string.screens_watchlist_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.screens_watchlist_back_cd),
                        )
                    }
                },
            )
        },
    ) { padding ->
        ScreenContent(
            state = combined.read,
            onRetry = viewModel::onRefresh,
            modifier = Modifier.fillMaxSize().padding(padding),
        ) { items, _ ->
            Column(modifier = Modifier.fillMaxSize()) {
                (combined.mutation as? SubmitState.Failed)?.let { failed ->
                    RemovalFailedBanner(
                        coinId = requested.orEmpty(),
                        reason = failed.message ?: failed.error.message,
                        onRetry = viewModel::onRetryRemove,
                        onDismiss = viewModel::onDismissRemoveError,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Top,
                ) {
                    items(items = items, key = WatchlistItem::coinId) { item ->
                        WatchlistRow(
                            item = item,
                            onRemove = { viewModel.onRemove(item.coinId) },
                            removing = removing == item.coinId,
                        )
                    }
                }
            }
        }
    }
}

/**
 * One tracked coin. While [removing] the trailing star is a 20dp progress ring — the mutation half
 * of the screen's single state, rendered where the user tapped.
 */
@Composable
internal fun WatchlistRow(
    item: WatchlistItem,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    removing: Boolean = false,
) {
    ListItem(
        modifier = modifier.fillMaxWidth().testTag(TestTags.Watchlist.ROW_PREFIX + item.coinId),
        trailingContent = {
            if (removing) {
                Box(
                    modifier = Modifier.size(40.dp).testTag(TestTags.Watchlist.REMOVING_PREFIX + item.coinId),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.5.dp)
                    Text(
                        text = stringResource(Res.string.screens_watchlist_removing_cd, item.coinId),
                        modifier = Modifier.size(0.dp),
                    )
                }
            } else {
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.testTag(TestTags.Watchlist.REMOVE_PREFIX + item.coinId),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = stringResource(Res.string.screens_watchlist_remove_cd),
                    )
                }
            }
        },
    ) {
        Text(item.coinId)
    }
}

/**
 * Inline error-container banner above the list when a removal failed: "Could not remove {coin}",
 * the categorized reason, Dismiss and Retry. The list underneath is exactly what Room last emitted.
 */
@Composable
internal fun RemovalFailedBanner(
    coinId: String,
    reason: String?,
    onRetry: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth().testTag(TestTags.Watchlist.REMOVE_FAILED),
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.screens_watchlist_remove_failed, coinId),
                    style = MaterialTheme.typography.titleSmall,
                )
                if (!reason.isNullOrBlank()) {
                    Text(text = reason, style = MaterialTheme.typography.bodySmall)
                }
            }
            TextButton(onClick = onDismiss, modifier = Modifier.testTag(TestTags.Watchlist.REMOVE_DISMISS)) {
                Text(stringResource(Res.string.screens_watchlist_remove_dismiss))
            }
            TextButton(onClick = onRetry, modifier = Modifier.testTag(TestTags.Watchlist.REMOVE_RETRY)) {
                Text(stringResource(Res.string.screens_watchlist_remove_retry))
            }
        }
    }
}
