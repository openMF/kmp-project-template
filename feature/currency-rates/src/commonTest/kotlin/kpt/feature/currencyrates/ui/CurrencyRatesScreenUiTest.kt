/*
 * Copyright 2026 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.currencyrates.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.v2.runComposeUiTest
import io.github.mobilebytelabs.kmptoolkit.networkmonitor.NetworkChangeEvent
import io.github.mobilebytelabs.kmptoolkit.networkmonitor.NetworkInfo
import io.github.mobilebytelabs.kmptoolkit.networkmonitor.NetworkMonitor
import io.github.mobilebytelabs.kmptoolkit.networkmonitor.NetworkStatus
import io.github.mobilebytelabs.kmptoolkit.networkmonitor.NetworkType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kpt.core.base.store.screen.ScreenState
import kpt.core.designsystem.theme.KptTheme
import kpt.core.model.currency.ExchangeRates
import org.mobilenativefoundation.store.store5.StoreBuilder
import kotlin.test.Test

/**
 * Compose Multiplatform UI test for [CurrencyRatesScreen] — verifies the root
 * [Scaffold] node renders in the in-process `runComposeUiTest` harness
 * (RULE-KMP-COMPOSE-UITEST-001 CU-1..CU-3).
 *
 * [CurrencyRatesViewModel] requires four collaborators. The test constructs
 * minimal in-process doubles for each so no Koin, Room, or network is needed:
 *  - [FakeCurrencyRepository] — existing test double from `commonTest`.
 *  - [UiTestNetworkMonitor] — file-private online stub.
 *  - [UiTestFetchedAtRepository] — file-private in-memory stub.
 *  - An in-memory [StoreBuilder] — returns a static [ExchangeRates] value.
 *
 * The screen starts in [kpt.core.base.store.screen.ScreenState.Loading] which
 * still renders the Scaffold root — so the tag assertion is stable.
 */
@OptIn(ExperimentalTestApi::class)
class CurrencyRatesScreenUiTest {

    @Test
    fun rootScaffoldIsDisplayed() = runComposeUiTest {
        val viewModel = CurrencyRatesViewModel(
            currencyRepository = FakeCurrencyRepository(),
            networkMonitor = UiTestNetworkMonitor,
        )
        setContent {
            KptTheme {
                CurrencyRatesScreen(
                    onBackClick = {},
                    viewModel = viewModel,
                )
            }
        }
        onNodeWithTag(TestTags.CurrencyRates.ROOT).assertIsDisplayed()
    }

    /**
     * Refreshable-screen showcase: the rates list sits inside `RefreshableScreenContent`, and a
     * pull on it reaches the stream's refresh trigger (`RatesAction.Refresh`) — the cached list
     * stays rendered as Content throughout.
     */
    @Test
    fun pullingTheRatesListRefreshesTheStream() = runComposeUiTest {
        val repository = FakeCurrencyRepository()
        repository.exchangeRatesState.value = ScreenState.Content(
            ExchangeRates(base = "USD", date = "2026-05-25", rates = mapOf("EUR" to 0.92, "INR" to 83.5)),
        )
        val refreshes = mutableListOf<Unit>()
        val collector = CoroutineScope(Dispatchers.Unconfined)
        collector.launch { repository.exchangeRatesRefresh.collect { refreshes += it } }
        val viewModel = CurrencyRatesViewModel(
            currencyRepository = repository,
            networkMonitor = UiTestNetworkMonitor,
        )
        setContent {
            KptTheme {
                CurrencyRatesScreen(onBackClick = {}, viewModel = viewModel)
            }
        }
        onNodeWithTag(TestTags.CurrencyRates.REFRESHABLE).assertIsDisplayed()
        // The rendered rate row ("EUR" alone also matches the converter's target field).
        onNodeWithText("0.9200").assertIsDisplayed()

        // M3 pull-to-refresh is driven through nested scroll, so the gesture starts on the list.
        onNodeWithTag(TestTags.CurrencyRates.RATES_LIST).performTouchInput { swipeDown() }
        waitUntil(timeoutMillis = 5_000) { refreshes.isNotEmpty() }

        onNodeWithText("0.9200").assertIsDisplayed()
        collector.cancel()
    }
}

// region Minimal file-private test doubles

/** Online [NetworkMonitor] stub — always reports WiFi available. */
private object UiTestNetworkMonitor : NetworkMonitor {
    override val networkStatus: StateFlow<NetworkStatus> = MutableStateFlow(
        NetworkStatus.Available(NetworkInfo(NetworkType.WiFi, isMetered = false)),
    ).asStateFlow()
    override val isOnline: StateFlow<Boolean> = MutableStateFlow(true).asStateFlow()
    override val networkChanges: SharedFlow<NetworkChangeEvent> =
        MutableSharedFlow<NetworkChangeEvent>().asSharedFlow()
    override fun close() = Unit
}

// endregion
