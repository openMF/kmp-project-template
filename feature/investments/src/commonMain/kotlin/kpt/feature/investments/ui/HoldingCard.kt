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

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import kpt.core.base.designsystem.component.AppCard
import kpt.core.designsystem.component.MoneyText
import kpt.core.designsystem.component.MoneyTone
import kpt.core.designsystem.theme.spacing
import kpt.core.model.investments.PositionValue
import kpt.feature.investments.generated.resources.Res
import kpt.feature.investments.generated.resources.screens_investments_card_no_price
import kpt.feature.investments.generated.resources.screens_investments_card_qty
import org.jetbrains.compose.resources.stringResource

/** Tone for a signed money figure: green up, red down, neutral flat. */
internal fun toneFor(value: Double): MoneyTone = when {
    value > 0.0 -> MoneyTone.Positive
    value < 0.0 -> MoneyTone.Negative
    else -> MoneyTone.Neutral
}

/**
 * One holding's card: symbol + name, quantity, market value (mono), and gain/loss (± tinted).
 * Without a quote yet the value shows "—". Tapping opens the detail. Built to the Stitch list frame.
 */
@Composable
internal fun HoldingCard(
    position: PositionValue,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sp = MaterialTheme.spacing
    val holding = position.holding
    AppCard(
        modifier = modifier.clickable(onClick = onClick),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(sp.xs)) {
                Text(
                    text = holding.symbol.uppercase(),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                )
                Text(
                    text = holding.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(Res.string.screens_investments_card_qty, formatQuantity(holding.quantity)),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(sp.xs)) {
                if (position.hasQuote) {
                    MoneyText(
                        text = formatMoney(position.marketValue),
                        tone = MoneyTone.Neutral,
                        style = MaterialTheme.typography.titleSmall,
                    )
                    MoneyText(
                        text = formatSignedMoney(position.gainLoss),
                        tone = toneFor(position.gainLoss),
                        style = MaterialTheme.typography.labelMedium,
                    )
                } else {
                    Text(
                        text = stringResource(Res.string.screens_investments_card_no_price),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** Quantity with up to 4 decimals, trailing zeros trimmed. */
private fun formatQuantity(value: Double): String {
    val whole = value.toLong()
    if (value == whole.toDouble()) return whole.toString()
    return value.toString()
}
