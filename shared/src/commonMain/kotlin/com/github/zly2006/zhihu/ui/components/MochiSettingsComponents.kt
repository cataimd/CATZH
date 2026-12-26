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

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.zly2006.zhihu.ui.mochi.LocalMochiWidgets

/**
 * 原生 MochiSheet 设置容器。账号头像点击后在这里承载账号设置，
 * 而不是把整套账户内容当成一个新页面塞进返回栈。
 */
@Composable
fun MochiSettingsSheet(
    show: Boolean,
    title: String,
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val mochi = LocalMochiWidgets.current
    if (mochi != null) {
        mochi.Sheet(
            show = show,
            title = title,
            onDismiss = onDismissRequest,
            modifier = Modifier,
            content = content,
        )
    } else if (show) {
        FallbackSettingsSheet(onDismissRequest = onDismissRequest, title = title, content = content)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FallbackSettingsSheet(
    onDismissRequest: () -> Unit,
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    MyModalBottomSheet(onDismissRequest = onDismissRequest) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = 20.dp, top = 12.dp, end = 20.dp, bottom = 8.dp),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            content()
        }
    }
}

@Composable
fun MochiSettingsSection(
    header: String?,
    footer: String? = null,
    modifier: Modifier = Modifier,
    settingKey: String? = null,
    highlightedKey: String = "",
    onPositioned: ((Int) -> Unit)? = null,
    bringIntoViewRequester: BringIntoViewRequester? = null,
    content: @Composable () -> Unit,
) {
    val mochi = LocalMochiWidgets.current
    if (mochi != null) {
        val sectionModifier = modifier.highlightSetting(
            settingKey = settingKey,
            highlightedKey = highlightedKey,
            onPositioned = onPositioned,
            bringIntoViewRequester = bringIntoViewRequester,
        )
        mochi.SettingsSection(
            header = header,
            footer = footer,
            modifier = sectionModifier,
            content = content,
        )
    } else {
        val footerSlot: (@Composable () -> Unit)? = if (footer != null) {
            { Text(footer.orEmpty()) }
        } else {
            null
        }
        SettingItemGroup(
            modifier = modifier,
            title = header,
            footer = footerSlot,
            settingKey = settingKey,
            highlightedKey = highlightedKey,
            onPositioned = onPositioned,
            bringIntoViewRequester = bringIntoViewRequester,
        ) {
            content()
        }
    }
}

@Composable
fun MochiSettingsRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    value: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    destructive: Boolean = false,
    chevron: Boolean = false,
    leadingTile: Boolean = false,
    leadingSize: Dp = 28.dp,
    toggleableState: ToggleableState? = null,
    bottom: (@Composable () -> Unit)? = null,
    settingKey: String? = null,
    highlightedKey: String = "",
    onPositioned: ((Int) -> Unit)? = null,
    bringIntoViewRequester: BringIntoViewRequester? = null,
) {
    val mochi = LocalMochiWidgets.current
    if (mochi != null) {
        val rowModifier = modifier.highlightSetting(
            settingKey = settingKey,
            highlightedKey = highlightedKey,
            onPositioned = onPositioned,
            bringIntoViewRequester = bringIntoViewRequester,
        )
        mochi.SettingsRow(
            title = title,
            modifier = rowModifier,
            subtitle = subtitle,
            value = value,
            leading = leading,
            trailing = trailing,
            onClick = onClick,
            enabled = enabled,
            destructive = destructive,
            chevron = chevron,
            leadingTile = leadingTile,
            leadingSize = leadingSize,
            toggleableState = toggleableState,
        )
        bottom?.let { bottomContent ->
            mochi.SettingsRowBottom(inset = 16.dp) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    bottomContent()
                }
            }
        }
    } else {
        val descriptionSlot: (@Composable () -> Unit)? = if (subtitle != null) {
            { Text(subtitle.orEmpty()) }
        } else {
            null
        }
        SettingItem(
            modifier = modifier,
            title = { Text(title) },
            description = descriptionSlot,
            icon = leading,
            onClick = onClick,
            enabled = enabled,
            value = value,
            endAction = trailing,
            bottomAction = bottom,
            rowKind = when {
                destructive -> SettingRowKind.Destructive
                chevron || onClick != null -> SettingRowKind.Navigation
                else -> SettingRowKind.Plain
            },
            settingKey = settingKey,
            highlightedKey = highlightedKey,
            onPositioned = onPositioned,
            bringIntoViewRequester = bringIntoViewRequester,
        )
    }
}

@Composable
fun MochiSettingsSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    settingKey: String? = null,
    highlightedKey: String = "",
    onPositioned: ((Int) -> Unit)? = null,
    bringIntoViewRequester: BringIntoViewRequester? = null,
) {
    val mochi = LocalMochiWidgets.current
    if (mochi != null) {
        val rowModifier = modifier.highlightSetting(
            settingKey = settingKey,
            highlightedKey = highlightedKey,
            onPositioned = onPositioned,
            bringIntoViewRequester = bringIntoViewRequester,
        )
        mochi.SettingsRow(
            title = title,
            modifier = rowModifier,
            subtitle = subtitle,
            value = null,
            leading = leading,
            trailing = {
                AppSwitch(
                    checked = checked,
                    onCheckedChange = null,
                    enabled = enabled,
                )
            },
            onClick = { if (enabled) onCheckedChange(!checked) },
            enabled = enabled,
            destructive = false,
            chevron = false,
            leadingTile = false,
            leadingSize = 28.dp,
            toggleableState = ToggleableState(checked),
        )
    } else {
        val descriptionSlot: (@Composable () -> Unit)? = if (subtitle != null) {
            { Text(subtitle.orEmpty()) }
        } else {
            null
        }
        SettingItemWithSwitch(
            modifier = modifier,
            title = { Text(title) },
            description = descriptionSlot,
            icon = leading,
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            settingKey = settingKey,
            highlightedKey = highlightedKey,
            onPositioned = onPositioned,
            bringIntoViewRequester = bringIntoViewRequester,
        )
    }
}
