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

import androidx.compose.runtime.staticCompositionLocalOf

const val UI_STYLE_PREFERENCE_KEY = "ui_style"

/**
 * 统一的界面风格枚举。
 *
 * - [Material3]：默认 Material 3 Expressive 风格。
 * - [Miuix]：基于 compose-miuix-ui 的类 HyperOS 风格（KMP 全平台可用）。
 * - [LiquidGlass]：旧版 Liquid Glass 皮肤，已停止提供并会把旧偏好迁移到 Mochi。
 * - [Mochi]：基于 Mochi Compose 的麻薯液态玻璃风格（当前仅 Android 支持）。
 */
enum class UiStyle(
    val prefValue: String,
    val displayName: String,
) {
    Material3("material", "Material 3"),
    Miuix("miuix", "Miuix"),
    LiquidGlass("liquid_glass", "Liquid Glass"),
    Mochi("mochi", "Mochi"),
    ;

    val isSupported: Boolean
        get() = when (this) {
            Material3, Miuix -> true
            LiquidGlass -> false
            Mochi -> isMochiSupported
        }

    fun resolveEffective(): UiStyle = when {
        isSupported -> this
        this == LiquidGlass -> Default
        else -> Material3
    }

    companion object {
        val Default: UiStyle
            get() = if (isMochiSupported) Mochi else Material3

        fun fromValueOrDefault(value: String?): UiStyle {
            if (value.isNullOrBlank()) return Default
            // 旧版 Liquid Glass 已移除；保留读取能力，让升级用户直接落到新的 Mochi 液态玻璃。
            if (value.equals("liquid_glass", ignoreCase = true) || value.equals("LiquidGlass", ignoreCase = true)) {
                return Default
            }
            return entries.firstOrNull {
                it.prefValue.equals(value, ignoreCase = true) ||
                    it.name.equals(value, ignoreCase = true)
            } ?: Default
        }
    }
}

/** 当前窗口生效的视觉风格（已按平台能力降级）。 */
val LocalUiStyle = staticCompositionLocalOf { UiStyle.Material3 }

/** Mochi 组件库目前只随安卓端打包；其他平台保留 Mochi 偏好但运行时回退到 Material 3。 */
expect val isMochiSupported: Boolean
