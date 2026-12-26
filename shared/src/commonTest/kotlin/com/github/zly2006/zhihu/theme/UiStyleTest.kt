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

import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

class UiStyleTest {
    @AfterTest
    fun tearDown() {
        ThemeManager.load(ThemeSnapshot())
    }

    @Test
    fun fromValueOrDefault_acceptsPrefAndEnumNames() {
        assertEquals(UiStyle.Default, UiStyle.fromValueOrDefault(null))
        assertEquals(UiStyle.Default, UiStyle.fromValueOrDefault(""))
        assertEquals(UiStyle.Default, UiStyle.fromValueOrDefault("unknown"))
        assertEquals(UiStyle.Material3, UiStyle.fromValueOrDefault("material"))
        assertEquals(UiStyle.Material3, UiStyle.fromValueOrDefault("Material3"))
        assertEquals(UiStyle.Miuix, UiStyle.fromValueOrDefault("miuix"))
        assertEquals(UiStyle.Miuix, UiStyle.fromValueOrDefault("Miuix"))
        // 旧 Liquid Glass 皮肤已移除，旧偏好会迁移到默认的 Mochi 液态玻璃皮肤。
        assertEquals(UiStyle.Default, UiStyle.fromValueOrDefault("liquid_glass"))
        assertEquals(UiStyle.Default, UiStyle.fromValueOrDefault("LiquidGlass"))
        assertEquals(UiStyle.Mochi, UiStyle.fromValueOrDefault("mochi"))
        assertEquals(UiStyle.Mochi, UiStyle.fromValueOrDefault("Mochi"))
    }

    @Test
    fun resolveEffective_fallsBackWhenUnsupported() {
        assertEquals(UiStyle.Material3, UiStyle.Material3.resolveEffective())
        assertEquals(UiStyle.Miuix, UiStyle.Miuix.resolveEffective())
        assertEquals(UiStyle.Default, UiStyle.LiquidGlass.resolveEffective())
        val expectedMochi = if (isMochiSupported) UiStyle.Mochi else UiStyle.Material3
        assertEquals(expectedMochi, UiStyle.Mochi.resolveEffective())
    }

    @Test
    fun themeManager_persistsUiStyleInSnapshot() {
        ThemeManager.load(ThemeSnapshot(uiStyle = UiStyle.Miuix))
        assertEquals(UiStyle.Miuix, ThemeManager.snapshot().uiStyle)

        ThemeManager.setUiStyle(UiStyle.LiquidGlass)
        assertEquals(UiStyle.LiquidGlass, ThemeManager.snapshot().uiStyle)
        assertEquals(UiStyle.LiquidGlass, ThemeManager.currentUiStyle())
    }

    @Test
    fun topBarStyle_acceptsPrefAndUnknownValues() {
        assertEquals(TopBarStyle.TranslucentFade, TopBarStyle.fromValueOrDefault(null))
        assertEquals(TopBarStyle.TranslucentFade, TopBarStyle.fromValueOrDefault("unknown"))
        assertEquals(TopBarStyle.Frosted, TopBarStyle.fromValueOrDefault("frosted"))
        assertEquals(TopBarStyle.GradientBlur, TopBarStyle.fromValueOrDefault("gradient_blur"))
        assertEquals(TopBarStyle.SolidFade, TopBarStyle.fromValueOrDefault("SolidFade"))
        assertEquals(TopBarStyle.TranslucentFade, TopBarStyle.fromValueOrDefault("translucent_fade"))
        assertEquals(TopBarStyle.TranslucentFade, TopBarStyle.fromValueOrDefault("半透明渐隐"))
    }

    @Test
    fun themeManager_persistsTopBarStyleInSnapshot() {
        ThemeManager.load(ThemeSnapshot(topBarStyle = TopBarStyle.TranslucentFade))
        assertEquals(TopBarStyle.TranslucentFade, ThemeManager.snapshot().topBarStyle)

        ThemeManager.setTopBarStyle(TopBarStyle.GradientBlur)
        assertEquals(TopBarStyle.GradientBlur, ThemeManager.snapshot().topBarStyle)
        assertEquals(TopBarStyle.GradientBlur, ThemeManager.currentTopBarStyle())
    }
}
