/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.profile.testing

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kpt.core.data.owner.DemoAccountRepository

/** In-memory [DemoAccountRepository] for profile tests — no `Settings`, no Koin. */
internal class FakeDemoAccountStore(initial: Int = 1) : DemoAccountRepository {
    private val state = MutableStateFlow(initial)
    override val accountIds: IntRange = 1..3
    override val accountId: StateFlow<Int> = state.asStateFlow()
    override fun select(id: Int) {
        state.value = id
    }
}
