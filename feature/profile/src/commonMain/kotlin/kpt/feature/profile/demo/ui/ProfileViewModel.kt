/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.profile.demo.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.StateFlow
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.data.owner.DemoAccountRepository
import kpt.core.data.profile.ProfileRepository
import kpt.core.model.profile.ProfileInfo

/**
 * ViewModel for the profile DEMO body (`feature_profile.combo_id: static_content`).
 *
 * Straight pass-through of a FIXED-key stream: the screen renders it directly via
 * `ScreenContent(stream = viewModel.profile)`, which collects with lifecycle awareness and wires
 * `onRetry = stream::retry` itself. No `stateIn` and no re-exposed `StateFlow<ScreenState<…>>` —
 * that projection layer is only for a VM that must SHAPE the stream (`.mapContent { }` /
 * `.emptyIfContent { }`, as `feature/amortization` does) or that re-streams on a CHANGING key
 * (`flatMapLatest`, as the calculators do). Adding it here would duplicate state the stream
 * already holds. Same shape as `feature/watchlist` and `feature/macro`'s detail VM.
 *
 * It is also where the toolkit's "signed-in" identity is chosen: [demoAccountId] /
 * [onSelectDemoAccount] drive the [DemoAccountRepository] that the app's `CurrentOwner` resolves, so
 * every `owner-scoped-store` (Cloud Todo's "My todos") re-streams for the picked account. A fork with
 * a real session replaces the `CurrentOwner` binding; this picker is the demo's stand-in for sign-in.
 *
 * Lives under `demo/` on purpose: `ProfileScreen` stays the opaque shell that renders whatever
 * `ForkBackboneRegistry.profileBody` supplies (the WS01 shell/seam split), and only the default demo
 * body is store-backed. The two seams are orthogonal — `ForkBackboneRegistry` decides WHICH composable
 * renders, the store decides WHERE its data comes from — so a fork can replace the body wholesale,
 * or keep it and swap the store's fetcher for a real signed-in user. This mirrors `feature/home`,
 * whose shell is likewise opaque while `demo/HomeDashboard` carries a ViewModel.
 */
class ProfileViewModel(
    repository: ProfileRepository,
    private val demoAccounts: DemoAccountRepository,
) : ViewModel() {

    /** The repository-built stream — the screen renders it directly. */
    val profile: ScreenDataStream<ProfileInfo> = repository.profileStream(viewModelScope)

    /** The selectable demo accounts, in display order. */
    val demoAccountIds: IntRange = demoAccounts.accountIds

    /** The demo account the toolkit is signed in as — the owner every owner-scoped store partitions by. */
    val demoAccountId: StateFlow<Int> = demoAccounts.accountId

    /** Switch the signed-in demo account; owner-scoped stores re-stream for it. */
    fun onSelectDemoAccount(id: Int) {
        demoAccounts.select(id)
    }
}
