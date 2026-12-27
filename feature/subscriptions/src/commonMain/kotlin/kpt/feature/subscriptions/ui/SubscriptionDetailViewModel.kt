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
import kpt.core.base.store.submit.SubmitHandler
import kpt.core.base.store.submit.submitHandler
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.subscriptions.SubscriptionRepository
import kpt.core.model.subscriptions.Subscription
import kpt.core.model.subscriptions.SubscriptionPayment
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/**
 * Read-side ViewModel for `SubscriptionDetailScreen` plus a delete action. [subscription] is the
 * single-item stream the screen renders; [payments] is the history; [deleteSubmit] deletes the item
 * + its payments and the screen pops back on `Submitted`.
 */
class SubscriptionDetailViewModel(
    private val subscriptionRepository: SubscriptionRepository,
    private val subscriptionId: String,
) : BaseViewModel<Unit, Nothing, Nothing>(Unit) {

    /** The item, as the stream the screen renders directly. */
    val subscription: ScreenDataStream<SubscriptionDetailUiState> =
        subscriptionRepository.subscriptionDetail(subscriptionId, viewModelScope)
            .mapContent { s, _ -> SubscriptionDetailUiState(subscription = s) }

    /** Payment history, newest first — the detail list. */
    val payments: StateFlow<List<SubscriptionPayment>> = subscriptionRepository.payments(subscriptionId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    /** Write side for deletion. */
    val deleteSubmit: SubmitHandler<Unit> = viewModelScope.submitHandler()

    /** Current instant (epoch millis) for the overdue check. */
    fun nowMs(): Long = Clock.System.now().toEpochMilliseconds()

    /** Delete this item and all its payments. */
    fun delete() {
        deleteSubmit.submit { subscriptionRepository.delete(subscriptionId) }
    }

    override fun handleAction(action: Nothing) = Unit

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}

/** The subscription-detail read-model: the item (the screen reads payments separately). */
data class SubscriptionDetailUiState(
    /** The item being shown. */
    val subscription: Subscription,
)
