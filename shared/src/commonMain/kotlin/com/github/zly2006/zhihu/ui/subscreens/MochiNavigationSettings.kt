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

package com.github.zly2006.zhihu.ui.subscreens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import com.github.zly2006.zhihu.navigation.Account
import com.github.zly2006.zhihu.navigation.Daily
import com.github.zly2006.zhihu.navigation.Follow
import com.github.zly2006.zhihu.navigation.Home
import com.github.zly2006.zhihu.navigation.HotList
import com.github.zly2006.zhihu.navigation.LocalNavigator
import com.github.zly2006.zhihu.navigation.MyCollections
import com.github.zly2006.zhihu.navigation.OnlineHistory
import com.github.zly2006.zhihu.platform.SettingsStore
import com.github.zly2006.zhihu.platform.platformBottomBarItemLimit
import com.github.zly2006.zhihu.platform.rememberSettingsStore
import com.github.zly2006.zhihu.platform.rememberUserMessageSink
import com.github.zly2006.zhihu.ui.HIDE_BOTTOM_NAVIGATION_BAR_PREFERENCE_KEY
import com.github.zly2006.zhihu.ui.LocalZhihuMainPreferencesReload
import com.github.zly2006.zhihu.ui.SHOW_CREATE_FAB_PREFERENCE_KEY
import com.github.zly2006.zhihu.ui.SHOW_REFRESH_FAB_PREFERENCE_KEY
import com.github.zly2006.zhihu.ui.components.AppCheckbox
import com.github.zly2006.zhihu.ui.components.AppIconButton
import com.github.zly2006.zhihu.ui.components.AppLargeTopAppBar
import com.github.zly2006.zhihu.ui.components.AppScaffold
import com.github.zly2006.zhihu.ui.components.MochiSettingsRow
import com.github.zly2006.zhihu.ui.components.MochiSettingsSection
import com.github.zly2006.zhihu.ui.components.MochiSettingsSwitchRow
import com.github.zly2006.zhihu.ui.components.MochiLazyCompactTitlePage
import com.github.zly2006.zhihu.ui.components.pageTurnViewportWithGuide
import com.github.zly2006.zhihu.ui.components.rememberPageTurnTarget
import com.github.zly2006.zhihu.ui.rememberObservedSetting

internal const val ACCOUNT_SETTINGS_SHOW_CREATE_FAB_TAG = "accountSettings.showCreateFab"
internal const val ACCOUNT_SETTINGS_SHOW_REFRESH_FAB_TAG = "accountSettings.showRefreshFab"
internal const val ACCOUNT_SETTINGS_HIDE_BOTTOM_NAV_TAG = "accountSettings.hideBottomNavigationBar"
internal const val ACCOUNT_SETTINGS_START_DESTINATION_TAG = "accountSettings.startDestination"

private val bottomBarRowHeight = 64.dp
private val bottomBarRowSpacing = 4.dp

private data class BottomBarSettingsState(
    val orderedKeys: List<String>,
    val startDestinationKey: String,
)

private fun resolveBottomBarState(
    accountEntryAtTop: Boolean,
    currentOrderKeys: List<String>,
    startDestinationKey: String,
): BottomBarSettingsState {
    val normalizedSet = normalizeBottomBarSelection(
        currentOrderKeys,
        accountEntryAtTop,
        enforceMinimumSelection = true,
        maximumSelection = platformBottomBarItemLimit,
    )
    val normalizedOrder = normalizeBottomBarItemOrder(currentOrderKeys, normalizedSet)
    return BottomBarSettingsState(
        orderedKeys = normalizedOrder,
        startDestinationKey = resolveValidStartDestinationKey(startDestinationKey, normalizedOrder),
    )
}

private fun readBottomBarSettingsState(
    settings: SettingsStore,
    accountEntryAtTop: Boolean,
): BottomBarSettingsState {
    val selectedSet = normalizeBottomBarSelection(
        settings.getStringSet(
            BOTTOM_BAR_ITEMS_PREFERENCE_KEY,
            defaultBottomBarSelectionKeys(accountEntryAtTop, platformBottomBarItemLimit),
        ),
        accountEntryAtTop,
        enforceMinimumSelection = true,
        maximumSelection = platformBottomBarItemLimit,
    )
    val currentOrderKeys = bottomBarItemOrderFromPreference(
        settings.getStringOrNull(BOTTOM_BAR_ITEM_ORDER_PREFERENCE_KEY),
        selectedSet,
    )
    return resolveBottomBarState(
        accountEntryAtTop,
        currentOrderKeys,
        settings.getString(START_DESTINATION_PREFERENCE_KEY, Home.name),
    )
}

private fun writeBottomBarSettingsState(
    settings: SettingsStore,
    state: BottomBarSettingsState,
) {
    settings.putStringSet(BOTTOM_BAR_ITEMS_PREFERENCE_KEY, state.orderedKeys.toSet())
    settings.putString(
        BOTTOM_BAR_ITEM_ORDER_PREFERENCE_KEY,
        bottomBarItemOrderPreferenceValue(state.orderedKeys),
    )
    settings.putString(START_DESTINATION_PREFERENCE_KEY, state.startDestinationKey)
}

private fun persistBottomBarSettings(
    settings: SettingsStore,
    accountEntryAtTop: Boolean,
    currentOrderKeys: List<String>,
    startDestinationKey: String,
): BottomBarSettingsState {
    val next = resolveBottomBarState(accountEntryAtTop, currentOrderKeys, startDestinationKey)
    writeBottomBarSettingsState(settings, next)
    return next
}

/**
 * 首页显示相关开关。账号页快捷入口和“首页与导航”详情页共用同一份状态。
 */
@Composable
private fun HomeDisplaySwitches() {
    val settings = rememberSettingsStore()
    val userMessages = rememberUserMessageSink()
    val reloadMainPreferences = LocalZhihuMainPreferencesReload.current
    val showCreateFab = rememberObservedSetting(settings, SHOW_CREATE_FAB_PREFERENCE_KEY) {
        getBoolean(SHOW_CREATE_FAB_PREFERENCE_KEY, true)
    }
    val showRefreshFab = rememberObservedSetting(settings, SHOW_REFRESH_FAB_PREFERENCE_KEY) {
        getBoolean(SHOW_REFRESH_FAB_PREFERENCE_KEY, true)
    }
    val hideBottomNavigationBar = rememberObservedSetting(settings, HIDE_BOTTOM_NAVIGATION_BAR_PREFERENCE_KEY) {
        getBoolean(HIDE_BOTTOM_NAVIGATION_BAR_PREFERENCE_KEY, false)
    }

    MochiSettingsSwitchRow(
        modifier = Modifier.testTag(ACCOUNT_SETTINGS_SHOW_CREATE_FAB_TAG),
        title = "显示首页创作加号",
        subtitle = "关闭后首页右下角的创作按钮和菜单不显示。",
        checked = showCreateFab.value,
        onCheckedChange = {
            showCreateFab.value = it
            settings.putBoolean(SHOW_CREATE_FAB_PREFERENCE_KEY, it)
        },
    )
    MochiSettingsSwitchRow(
        modifier = Modifier.testTag(ACCOUNT_SETTINGS_SHOW_REFRESH_FAB_TAG),
        title = "显示首页刷新按钮",
        subtitle = "关闭后首页、关注、热榜和搜索页的可拖动刷新按钮都不显示。",
        checked = showRefreshFab.value,
        onCheckedChange = {
            showRefreshFab.value = it
            settings.putBoolean(SHOW_REFRESH_FAB_PREFERENCE_KEY, it)
        },
    )
    MochiSettingsSwitchRow(
        modifier = Modifier.testTag(ACCOUNT_SETTINGS_HIDE_BOTTOM_NAV_TAG),
        title = "隐藏底部导航栏",
        subtitle = "隐藏后底栏消失；可在账号页重新开启，首页顶栏也会出现账号入口。",
        checked = hideBottomNavigationBar.value,
        onCheckedChange = {
            hideBottomNavigationBar.value = it
            settings.putBoolean(HIDE_BOTTOM_NAVIGATION_BAR_PREFERENCE_KEY, it)
            if (it) userMessages.showShortMessage("底栏已隐藏；首页顶栏会显示账号入口")
            reloadMainPreferences()
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavigationSettingsScreen() {
    val settings = rememberSettingsStore()
    val userMessages = rememberUserMessageSink()
    val navigator = LocalNavigator.current
    val reloadMainPreferences = LocalZhihuMainPreferencesReload.current
    val initialState = remember(settings) {
        readBottomBarSettingsState(settings, accountEntryAtTop = false)
    }
    var selectedBottomBarItemKeys by remember(initialState) { mutableStateOf(initialState.orderedKeys) }
    var startDestinationKey by remember(initialState) { mutableStateOf(initialState.startDestinationKey) }

    val allBottomBarItems = listOf(
        Home.name to "主页",
        Follow.name to "关注",
        HotList.name to "热榜",
        Daily.name to "日报",
        OnlineHistory.name to "历史",
        MyCollections.name to "收藏夹",
        Account.name to "账号设置",
    )
    val bottomBarItemLabels = allBottomBarItems.toMap()
    val listState = rememberLazyListState()
    val pageTurnTarget = rememberPageTurnTarget(listState, enabled = true)

    fun persist(currentOrderKeys: List<String>) {
        val next = persistBottomBarSettings(
            settings,
            false,
            currentOrderKeys,
            startDestinationKey,
        )
        selectedBottomBarItemKeys = next.orderedKeys
        startDestinationKey = next.startDestinationKey
        reloadMainPreferences()
    }

    fun moveBottomBarItem(key: String, offset: Int) {
        val currentOrderKeys = selectedBottomBarItemKeys
        val fromIndex = currentOrderKeys.indexOf(key)
        val toIndex = fromIndex + offset
        if (fromIndex < 0 || toIndex !in currentOrderKeys.indices) return
        val reorderedKeys = currentOrderKeys.toMutableList()
        reorderedKeys.removeAt(fromIndex)
        reorderedKeys.add(toIndex, key)
        persist(reorderedKeys)
    }

    MochiLazyCompactTitlePage(
        title = "首页与导航",
        onBack = navigator.onNavigateBack,
        listState = listState,
        modifier = Modifier
            .fillMaxSize()
            .pageTurnViewportWithGuide(pageTurnTarget),
    ) {
            val accountRequiredInBottom = true
            val selectedBottomBarItemKeySet = selectedBottomBarItemKeys.toSet()
            val startDestinationItems = selectedBottomBarItemKeys.mapNotNull { key ->
                bottomBarItemLabels[key]?.let { label -> key to label }
            }
            val orderedSettingItems = (
                selectedBottomBarItemKeys.mapNotNull { key ->
                    bottomBarItemLabels[key]?.let { label -> key to label }
                } + allBottomBarItems.filter { it.first !in selectedBottomBarItemKeySet }
                )

            val bottomBarSelectionHint = "最少保留 2 项，其中必须包含账号设置和至少一个其他页面；可用箭头调整显示和滑动顺序。"

            item {
                MochiSettingsSection(header = "首页显示") {
                    HomeDisplaySwitches()
                }
            }

            item {
            MochiSettingsSection(
                header = "启动页面",
                footer = "仅可选择已在底部导航栏中显示的页面；修改后重启生效。",
            ) {
                startDestinationItems.forEach { (key, label) ->
                    MochiSettingsRow(
                        title = label,
                        modifier = Modifier.testTag("$ACCOUNT_SETTINGS_START_DESTINATION_TAG.$key"),
                        trailing = {
                            if (startDestinationKey == key) {
                                Icon(Icons.Default.Check, contentDescription = "已选择")
                            }
                        },
                        onClick = {
                            startDestinationKey = key
                            settings.putString(START_DESTINATION_PREFERENCE_KEY, key)
                            reloadMainPreferences()
                            userMessages.showShortMessage("已设置启动页：$label，重启后生效")
                        },
                    )
                }
            }
            }

            item {
            MochiSettingsSection(
                header = "底部栏项目",
                footer = bottomBarSelectionHint,
            ) {
                orderedSettingItems.forEach { (key, label) ->
                    val isChecked = selectedBottomBarItemKeys.contains(key)
                    val selectedIndex = selectedBottomBarItemKeys.indexOf(key)
                    val candidateOrderKeys = if (isChecked) {
                        selectedBottomBarItemKeys.filter { it != key }
                    } else {
                        selectedBottomBarItemKeys + key
                    }
                    val isEnabled = key != Account.name || !accountRequiredInBottom
                    MochiSettingsRow(
                        title = label,
                        modifier = Modifier.testTag("accountSettings:bottomBar:item:$key"),
                        leading = {
                            AppCheckbox(
                                checked = isChecked,
                                onCheckedChange = null,
                                enabled = isEnabled,
                            )
                        },
                        trailing = {
                            if (isChecked) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AppIconButton(
                                        onClick = { moveBottomBarItem(key, -1) },
                                        enabled = selectedIndex > 0,
                                        modifier = Modifier.testTag("accountSettings:bottomBar:moveUp:$key"),
                                    ) {
                                        Icon(Icons.Filled.KeyboardArrowUp, contentDescription = "上移$label")
                                    }
                                    AppIconButton(
                                        onClick = { moveBottomBarItem(key, 1) },
                                        enabled = selectedIndex in 0 until selectedBottomBarItemKeys.lastIndex,
                                        modifier = Modifier.testTag("accountSettings:bottomBar:moveDown:$key"),
                                    ) {
                                        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = "下移$label")
                                    }
                                }
                            }
                        },
                        onClick = {
                            when {
                                isChecked && selectedBottomBarItemKeys.size <= 2 -> {
                                    userMessages.showShortMessage("至少保留2项")
                                }

                                !isChecked -> {
                                    platformBottomBarItemLimit
                                        ?.takeIf { selectedBottomBarItemKeys.size >= it }
                                        ?.let { maximum ->
                                            userMessages.showShortMessage("最多选择${maximum}项")
                                        }
                                        ?: persist(candidateOrderKeys)
                                }

                                else -> persist(candidateOrderKeys)
                            }
                        },
                        enabled = isEnabled,
                        leadingSize = 24.dp,
                        toggleableState = ToggleableState(isChecked),
                    )
                }
            }
            }

            item {
            MochiSettingsSection(header = "行为") {
                val collectionDirectBrowse = rememberObservedSetting(settings, COLLECTION_DIRECT_BROWSE_PREFERENCE_KEY) {
                    getBoolean(COLLECTION_DIRECT_BROWSE_PREFERENCE_KEY, false)
                }
                MochiSettingsSwitchRow(
                    modifier = Modifier.testTag("accountSettings.collectionDirectBrowse"),
                    title = "收藏直达浏览（测试）",
                    subtitle = "测试功能，请谨慎开启，可能存在问题。开启后支持收藏夹直览、顺序模式与随机模式，欢迎提交 Issue。",
                    checked = collectionDirectBrowse.value,
                    onCheckedChange = {
                        collectionDirectBrowse.value = it
                        settings.putBoolean(COLLECTION_DIRECT_BROWSE_PREFERENCE_KEY, it)
                        reloadMainPreferences()
                    },
                )

                val tapToRefresh = rememberObservedSetting(settings, "bottomBarTapScrollToTop") {
                    getBoolean("bottomBarTapScrollToTop", true)
                }
                MochiSettingsSwitchRow(
                    title = "点击底部导航栏回到顶部/刷新",
                    subtitle = "点击底部导航栏当前页面按钮回到顶部，已在顶部时则刷新页面。双击可直接刷新。",
                    checked = tapToRefresh.value,
                    onCheckedChange = {
                        tapToRefresh.value = it
                        settings.putBoolean("bottomBarTapScrollToTop", it)
                        reloadMainPreferences()
                    },
                )

                val autoHideBottom = rememberObservedSetting(settings, "autoHideBottomBar") {
                    getBoolean("autoHideBottomBar", false)
                }
                MochiSettingsSwitchRow(
                    title = "滚动时自动隐藏底部导航栏",
                    subtitle = "上划时隐藏底部导航栏，下划时重新显示。",
                    checked = autoHideBottom.value,
                    onCheckedChange = {
                        autoHideBottom.value = it
                        settings.putBoolean("autoHideBottomBar", it)
                        reloadMainPreferences()
                    },
                )
            }
            }
    }
}
