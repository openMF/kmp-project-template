/*
 * Copyright 2025 Mifos Initiative
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 *
 * See https://github.com/openMF/kmp-project-template/blob/main/LICENSE
 */
package kpt.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import kpt.core.base.designsystem.core.KptTypography
import kpt.core.base.designsystem.toKptTypography
import kpt.core.designsystem.generated.resources.Res
import kpt.core.designsystem.generated.resources.outfit_black
import kpt.core.designsystem.generated.resources.outfit_bold
import kpt.core.designsystem.generated.resources.outfit_extra_bold
import kpt.core.designsystem.generated.resources.outfit_extra_light
import kpt.core.designsystem.generated.resources.outfit_light
import kpt.core.designsystem.generated.resources.outfit_medium
import kpt.core.designsystem.generated.resources.outfit_regular
import kpt.core.designsystem.generated.resources.outfit_semi_bold
import kpt.core.designsystem.generated.resources.outfit_thin
import org.jetbrains.compose.resources.Font

/**
 * The app's font family, applied across the type scale. A fork overrides this to brand its
 * typography without restating every style.
 */
val fontFamily: FontFamily
    @Composable get() = FontFamily(
        Font(Res.font.outfit_black, FontWeight.Black),
        Font(Res.font.outfit_bold, FontWeight.Bold),
        Font(Res.font.outfit_semi_bold, FontWeight.SemiBold),
        Font(Res.font.outfit_medium, FontWeight.Medium),
        Font(Res.font.outfit_regular, FontWeight.Normal),
        Font(Res.font.outfit_light, FontWeight.Light),
        Font(Res.font.outfit_thin, FontWeight.Thin),
        Font(Res.font.outfit_extra_light, FontWeight.ExtraLight),
        Font(Res.font.outfit_extra_bold, FontWeight.ExtraBold),
    )

/**
 * The type scale [KptTheme] applies — the fork-owned half of typography, as `ForkTheme.kt` is for colour.
 *
 * The template ships the stock Material 3 scale set in [fontFamily]. A fork whose design system has its own sizes
 * or weights returns that scale here, e.g. `Typography(headlineMedium = TextStyle(...), ...).toKptTypography()`
 * (the no-argument overload copies each style exactly, with no template adjustments).
 */
val appTypography: KptTypography
    @Composable get() = Typography().toKptTypography(fontFamily)
