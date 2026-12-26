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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.zly2006.zhihu.ui.mochi.LocalMochiWidgets

/**
 * 二级设置/列表页的 Mochi 原生紧凑标题 + 懒加载列表页骨架。
 *
 * Android 路径直接调用 MochiLazyCompactTitleScaffold：标题栏、返回、列表滚动、内容间距、安全区、
 * 越界回弹和背景全部由 Mochi 负责，页面只需用 LazyListScope 提供 MochiSettingsSection/Row。
 * 非 Android 继续使用原有 AppScaffold，保证桌面/iOS 编译与旧皮肤可用。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MochiLazyCompactTitlePage(
    title: String,
    onBack: () -> Unit,
    listState: LazyListState,
    modifier: Modifier = Modifier,
    content: LazyListScope.() -> Unit,
) {
    val mochi = LocalMochiWidgets.current
    if (mochi != null) {
        mochi.LazyCompactTitlePage(
            title = title,
            modifier = modifier,
            listState = listState,
            navigationIcon = {
                mochi.BackButton(
                    onClick = onBack,
                    modifier = Modifier,
                )
            },
            content = content,
        )
    } else {
        AppScaffold(
            modifier = modifier,
            topBar = {
                AppLargeTopAppBar(
                    title = { Text(title) },
                    navigationIcon = {
                        AppIconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                        }
                    },
                )
            },
        ) { innerPadding ->
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = innerPadding,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                content()
            }
        }
    }
}
