/*
 * Copyright 2025 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.feature.settings

import androidx.lifecycle.viewModelScope
import io.github.mobilebytelabs.kmptoolkit.firebase.analytics.AnalyticsHelper
import kotlinx.coroutines.launch
import kpt.core.base.store.screen.ScreenDataStream
import kpt.core.base.store.screen.mapContent
import kpt.core.base.ui.viewmodel.BaseViewModel
import kpt.core.data.security.DeviceIntegrity
import kpt.core.data.security.DeviceIntegritySnapshot
import kpt.core.data.user.UserDataRepository
import kpt.core.model.user.DarkThemeConfig
import kpt.core.model.user.LanguageConfig
import kpt.core.model.user.ThemeBrand

/**
 * Settings ViewModel — the toolkit's `local_only_prefs` demo, on the MVI `BaseViewModel`
 * idiom (typed actions) with a Store5 read path. Preferences are read through
 * [UserDataRepository.userDataStream] (a `createOfflineStore` over the preferences SoT) and
 * PROJECTED to [UserEditableSettings] with the stream-preserving `.mapContent { }` and EXPOSED as
 * [settings] — the same shape `feature/amortization` uses; the dialogs collect its state and render
 * it with `ScreenContent`, retry wired to the stream.
 *
 * There is deliberately NO bespoke `SettingsUiState` envelope any more: a hand-rolled
 * `Loading | Success` pair is a reimplementation of `ScreenState`, and it silently had no error
 * arm — a failed preferences read left the dialog stuck on "Loading…" forever with nothing to
 * retry. `ScreenState` carries Loading / Content / Empty / Error / NoNetwork and the stream's own
 * `retry()` re-runs the store read, so that state is now representable and recoverable.
 *
 * WRITES stay on the repository's typed setters (`setThemeBrand`, `setLanguage`, …): routing
 * them through `store.write` would funnel every individual preference through one whole-`UserData`
 * blob write, losing the per-setting API for no benefit.
 */
class SettingsViewModel(
    private val settingsRepository: UserDataRepository,
    private val analyticsHelper: AnalyticsHelper,
    deviceIntegrity: DeviceIntegrity,
) : BaseViewModel<Unit, Nothing, SettingsAction>(Unit) {

    /**
     * Tamper-detection showcase: what the platform found about this device (root / jailbreak, attached debugger),
     * read once — the Privacy sheet shows it as a notice. Nothing here changes while the app runs.
     */
    val deviceIntegrity: DeviceIntegritySnapshot = deviceIntegrity.snapshot()

    /** The store-backed preferences read, projected to what the dialogs edit — they render this stream. */
    val settings: ScreenDataStream<UserEditableSettings> = settingsRepository.userDataStream(viewModelScope)
        .mapContent { userData, _ ->
            UserEditableSettings(
                brand = userData.themeBrand,
                useDynamicColor = userData.useDynamicColor,
                darkThemeConfig = userData.darkThemeConfig,
                language = userData.appLanguage,
                analyticsConsent = userData.analyticsConsent,
                crashReportingConsent = userData.crashReportingConsent,
            )
        }

    override fun handleAction(action: SettingsAction) {
        when (action) {
            is SettingsAction.UpdateThemeBrand -> viewModelScope.launch {
                analyticsHelper.logThemeBrandChanged(action.themeBrand)
                settingsRepository.setThemeBrand(action.themeBrand)
            }
            is SettingsAction.UpdateDarkThemeConfig -> viewModelScope.launch {
                analyticsHelper.logThemeChanged(action.darkThemeConfig)
                settingsRepository.setDarkThemeConfig(action.darkThemeConfig)
            }
            is SettingsAction.UpdateDynamicColor -> viewModelScope.launch {
                analyticsHelper.logDynamicColorPreferences(action.useDynamicColor)
                settingsRepository.setDynamicColorPreference(action.useDynamicColor)
            }
            is SettingsAction.UpdateLanguage -> viewModelScope.launch {
                analyticsHelper.logLanguageChanged(action.language)
                settingsRepository.setLanguage(action.language)
            }
            // Deliberately NOT logged as an analytics event: a consent change is not usage data, and logging
            // a withdrawal would itself be processing the user just refused.
            is SettingsAction.UpdateAnalyticsConsent -> viewModelScope.launch {
                settingsRepository.setAnalyticsConsent(action.granted)
            }
            is SettingsAction.UpdateCrashReportingConsent -> viewModelScope.launch {
                settingsRepository.setCrashReportingConsent(action.granted)
            }
        }
    }

    /** Convenience emitter — see [SettingsAction.UpdateThemeBrand]. */
    fun updateThemeBrand(themeBrand: ThemeBrand) = trySendAction(SettingsAction.UpdateThemeBrand(themeBrand))

    /** Convenience emitter — see [SettingsAction.UpdateDarkThemeConfig]. */
    fun updateDarkThemeConfig(darkThemeConfig: DarkThemeConfig) =
        trySendAction(SettingsAction.UpdateDarkThemeConfig(darkThemeConfig))

    /** Convenience emitter — see [SettingsAction.UpdateDynamicColor]. */
    fun updateDynamicColorPreference(useDynamicColor: Boolean) =
        trySendAction(SettingsAction.UpdateDynamicColor(useDynamicColor))

    /** Convenience emitter — see [SettingsAction.UpdateLanguage]. */
    fun updateLanguage(language: LanguageConfig) = trySendAction(SettingsAction.UpdateLanguage(language))

    /** Convenience emitter — see [SettingsAction.UpdateAnalyticsConsent]. */
    fun updateAnalyticsConsent(granted: Boolean) = trySendAction(SettingsAction.UpdateAnalyticsConsent(granted))

    /** Convenience emitter — see [SettingsAction.UpdateCrashReportingConsent]. */
    fun updateCrashReportingConsent(granted: Boolean) =
        trySendAction(SettingsAction.UpdateCrashReportingConsent(granted))
}

/** Preference-mutation intents accepted by [SettingsViewModel]. */
sealed interface SettingsAction {
    /**
     * Change the theme brand (Android / default).
     *
     * @property themeBrand the brand to switch to.
     */
    data class UpdateThemeBrand(val themeBrand: ThemeBrand) : SettingsAction

    /**
     * Change the dark-theme configuration (system / light / dark).
     *
     * @property darkThemeConfig the preference to apply.
     */
    data class UpdateDarkThemeConfig(val darkThemeConfig: DarkThemeConfig) : SettingsAction

    /**
     * Toggle Material You dynamic color.
     *
     * @property useDynamicColor the new value.
     */
    data class UpdateDynamicColor(val useDynamicColor: Boolean) : SettingsAction

    /**
     * Change the app language.
     *
     * @property language the language to switch to.
     */
    data class UpdateLanguage(val language: LanguageConfig) : SettingsAction

    /**
     * Give or withdraw consent to usage analytics.
     *
     * @property granted the user's choice.
     */
    data class UpdateAnalyticsConsent(val granted: Boolean) : SettingsAction

    /**
     * Give or withdraw consent to crash reporting.
     *
     * @property granted the user's choice.
     */
    data class UpdateCrashReportingConsent(val granted: Boolean) : SettingsAction
}

/**
 * The subset of preferences this screen owns — deliberately narrower than `UserData`, so a settings screen cannot
 * write a lock or session field.
 */
data class UserEditableSettings(
    /** Selected colour brand. */
    val brand: ThemeBrand,
    /** Whether to derive the palette from platform dynamic colour. */
    val useDynamicColor: Boolean,
    /** Dark-mode preference. */
    val darkThemeConfig: DarkThemeConfig,
    /** Selected app language. */
    val language: LanguageConfig,
    /** Consent to share usage analytics. */
    val analyticsConsent: Boolean = false,
    /** Consent to send crash reports. */
    val crashReportingConsent: Boolean = false,
)

private fun AnalyticsHelper.logThemeBrandChanged(themeBrand: ThemeBrand) {
    logEvent(
        type = "theme_brand_changed",
        params = mapOf(
            "theme_brand" to themeBrand.name,
        ),
    )
}

private fun AnalyticsHelper.logDynamicColorPreferences(useDynamicColor: Boolean) {
    logEvent(
        type = "dynamic_color_preference_changed",
        params = mapOf(
            "use_dynamic_color" to useDynamicColor.toString(),
        ),
    )
}

private fun AnalyticsHelper.logThemeChanged(themeConfig: DarkThemeConfig) {
    logEvent(
        type = "dark_theme_config_changed",
        params = mapOf(
            "dark_theme_config" to themeConfig.name,
        ),
    )
}

private fun AnalyticsHelper.logLanguageChanged(language: LanguageConfig) {
    logEvent(
        type = "language_changed",
        params = mapOf(
            "language" to (language.localeName ?: "system_default"),
        ),
    )
}
