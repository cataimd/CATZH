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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.github.zly2006.zhihu.theme.ThemeMode

/** 选色只影响界面元素，页面背景强制保持白色。 */
const val ALWAYS_WHITE_BACKGROUND_PREFERENCE_KEY = "alwaysWhiteBackground"
const val MOCHI_REALTIME_GLASS_PREFERENCE_KEY = "mochiRealtimeGlass"
const val DEFAULT_MOCHI_REALTIME_GLASS = false

/** 判断主题种子是否为灰阶（纯黑、纯白及各级灰色）。 */
fun isGrayscaleColor(color: Color): Boolean =
    maxOf(color.red, color.green, color.blue) - minOf(color.red, color.green, color.blue) < 0.02f

data class ThemeSnapshot(
    val useDynamicColor: Boolean = false,
    val customColor: Int = 0xFF000000.toInt(),
    val backgroundColorLight: Int = 0xFFFFFFFF.toInt(),
    val backgroundColorDark: Int = 0xFF000000.toInt(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val uiStyle: UiStyle = UiStyle.Default,
    val topBarStyle: TopBarStyle = TopBarStyle.Default,
    val alwaysWhiteBackground: Boolean = false,
)

object ThemeManager {
    private val useDynamicColor = mutableStateOf(false)
    private val customColorInt = mutableIntStateOf(0xFF000000.toInt())
    private val backgroundColorLight = mutableIntStateOf(0xFFFFFFFF.toInt())
    private val backgroundColorDark = mutableIntStateOf(0xFF000000.toInt())
    private val themeMode = mutableStateOf(ThemeMode.SYSTEM)
    private val uiStyle = mutableStateOf(UiStyle.Default)
    private val topBarStyle = mutableStateOf(TopBarStyle.Default)
    private val alwaysWhiteBackground = mutableStateOf(false)
    private var uiStyleInitialized = false

    @Composable
    fun getUseDynamicColor(): Boolean = useDynamicColor.value

    @Composable
    fun getCustomColor(): Color = Color(customColorInt.intValue)

    @Composable
    fun getBackgroundColor(): Color = if (isDarkTheme()) {
        Color(backgroundColorDark.intValue)
    } else {
        Color(backgroundColorLight.intValue)
    }

    @Composable
    fun getThemeMode(): ThemeMode = themeMode.value

    @Composable
    fun getUiStyle(): UiStyle = uiStyle.value

    @Composable
    fun getTopBarStyle(): TopBarStyle = topBarStyle.value

    @Composable
    fun getAlwaysWhiteBackground(): Boolean = alwaysWhiteBackground.value

    fun currentUiStyle(): UiStyle = uiStyle.value

    fun currentTopBarStyle(): TopBarStyle = topBarStyle.value

    var isDarkTheme: Boolean = false
        private set

    @Composable
    fun isDarkTheme(): Boolean {
        val isDark = !alwaysWhiteBackground.value &&
            resolveDarkTheme(themeMode.value, currentSystemInDarkTheme())
        isDarkTheme = isDark
        return isDark
    }

    fun load(snapshot: ThemeSnapshot) {
        useDynamicColor.value = snapshot.useDynamicColor
        customColorInt.intValue = snapshot.customColor
        backgroundColorLight.intValue = snapshot.backgroundColorLight
        backgroundColorDark.intValue = snapshot.backgroundColorDark
        themeMode.value = snapshot.themeMode
        uiStyle.value = snapshot.uiStyle
        topBarStyle.value = snapshot.topBarStyle
        alwaysWhiteBackground.value = snapshot.alwaysWhiteBackground
        uiStyleInitialized = true
    }

    fun syncUiStyleIfUninitialized(storedValue: String?) {
        if (!uiStyleInitialized) {
            uiStyle.value = UiStyle.fromValueOrDefault(storedValue)
            uiStyleInitialized = true
        }
    }

    fun snapshot(): ThemeSnapshot = ThemeSnapshot(
        useDynamicColor = useDynamicColor.value,
        customColor = customColorInt.intValue,
        backgroundColorLight = backgroundColorLight.intValue,
        backgroundColorDark = backgroundColorDark.intValue,
        themeMode = themeMode.value,
        uiStyle = uiStyle.value,
        topBarStyle = topBarStyle.value,
        alwaysWhiteBackground = alwaysWhiteBackground.value,
    )

    fun setUseDynamicColor(useDynamic: Boolean) {
        useDynamicColor.value = useDynamic
    }

    fun setCustomColor(color: Color) {
        customColorInt.intValue = color.toArgb()
    }

    fun setBackgroundColor(color: Color, isDark: Boolean) {
        val colorInt = color.toArgb()
        if (isDark) {
            backgroundColorDark.intValue = colorInt
        } else {
            backgroundColorLight.intValue = colorInt
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        themeMode.value = mode
    }

    fun setUiStyle(style: UiStyle) {
        uiStyle.value = style
        uiStyleInitialized = true
    }

    fun setTopBarStyle(style: TopBarStyle) {
        topBarStyle.value = style
    }

    fun setAlwaysWhiteBackground(enabled: Boolean) {
        alwaysWhiteBackground.value = enabled
    }
}

fun resolveDarkTheme(
    themeMode: ThemeMode,
    systemDarkTheme: Boolean,
): Boolean = when (themeMode) {
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
    ThemeMode.SYSTEM -> systemDarkTheme
}
