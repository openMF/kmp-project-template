/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.goals.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kpt.core.base.designsystem.component.AppCard
import kpt.core.designsystem.component.MoneyText
import kpt.core.designsystem.component.MoneyTone
import kpt.core.designsystem.component.StatusChip
import kpt.core.designsystem.component.StatusChipIntent
import kpt.core.designsystem.theme.spacing
import kpt.core.model.goals.GoalProgress
import kpt.feature.goals.generated.resources.Res
import kpt.feature.goals.generated.resources.screens_goals_list_on_track
import kpt.feature.goals.generated.resources.screens_goals_list_reached
import org.jetbrains.compose.resources.stringResource

/**
 * One goal's card: name, `saved / target` (mono), a `LinearProgressIndicator` (primary, tinted
 * tertiary once reached), and a trailing line — a "Reached" chip when the target is met, else an
 * "On track · <projected month>" estimate. Tapping opens the goal detail. Mirrors the Stitch frame.
 */
@Composable
internal fun GoalCard(
    progress: GoalProgress,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sp = MaterialTheme.spacing
    val fraction = progress.fraction.coerceIn(0.0, 1.0).toFloat()
    AppCard(
        modifier = modifier.clickable(onClick = onClick),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(sp.sm)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = progress.goal.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.weight(1f),
                )
                MoneyText(
                    text = "${formatMoney(progress.saved)} / ${formatMoney(progress.goal.targetAmount)}",
                    tone = MoneyTone.Neutral,
                    style = MaterialTheme.typography.titleSmall,
                )
            }
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = if (progress.isReached) {
                    MaterialTheme.colorScheme.tertiary
                } else {
                    MaterialTheme.colorScheme.primary
                },
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            if (progress.isReached) {
                StatusChip(
                    text = stringResource(Res.string.screens_goals_list_reached),
                    intent = StatusChipIntent.Success,
                )
            } else {
                val projected = progress.projectedCompletionMs
                if (projected != null) {
                    Text(
                        text = stringResource(
                            Res.string.screens_goals_list_on_track,
                            formatShortMonthYear(projected),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
