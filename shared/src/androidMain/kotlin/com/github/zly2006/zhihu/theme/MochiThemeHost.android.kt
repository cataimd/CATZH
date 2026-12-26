/*
 * Zhihu++ - Free & Ad-Free Zhihu client for all platforms.
 * Copyright (C) 2024-2026, zly2006 <i@zly2006.me>
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation (version 3 only).
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.github.zly2006.zhihu.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.github.zly2006.zhihu.platform.rememberSettingsStore
import com.github.zly2006.zhihu.ui.mochi.AndroidMochiWidgets
import com.github.zly2006.zhihu.ui.mochi.LocalMochiWidgets
import com.github.zly2006.zhihu.ui.rememberObservedSetting
import ui.feice.mochi.theme.ColorSchemeMode
import ui.feice.mochi.theme.MochiColorScheme
import ui.feice.mochi.theme.MochiGraphics
import ui.feice.mochi.theme.MochiGraphicsLevel
import ui.feice.mochi.theme.MochiScrollEdge
import ui.feice.mochi.theme.MochiTextStyles
import ui.feice.mochi.theme.MochiTheme
import ui.feice.mochi.theme.MochiTopBarStyle
import ui.feice.mochi.theme.ThemeController
import ui.feice.mochi.theme.defaultShapes
import ui.feice.mochi.theme.defaultTextStyles
import ui.feice.mochi.theme.mochiGlassMaterials

@Composable
actual fun ZhihuMochiTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    val useDynamicColor = ThemeManager.getUseDynamicColor()
    val customColor = ThemeManager.getCustomColor()
    val themeMode = ThemeManager.getThemeMode()
    val alwaysWhiteBackground = ThemeManager.getAlwaysWhiteBackground()
    val settings = rememberSettingsStore()
    val mochiRealtimeGlass = rememberObservedSetting(settings, MOCHI_REALTIME_GLASS_PREFERENCE_KEY) {
        getBoolean(MOCHI_REALTIME_GLASS_PREFERENCE_KEY, DEFAULT_MOCHI_REALTIME_GLASS)
    }.value
    // 关闭后让 Mochi 着色器玻璃全部走纯色回退（Mid 档），同时 AppScaffold 不再录制背景；
    // 打开恢复 High。只在 Mochi 风格树上设置这个全局档位。
    SideEffect {
        MochiGraphics.level = if (mochiRealtimeGlass) {
            MochiGraphicsLevel.High
        } else {
            MochiGraphicsLevel.Mid
        }
    }
    val controller = remember(themeMode, useDynamicColor, customColor, alwaysWhiteBackground) {
        val dynamicMode = useDynamicColor
        val mode = if (alwaysWhiteBackground) {
            if (dynamicMode) ColorSchemeMode.MonetLight else ColorSchemeMode.Light
        } else {
            when (themeMode) {
                ThemeMode.SYSTEM -> if (dynamicMode) ColorSchemeMode.MonetSystem else ColorSchemeMode.System
                ThemeMode.LIGHT -> if (dynamicMode) ColorSchemeMode.MonetLight else ColorSchemeMode.Light
                ThemeMode.DARK -> if (dynamicMode) ColorSchemeMode.MonetDark else ColorSchemeMode.Dark
            }
        }
        ThemeController(
            colorSchemeMode = mode,
            keyColor = customColor,
        )
    }
    val mochiTextStyles = remember { defaultTextStyles().withSystemFont() }
    val mochiShapes = remember { defaultShapes() }
    val topBarStyle = ThemeManager.getTopBarStyle()
    val mochiMaterials = remember(topBarStyle) {
        mochiGlassMaterials(scrollEdge = MochiScrollEdge.of(topBarStyle.toMochiStyle()))
    }
    val monochromeMode = !useDynamicColor && isGrayscaleColor(customColor)
    val effectiveDarkTheme = darkTheme && !alwaysWhiteBackground
    val monochromeBackground = if (effectiveDarkTheme) Color.Black else Color.White
    val monochromeForeground = if (effectiveDarkTheme) Color.White else Color.Black
    val mochiColors = controller.colorScheme(isDark = effectiveDarkTheme).let { colors ->
        // 默认“黑白”模式只使用纯黑和纯白，不再把背景、卡片、容器和文字层级转成灰色；
        // 只有已读标题等显式特效才允许使用灰色。常白底开启时，选色只影响界面元素，
        // 页面/卡片/面板等表面保持纯白。
        when {
            monochromeMode -> colors.toStrictMonochrome(monochromeBackground, monochromeForeground)
            alwaysWhiteBackground -> colors.toAlwaysWhiteBackground()
            else -> colors
        }
    }
    val materialColors = mochiColors.toMaterialColorScheme()
    val materialTypography = mochiTextStyles.toMaterialTypography()
    val materialShapes = Shapes(
        extraSmall = RoundedCornerShape(4.dp),
        small = RoundedCornerShape(8.dp),
        medium = RoundedCornerShape(12.dp),
        large = RoundedCornerShape(16.dp),
        extraLarge = RoundedCornerShape(28.dp),
    )

    MochiTheme(
        colors = mochiColors,
        textStyles = mochiTextStyles,
        shapes = mochiShapes,
        materials = mochiMaterials,
        systemBarAppearance = false,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides mochiColors.onSurface,
            LocalTextStyle provides mochiTextStyles.bodyLarge,
            LocalMochiWidgets provides AndroidMochiWidgets,
        ) {
            MaterialTheme(
                colorScheme = materialColors,
                typography = materialTypography,
                shapes = materialShapes,
                content = content,
            )
        }
    }
}

private fun MochiColorScheme.toStrictMonochrome(
    background: Color,
    foreground: Color,
): MochiColorScheme = copy(
    primary = foreground,
    onPrimary = background,
    primaryContainer = foreground,
    onPrimaryContainer = background,
    inversePrimary = background,
    secondary = foreground,
    onSecondary = background,
    secondaryContainer = foreground,
    onSecondaryContainer = background,
    tertiary = foreground,
    onTertiary = background,
    tertiaryContainer = foreground,
    onTertiaryContainer = background,
    background = background,
    onBackground = foreground,
    surface = background,
    onSurface = foreground,
    surfaceVariant = background,
    onSurfaceVariant = foreground,
    surfaceTint = background,
    inverseSurface = foreground,
    inverseOnSurface = background,
    error = foreground,
    onError = background,
    errorContainer = foreground,
    onErrorContainer = background,
    outline = foreground,
    outlineVariant = foreground,
    scrim = Color.Black,
    shadow = Color.Black,
    surfaceBright = background,
    surfaceDim = background,
    surfaceContainerLowest = background,
    surfaceContainerLow = background,
    surfaceContainer = background,
    surfaceContainerHigh = background,
    surfaceContainerHighest = background,
)

private fun MochiColorScheme.toAlwaysWhiteBackground(): MochiColorScheme = copy(
    background = Color.White,
    surface = Color.White,
    surfaceVariant = Color.White,
    surfaceTint = Color.White,
    surfaceBright = Color.White,
    surfaceDim = Color.White,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color.White,
)

private fun TopBarStyle.toMochiStyle(): MochiTopBarStyle = when (this) {
    TopBarStyle.Frosted -> MochiTopBarStyle.Frosted
    TopBarStyle.GradientBlur -> MochiTopBarStyle.GradientBlur
    TopBarStyle.SolidFade -> MochiTopBarStyle.SolidFade
    TopBarStyle.TranslucentFade -> MochiTopBarStyle.TranslucentFade
}

/**
 * catzh 只使用系统字体：显式把 Mochi 的每一级文字都绑定到平台默认字体。
 * 这样任何页面、按钮、列表或弹窗都不会继承非系统字体。
 */
private fun MochiTextStyles.withSystemFont(): MochiTextStyles = copy(
    displayLarge = displayLarge.copy(fontFamily = FontFamily.Default),
    displayMedium = displayMedium.copy(fontFamily = FontFamily.Default),
    displaySmall = displaySmall.copy(fontFamily = FontFamily.Default),
    headlineLarge = headlineLarge.copy(fontFamily = FontFamily.Default),
    headlineMedium = headlineMedium.copy(fontFamily = FontFamily.Default),
    headlineSmall = headlineSmall.copy(fontFamily = FontFamily.Default),
    titleLarge = titleLarge.copy(fontFamily = FontFamily.Default),
    titleMedium = titleMedium.copy(fontFamily = FontFamily.Default),
    titleSmall = titleSmall.copy(fontFamily = FontFamily.Default),
    bodyLarge = bodyLarge.copy(fontFamily = FontFamily.Default),
    bodyMedium = bodyMedium.copy(fontFamily = FontFamily.Default),
    bodySmall = bodySmall.copy(fontFamily = FontFamily.Default),
    labelLarge = labelLarge.copy(fontFamily = FontFamily.Default),
    labelMedium = labelMedium.copy(fontFamily = FontFamily.Default),
    labelSmall = labelSmall.copy(fontFamily = FontFamily.Default),
    largeTitle = largeTitle.copy(fontFamily = FontFamily.Default),
    navTitle = navTitle.copy(fontFamily = FontFamily.Default),
    body = body.copy(fontFamily = FontFamily.Default),
    subhead = subhead.copy(fontFamily = FontFamily.Default),
    footnote = footnote.copy(fontFamily = FontFamily.Default),
)

private fun MochiColorScheme.toMaterialColorScheme(): ColorScheme =
    (if (isDark) darkColorScheme() else lightColorScheme()).copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = onPrimaryContainer,
        inversePrimary = inversePrimary,
        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = secondaryContainer,
        onSecondaryContainer = onSecondaryContainer,
        tertiary = tertiary,
        onTertiary = onTertiary,
        tertiaryContainer = tertiaryContainer,
        onTertiaryContainer = onTertiaryContainer,
        background = background,
        onBackground = onBackground,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceVariant,
        onSurfaceVariant = onSurfaceVariant,
        surfaceTint = surfaceTint,
        inverseSurface = inverseSurface,
        inverseOnSurface = inverseOnSurface,
        error = error,
        onError = onError,
        errorContainer = errorContainer,
        onErrorContainer = onErrorContainer,
        outline = outline,
        outlineVariant = outlineVariant,
        scrim = scrim,
        surfaceBright = surfaceBright,
        surfaceDim = surfaceDim,
        surfaceContainerLowest = surfaceContainerLowest,
        surfaceContainerLow = surfaceContainerLow,
        surfaceContainer = surfaceContainer,
        surfaceContainerHigh = surfaceContainerHigh,
        surfaceContainerHighest = surfaceContainerHighest,
    )

private fun ui.feice.mochi.theme.MochiTextStyles.toMaterialTypography(): Typography = Typography(
    displayLarge = displayLarge,
    displayMedium = displayMedium,
    displaySmall = displaySmall,
    headlineLarge = headlineLarge,
    headlineMedium = headlineMedium,
    headlineSmall = headlineSmall,
    titleLarge = titleLarge,
    titleMedium = titleMedium,
    titleSmall = titleSmall,
    bodyLarge = bodyLarge,
    bodyMedium = bodyMedium,
    bodySmall = bodySmall,
    labelLarge = labelLarge,
    labelMedium = labelMedium,
    labelSmall = labelSmall,
)
