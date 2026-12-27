/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.subscriptions.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kpt.core.base.designsystem.component.AppCard
import kpt.core.designsystem.component.MoneyText
import kpt.core.designsystem.component.MoneyTone
import kpt.core.designsystem.theme.spacing
import kpt.core.model.subscriptions.Subscription
import kpt.feature.subscriptions.generated.resources.Res
import kpt.feature.subscriptions.generated.resources.screens_subscriptions_card_next_due
import org.jetbrains.compose.resources.stringResource

/**
 * One item's card: name + a kind chip (Bill / Subscription), the amount (mono) + cadence, and the
 * next-due date (red when overdue). Tapping opens the detail. Built to the Stitch list frame.
 */
@Composable
internal fun SubscriptionCard(
    subscription: Subscription,
    overdue: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sp = MaterialTheme.spacing
    AppCard(
        modifier = modifier.clickable(onClick = onClick),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(sp.xs)) {
                Text(
                    text = subscription.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                )
                SubscriptionKindChip(label = subscriptionKindLabel(subscription.kind))
                Text(
                    text = stringResource(
                        Res.string.screens_subscriptions_card_next_due,
                        formatDueDate(subscription.nextDueMs),
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (overdue) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(sp.xs)) {
                MoneyText(
                    text = formatMoney(subscription.amount),
                    tone = MoneyTone.Neutral,
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = cadenceLabel(subscription.cadence),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Small outlined chip for the item kind (Bill / Subscription). */
@Composable
private fun SubscriptionKindChip(label: String) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(PaddingValues(horizontal = 8.dp, vertical = 2.dp)),
        )
    }
}
