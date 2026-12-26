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

import androidx.compose.runtime.Composable
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.github.zly2006.zhihu.ui.mochi.LocalMochiWidgets

/**
 * 原生 Mochi 页面覆盖层。
 *
 * 用在“账号设置 MochiSheet 上再打开外观等页面”的场景：Android 内部用 MochiNavHost 推入页面，
 * 页面返回和系统预测性返回使用 Mochi 原生页面转场，重新露出下方的账号 Sheet。
 * 非 Android fallback 至少保留当前行为。
 */
@Composable
fun MochiPageOverlay(
    onDismissRequest: () -> Unit,
    content: @Composable (onBack: () -> Unit) -> Unit,
) {
    val mochi = LocalMochiWidgets.current
    if (mochi != null) {
        mochi.PageOverlay(onDismissRequest = onDismissRequest, content = content)
    } else {
        Dialog(
            onDismissRequest = onDismissRequest,
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnClickOutside = false,
            ),
        ) {
            content { onDismissRequest() }
        }
    }
}
