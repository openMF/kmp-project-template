/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
@file:OptIn(ExperimentalTime::class)

package kpt.feature.subscriptions.ui

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.mapContent
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.subscriptions.SubscriptionRepository
import kpt.core.model.subscriptions.Subscription
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/**
 * Read-side ViewModel for `SubscriptionsListScreen`. [subscriptions] is the offline-local stream the
 * screen renders (it buckets items by due date via `bucketByDue`); [totalMonthlyCost] is the hero
 * roll-up (each item's cadence normalized to a monthly figure). `S = Unit`.
 */
class SubscriptionsListViewModel(
    private val subscriptionRepository: SubscriptionRepository,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** All items, as the stream the screen renders directly. */
    val subscriptions: ScreenDataStream<SubscriptionsListUiState> =
        subscriptionRepository.subscriptions(viewModelScope)
            .mapContent { list, _ -> SubscriptionsListUiState(items = list) }

    /** Total normalized monthly cost across all items — the list hero. */
    val totalMonthlyCost: StateFlow<Double> = subscriptionRepository.totalMonthlyCost()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), 0.0)

    /** Current instant (epoch millis) for the due-bucketing. */
    fun nowMs(): Long = Clock.System.now().toEpochMilliseconds()

    override fun handleAction(action: Nothing) = Unit

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}

/** The subscriptions-list read-model: every item (the screen buckets by due date). */
data class SubscriptionsListUiState(
    /** All items, soonest-due first. */
    val items: List<Subscription>,
)
