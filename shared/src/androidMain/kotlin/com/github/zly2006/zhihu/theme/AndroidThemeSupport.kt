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

import android.app.Activity
import android.content.Context
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.github.zly2006.zhihu.platform.androidSettingsStore
import com.github.zly2006.zhihu.theme.ThemeMode

object AndroidThemeSettings {
    private const val MOCHI_DEFAULT_SKIN_MIGRATION_KEY = "mochiDefaultSkinApplied"
    private const val MONOCHROME_DEFAULT_PALETTE_MIGRATION_KEY = "monochromeDefaultPaletteApplied"

    fun initialize(context: Context) {
        val settings = context.settings
        // 首次安装或从旧版本升级时默认进入 Mochi；只覆写一次，之后仍尊重用户在设置里的选择。
        if (!settings.getBoolean(MOCHI_DEFAULT_SKIN_MIGRATION_KEY, false)) {
            settings.putString(UI_STYLE_PREFERENCE_KEY, UiStyle.Mochi.prefValue)
            settings.putBoolean(MOCHI_DEFAULT_SKIN_MIGRATION_KEY, true)
        }
        // 本版起默认改为黑白主题。已有安装只迁移一次，之后用户在外观页选择的
        // “跟随系统/自选颜色”不会再被覆盖。
        if (!settings.getBoolean(MONOCHROME_DEFAULT_PALETTE_MIGRATION_KEY, false)) {
            settings.putBoolean("useDynamicColor", false)
            settings.putInt("customThemeColor", 0xFF000000.toInt())
            settings.putInt("backgroundColorLight", 0xFFFFFFFF.toInt())
            settings.putInt("backgroundColorDark", 0xFF000000.toInt())
            settings.putBoolean(MONOCHROME_DEFAULT_PALETTE_MIGRATION_KEY, true)
        }
        // 现在界面风格只保留 Mochi；旧的 Material 3 / Miuix 偏好统一迁移到 Mochi。
        settings.putString(UI_STYLE_PREFERENCE_KEY, UiStyle.Mochi.prefValue)
        ThemeManager.load(readSnapshot(context))
    }

    fun setUseDynamicColor(context: Context, useDynamic: Boolean) {
        ThemeManager.setUseDynamicColor(useDynamic)
        context.settings.putBoolean("useDynamicColor", useDynamic)
    }

    fun setCustomColor(context: Context, color: Color) {
        ThemeManager.setCustomColor(color)
        context.settings.putInt("customThemeColor", color.toArgb())
    }

    fun setBackgroundColor(context: Context, color: Color, isDark: Boolean) {
        ThemeManager.setBackgroundColor(color, isDark)
        val key = if (isDark) "backgroundColorDark" else "backgroundColorLight"
        context.settings.putInt(key, color.toArgb())
    }

    fun setThemeMode(context: Context, mode: ThemeMode) {
        ThemeManager.setThemeMode(mode)
        context.settings.putString("themeMode", mode.name)
    }

    fun setUiStyle(context: Context, style: UiStyle) {
        ThemeManager.setUiStyle(style)
        context.settings.putString(UI_STYLE_PREFERENCE_KEY, style.prefValue)
    }

    fun setTopBarStyle(context: Context, style: TopBarStyle) {
        ThemeManager.setTopBarStyle(style)
        context.settings.putString(TOP_BAR_STYLE_PREFERENCE_KEY, style.prefValue)
    }

    private fun readSnapshot(context: Context): ThemeSnapshot {
        val settings = context.settings
        val themeModeValue = settings.getString("themeMode", ThemeMode.SYSTEM.name)
        val themeMode = try {
            ThemeMode.valueOf(themeModeValue)
        } catch (_: IllegalArgumentException) {
            ThemeMode.SYSTEM
        }
        val uiStyle = UiStyle.Mochi
        val topBarStyle = TopBarStyle.fromValueOrDefault(
            settings.getString(TOP_BAR_STYLE_PREFERENCE_KEY, TopBarStyle.Default.prefValue),
        )
        return ThemeSnapshot(
            useDynamicColor = settings.getBoolean("useDynamicColor", false),
            customColor = settings.getInt("customThemeColor", 0xFF000000.toInt()),
            backgroundColorLight = settings.getInt("backgroundColorLight", 0xFFFFFFFF.toInt()),
            backgroundColorDark = settings.getInt("backgroundColorDark", 0xFF000000.toInt()),
            themeMode = themeMode,
            uiStyle = uiStyle,
            topBarStyle = topBarStyle,
            alwaysWhiteBackground = settings.getBoolean(ALWAYS_WHITE_BACKGROUND_PREFERENCE_KEY, true),
        )
    }

    private val Context.settings
        get() = androidSettingsStore(this)
}

@Composable
actual fun currentSystemInDarkTheme(): Boolean = isSystemInDarkTheme()

@Composable
actual fun platformDynamicColorScheme(darkTheme: Boolean): ColorScheme? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
    val context = LocalContext.current
    return if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
}

@Composable
actual fun PlatformSystemBarEffect(darkTheme: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    SideEffect {
        val window = (view.context as? Activity)?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !darkTheme
            isAppearanceLightNavigationBars = !darkTheme
        }
    }
}
