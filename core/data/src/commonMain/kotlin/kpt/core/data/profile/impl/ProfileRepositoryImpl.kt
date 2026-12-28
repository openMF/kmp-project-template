/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.data.profile.impl

import kotlinx.coroutines.CoroutineScope
import kpt.core.base.data.annotation.FromStore
import kpt.core.base.data.annotation.RepositoryBinding
import kpt.core.base.store.screen.FetchPolicy
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.asScreenStream
import kpt.core.data.profile.ProfileRepository
import kpt.core.model.profile.ProfileInfo
import kpt.core.store.config.AppCacheKeys
import kpt.core.store.config.AppStoreIds
import org.mobilenativefoundation.store.store5.Store

/**
 * Store5-backed impl of [ProfileRepository].
 *
 * `NETWORK_WITH_CACHE` — the profile is a MEMORY_ONLY store with a fetcher ([source.load]) and no
 * source-of-truth, so a cold cache has nothing to read. The fixed [Unit] key never changes, so a
 * `CACHE_ONLY` read would never drive the fetcher and the screen would sit on Empty forever (it did).
 * This policy fetches on subscription and caches the result, so the profile settles on Content on
 * first view. A fork that loads a remote user keeps this policy and swaps only the store's fetcher —
 * it then gets real loading / cache / error for free; nothing above this line moves.
 */
@RepositoryBinding(binds = ProfileRepository::class)
internal class ProfileRepositoryImpl(
    @FromStore(AppStoreIds.Profile) private val profileStore: Store<Unit, ProfileInfo>,
) : ProfileRepository {

    override fun profileStream(scope: CoroutineScope): ScreenDataStream<ProfileInfo> =
        profileStore.asScreenStream(
            key = Unit,
            cacheKey = AppCacheKeys.Profile.KEY,
            scope = scope,
            fetchPolicy = FetchPolicy.NETWORK_WITH_CACHE,
        )
}
