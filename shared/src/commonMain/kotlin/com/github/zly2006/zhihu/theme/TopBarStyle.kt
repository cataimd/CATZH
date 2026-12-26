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

/** 设置里「顶栏样式」所用的持久化键。 */
const val TOP_BAR_STYLE_PREFERENCE_KEY = "topBarStyle"

/**
 * Mochi 液态玻璃顶栏的滚动边缘样式。
 *
 * 这里保留知乎++ 自己的偏好值，由 Android 主题宿主映射到 Mochi 的
 * `MochiTopBarStyle`，这样 common 代码和桌面/原生占位实现不依赖仅 Android 的 Mochi 类型。
 */
enum class TopBarStyle(
    val prefValue: String,
    val displayName: String,
) {
    Frosted("frosted", "毛玻璃"),
    GradientBlur("gradient_blur", "渐变模糊"),
    SolidFade("solid_fade", "实色渐隐"),
    TranslucentFade("translucent_fade", "半透明渐隐"),
    ;

    companion object {
        /** 默认跟随参考截图里的「半透明渐隐」，用户仍可在外观设置中切换四种样式。 */
        val Default: TopBarStyle = TranslucentFade

        fun fromValueOrDefault(value: String?): TopBarStyle {
            if (value.isNullOrBlank()) return Default
            if (value.equals("渐变模糊", ignoreCase = true)) return GradientBlur
            if (value.equals("实色渐隐", ignoreCase = true)) return SolidFade
            if (value.equals("半透明渐隐", ignoreCase = true)) return TranslucentFade
            if (value.equals("毛玻璃", ignoreCase = true)) return Frosted
            return entries.firstOrNull {
                it.prefValue.equals(value, ignoreCase = true) ||
                    it.name.equals(value, ignoreCase = true)
            } ?: Default
        }
    }
}
