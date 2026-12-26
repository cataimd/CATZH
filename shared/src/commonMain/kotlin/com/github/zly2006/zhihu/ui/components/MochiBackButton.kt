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

package com.github.zly2006.zhihu.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.github.zly2006.zhihu.ui.mochi.LocalMochiWidgets

/**
 * 全应用统一的 Mochi 返回按钮。
 *
 * Android 直接调用 MochiBackButton；其他平台没有 Mochi 组件时回退到 AppIconButton。
 * 业务页不要再自绘圆形返回箭头，否则返回逻辑和视觉不会跟随 Mochi。
 */
@Composable
fun MochiBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val mochi = LocalMochiWidgets.current
    if (mochi != null) {
        mochi.BackButton(
            onClick = onClick,
            modifier = modifier,
        )
    } else {
        AppIconButton(
            onClick = onClick,
            modifier = modifier,
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
        }
    }
}
