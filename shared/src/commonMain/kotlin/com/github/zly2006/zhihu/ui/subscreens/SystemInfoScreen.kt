/*
 * catzh - a lightweight, Mochi-styled Zhihu reader.
 * Based on Zhihu++ 0.32.1 (Copyright (C) 2024-2026 zly2006 and contributors).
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

package com.github.zly2006.zhihu.ui.subscreens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.github.zly2006.zhihu.navigation.LocalNavigator
import com.github.zly2006.zhihu.platform.platformName
import com.github.zly2006.zhihu.ui.components.AppIconButton
import com.github.zly2006.zhihu.ui.components.AppLargeTopAppBar
import com.github.zly2006.zhihu.ui.components.AppScaffold
import com.github.zly2006.zhihu.ui.components.MochiSettingsRow
import com.github.zly2006.zhihu.ui.components.MochiSettingsSection
import com.github.zly2006.zhihu.ui.components.MochiLazyCompactTitlePage
import com.github.zly2006.zhihu.ui.rememberAppVersionInfo

/**
 * Minimal app information page for catzh.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SystemInfoScreen() {
    val navigator = LocalNavigator.current
    val listState = rememberLazyListState()
    val versionInfo = rememberAppVersionInfo()

    MochiLazyCompactTitlePage(
        title = "系统信息",
        onBack = navigator.onNavigateBack,
        listState = listState,
        modifier = Modifier.fillMaxSize(),
    ) {
            item {
            MochiSettingsSection(header = "应用") {
                MochiSettingsRow(
                    title = "应用名称",
                    value = "catzh",
                )
                MochiSettingsRow(
                    title = "版本",
                    value = versionInfo,
                )
                MochiSettingsRow(
                    title = "应用标识",
                    value = "com.catzh",
                )
                MochiSettingsRow(
                    title = "运行平台",
                    value = platformName,
                )
                MochiSettingsRow(
                    title = "许可证",
                    value = "AGPL-3.0-only",
                )
            }
            }

            item {
            MochiSettingsSection(
                header = "关于 catzh",
                footer = "本软件仅供学习交流使用。应用内内容由知乎网站提供，著作权归其对应作者所有。",
            ) {
                MochiSettingsRow(
                    title = "设计语言",
                    value = "Mochi",
                )
                MochiSettingsRow(
                    title = "正文字体",
                    value = "系统默认字体",
                )
            }
            }
        }
}
