/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.profile

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kpt.core.base.store.screen.ExperimentalScreenDataStreamTestingApi
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.ScreenState
import kpt.core.base.store.screen.screenDataStreamForTesting
import kpt.core.data.profile.ProfileRepository
import kpt.core.designsystem.theme.KptTheme
import kpt.core.model.profile.ProfileInfo
import kpt.feature.profile.demo.ProfileDemoBody
import kpt.feature.profile.demo.ui.ProfileViewModel
import kpt.feature.profile.testing.FakeDemoAccountStore
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Covers the store-backed profile DEMO body.
 *
 * The body reads through a Store5 `ScreenDataStream`, so this test supplies a fake repository and
 * asserts the body reaches Content and renders — proving the read path is actually wired, not just
 * that a static composable draws. It also drives the demo-account picker, the identity half of the
 * `owner-scoped-store` showcase.
 */
@OptIn(ExperimentalTestApi::class, ExperimentalScreenDataStreamTestingApi::class)
class ProfileDemoBodyUiTest {

    private class FakeProfileRepository : ProfileRepository {
        override fun profileStream(scope: CoroutineScope): ScreenDataStream<ProfileInfo> =
            screenDataStreamForTesting(
                state = MutableStateFlow(ScreenState.Content(ProfileInfo(appDisplayName = "Kpt Test"))),
            )
    }

    @Test
    fun demoBodyRendersProfileContentFromTheStore() = runComposeUiTest {
        val vm = ProfileViewModel(FakeProfileRepository(), FakeDemoAccountStore())
        setContent {
            KptTheme {
                ProfileScreen(profileBody = { ProfileDemoBody(viewModel = vm) })
            }
        }
        onNodeWithTag(TestTags.Profile.SCREEN).assertIsDisplayed()
        waitUntil { onAllNodesWithTag(TestTags.Profile.DEMO_ACCOUNT_CARD).fetchSemanticsNodes().isNotEmpty() }
        onNodeWithTag(TestTags.Profile.DEMO_ACCOUNT_CARD).assertIsDisplayed()
    }

    @Test
    fun pickingADemoAccountSelectsItAndWritesTheOwnerStore() = runComposeUiTest {
        val accounts = FakeDemoAccountStore(initial = 1)
        val vm = ProfileViewModel(FakeProfileRepository(), accounts)
        setContent {
            KptTheme {
                ProfileScreen(profileBody = { ProfileDemoBody(viewModel = vm) })
            }
        }
        waitUntil { onAllNodesWithTag(TestTags.Profile.DEMO_ACCOUNT_PREFIX + "1").fetchSemanticsNodes().isNotEmpty() }
        onNodeWithTag(TestTags.Profile.DEMO_ACCOUNT_PREFIX + "1").assertIsSelected()

        onNodeWithTag(TestTags.Profile.DEMO_ACCOUNT_PREFIX + "2").performClick()
        waitForIdle()

        assertEquals(2, accounts.accountId.value)
        onNodeWithTag(TestTags.Profile.DEMO_ACCOUNT_PREFIX + "2").assertIsSelected()
    }
}
