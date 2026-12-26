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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.zly2006.zhihu.ui.mochi.LocalMochiWidgets

/**
 * Mochi 原生页面文字标签行（MochiTabRow）。
 *
 * 非 Android / 未提供 Mochi 组件时回退到原有的 AppPrimaryScrollableTabRow，避免其它平台失去页面标签。
 */
@Composable
fun MochiPageTabs(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    scrollable: Boolean = true,
) {
    if (labels.isEmpty()) return
    val mochi = LocalMochiWidgets.current
    if (mochi != null) {
        mochi.PageTabs(
            labels = labels,
            selectedIndex = selectedIndex.coerceIn(0, labels.lastIndex),
            onSelect = onSelect,
            modifier = modifier,
            scrollable = scrollable,
        )
        return
    }
    AppPrimaryScrollableTabRow(
        selectedTabIndex = selectedIndex.coerceIn(0, labels.lastIndex),
        modifier = modifier,
    ) {
        labels.forEachIndexed { index, label ->
            AppTab(
                selected = index == selectedIndex,
                onClick = { onSelect(index) },
                modifier = Modifier.padding(horizontal = 4.dp),
            ) {
                Text(
                    text = label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
    }
}

/**
 * Mochi 原生分段控制器（MochiSegmentedControl），用于 2–5 个互斥短选项。
 *
 * 非 Android / 未提供 Mochi 组件时回退到原有的 AppOutlinedButton 行。
 */
@Composable
fun MochiSegmentedOptions(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (labels.isEmpty()) return
    val mochi = LocalMochiWidgets.current
    if (mochi != null) {
        mochi.SegmentedControl(
            labels = labels,
            selectedIndex = selectedIndex.coerceIn(0, labels.lastIndex),
            onSelect = onSelect,
            modifier = modifier.fillMaxWidth(),
        )
        return
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        labels.forEachIndexed { index, label ->
            AppOutlinedButton(
                onClick = { onSelect(index) },
                modifier = Modifier.weight(1f),
            ) {
                Text(label)
            }
        }
    }
}
