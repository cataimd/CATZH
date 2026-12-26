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

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.github.zly2006.zhihu.markdown.TiqianBrandTitle
import com.github.zly2006.zhihu.markdown.isTiqianMarkdownRendererAvailable
import com.github.zly2006.zhihu.navigation.Account
import com.github.zly2006.zhihu.navigation.Daily
import com.github.zly2006.zhihu.navigation.Follow
import com.github.zly2006.zhihu.navigation.Home
import com.github.zly2006.zhihu.navigation.HotList
import com.github.zly2006.zhihu.navigation.LocalNavigator
import com.github.zly2006.zhihu.navigation.MyCollections
import com.github.zly2006.zhihu.navigation.OnlineHistory
import com.github.zly2006.zhihu.navigation.TopLevelDestination
import com.github.zly2006.zhihu.platform.isAnswerSwipeSupported
import com.github.zly2006.zhihu.platform.isPageTurnSupported
import com.github.zly2006.zhihu.platform.platformBottomBarItemLimit
import com.github.zly2006.zhihu.platform.rememberSettingsStore
import com.github.zly2006.zhihu.platform.rememberUserMessageSink
import com.github.zly2006.zhihu.theme.DEFAULT_MOCHI_REALTIME_GLASS
import com.github.zly2006.zhihu.theme.MOCHI_REALTIME_GLASS_PREFERENCE_KEY
import com.github.zly2006.zhihu.theme.ThemeManager
import com.github.zly2006.zhihu.theme.ThemeMode
import com.github.zly2006.zhihu.theme.TopBarStyle
import com.github.zly2006.zhihu.theme.TOP_BAR_STYLE_PREFERENCE_KEY
import com.github.zly2006.zhihu.theme.UI_STYLE_PREFERENCE_KEY
import com.github.zly2006.zhihu.theme.UiStyle
import com.github.zly2006.zhihu.theme.ALWAYS_WHITE_BACKGROUND_PREFERENCE_KEY
import com.github.zly2006.zhihu.theme.isGrayscaleColor
import com.github.zly2006.zhihu.ui.ANSWER_DOUBLE_TAP_ACTION_PREFERENCE_KEY
import com.github.zly2006.zhihu.ui.ARTICLE_BOTTOM_BAR_DOCKED_PREFERENCE_KEY
import com.github.zly2006.zhihu.ui.AnswerDoubleTapAction
import com.github.zly2006.zhihu.ui.BOTTOM_ACCOUNT_AVATAR_PREFERENCE_KEY
import com.github.zly2006.zhihu.ui.COMMENT_STYLE_COMPACT
import com.github.zly2006.zhihu.ui.COMMENT_STYLE_DEFAULT
import com.github.zly2006.zhihu.ui.COMMENT_STYLE_PREFERENCE_KEY
import com.github.zly2006.zhihu.ui.CONTINUOUS_ANSWERS_PREFERENCE_KEY
import com.github.zly2006.zhihu.ui.LINE_SEPARATED_LIST_PREFERENCE_KEY
import com.github.zly2006.zhihu.ui.READ_TITLE_GRAY_PREFERENCE_KEY
import com.github.zly2006.zhihu.ui.components.ANSWER_SWITCH_SENSITIVITY_PREFERENCE_KEY
import com.github.zly2006.zhihu.ui.components.AppCheckbox
import com.github.zly2006.zhihu.ui.components.AppDropdownMenuItem
import com.github.zly2006.zhihu.ui.components.AppExposedDropdownMenu
import com.github.zly2006.zhihu.ui.components.AppIconButton
import com.github.zly2006.zhihu.ui.components.AppLargeTopAppBar
import com.github.zly2006.zhihu.ui.components.AppOutlinedButton
import com.github.zly2006.zhihu.ui.components.AppOutlinedTextField
import com.github.zly2006.zhihu.ui.components.AppScaffold
import com.github.zly2006.zhihu.ui.components.AppSlider
import com.github.zly2006.zhihu.ui.components.ColorPickerDialog
import com.github.zly2006.zhihu.ui.components.DEFAULT_ANSWER_SWITCH_SENSITIVITY
import com.github.zly2006.zhihu.ui.components.DISABLE_BOTTOM_SHEET_ROUNDED_CORNERS_PREFERENCE_KEY
import com.github.zly2006.zhihu.ui.components.MAX_ANSWER_SWITCH_SENSITIVITY
import com.github.zly2006.zhihu.ui.components.MIN_ANSWER_SWITCH_SENSITIVITY
import com.github.zly2006.zhihu.ui.components.MochiSettingsRow
import com.github.zly2006.zhihu.ui.components.MochiSettingsSection
import com.github.zly2006.zhihu.ui.components.MochiSettingsSwitchRow
import com.github.zly2006.zhihu.ui.components.MochiLazyCompactTitlePage
import com.github.zly2006.zhihu.ui.components.MochiSegmentedOptions
import com.github.zly2006.zhihu.ui.components.normalizedAnswerSwitchSensitivity
import com.github.zly2006.zhihu.ui.components.pageTurnViewportWithGuide
import com.github.zly2006.zhihu.ui.components.rememberPageTurnTarget
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

const val ARTICLE_TIQIAN_MARKDOWN_KEY = "article_tiqian_markdown"
const val PREF_FONT_SIZE = "contentFontSize"
const val PREF_LINE_HEIGHT = "contentLineHeight"
const val PREF_BLOCK_SPACING = "contentBlockSpacing"
const val PREF_FAB_OPACITY = "fabOpacity"
const val DEFAULT_FAB_OPACITY = 100
const val PREF_PAGE_TURN_PERCENT = "pageTurnPercent"
const val DEFAULT_PAGE_TURN_PERCENT = 90
const val PREF_PAGE_TURN_SWITCH_ANSWER = "pageTurnSwitchAnswer"
const val DEFAULT_PAGE_TURN_SWITCH_ANSWER = true
const val PREF_SHOW_PAGE_TURN_FAB = "showPageTurnFab"
const val PREF_SHOW_PAGE_TURN_GUIDE = "showPageTurnGuide"
const val DEFAULT_SHOW_PAGE_TURN_GUIDE = false
const val PREF_SHOW_CONTENT_END_MARKER = "showContentEndMarker"
const val DEFAULT_SHOW_CONTENT_END_MARKER = false
const val PREF_VOLUME_KEY_PAGE_TURN = "volumeKeyPageTurn"
const val APPEARANCE_SETTINGS_SCROLL_TAG = "appearanceSettings.scroll"
const val APPEARANCE_SETTINGS_START_DESTINATION_TAG = "appearanceSettings.startDestination"
const val APPEARANCE_SETTINGS_ANSWER_DOUBLE_TAP_TAG = "appearanceSettings.answerDoubleTap"
const val APPEARANCE_SETTINGS_ANSWER_SWITCH_SENSITIVITY_TAG = "appearanceSettings.answerSwitchSensitivity"
const val APPEARANCE_SETTINGS_TIQIAN_MARKDOWN_TAG = "appearanceSettings.tiqianMarkdown"
const val APPEARANCE_SETTINGS_WEBVIEW_FONT_TAG = "appearanceSettings.webViewFont"
const val APPEARANCE_SETTINGS_WEBVIEW_OPTIONS_TAG = "appearanceSettings.webViewOptions"
const val APPEARANCE_SETTINGS_BOTTOM_BAR_SECTION_KEY = "appearanceSettings.bottomBarSection"
const val APPEARANCE_SETTINGS_COLLECTION_DIRECT_BROWSE_TAG = "appearanceSettings.collectionDirectBrowse"
const val APPEARANCE_SETTINGS_DISABLE_BOTTOM_SHEET_ROUNDED_CORNERS_TAG = "appearanceSettings.disableBottomSheetRoundedCorners"
const val APPEARANCE_SETTINGS_COMMENT_STYLE_TAG = "appearanceSettings.commentStyle"
const val APPEARANCE_SETTINGS_LANDSCAPE_LIST_DETAIL_TAG = "appearanceSettings.landscapeListDetail"
const val APPEARANCE_SETTINGS_UI_STYLE_TAG = "appearanceSettings.uiStyle"
const val APPEARANCE_SETTINGS_TOP_BAR_STYLE_TAG = "appearanceSettings.topBarStyle"
const val APPEARANCE_SETTINGS_MOCHI_REALTIME_GLASS_TAG = "appearanceSettings.mochiRealtimeGlass"
const val APPEARANCE_SETTINGS_PALETTE_MONOCHROME_TAG = "appearanceSettings.palette.monochrome"
const val APPEARANCE_SETTINGS_PALETTE_SYSTEM_TAG = "appearanceSettings.palette.system"
const val APPEARANCE_SETTINGS_PALETTE_CUSTOM_TAG = "appearanceSettings.palette.custom"

const val START_DESTINATION_PREFERENCE_KEY = "startDestination"
const val BOTTOM_BAR_ITEMS_PREFERENCE_KEY = "bottom_bar_items"
const val BOTTOM_BAR_ITEM_ORDER_PREFERENCE_KEY = "bottom_bar_item_order"
const val COLLECTION_DIRECT_BROWSE_PREFERENCE_KEY = "collectionDirectBrowse"
const val LANDSCAPE_LIST_DETAIL_PREFERENCE_KEY = "landscapeListDetail"
internal const val BOTTOM_BAR_ITEM_ORDER_SEPARATOR = ","
internal val contentFontSizeLevels = (50..120 step 5).toList() + (130..200 step 10).toList()
private fun nearestContentFontSize(value: Float): Int {
    val desired = value.roundToInt()
    return contentFontSizeLevels.minByOrNull { abs(it - desired) } ?: desired
}
private val bottomBarSettingItemHeight = 64.dp
private val bottomBarSettingItemSpacing = 4.dp

private val topLevelDestinationsInOrder: List<Pair<String, TopLevelDestination>> = listOf(
    Home.name to Home,
    Follow.name to Follow,
    HotList.name to HotList,
    Daily.name to Daily,
    OnlineHistory.name to OnlineHistory,
    MyCollections.name to MyCollections,
    Account.name to Account,
)

internal fun navDestinationFromName(name: String): TopLevelDestination = topLevelDestinationsInOrder
    .firstOrNull { it.first == name }
    ?.second
    ?: Home

internal fun resolveValidStartDestinationKey(
    preferredKey: String?,
    availableKeysInOrder: List<String>,
): String = when {
    !preferredKey.isNullOrEmpty() && preferredKey in availableKeysInOrder -> preferredKey
    availableKeysInOrder.isNotEmpty() -> availableKeysInOrder.first()
    else -> Home.name
}

/**
 * 默认优先保留当前 catzh 截图的底栏组合（主页、关注、热榜、日报、账号设置）。
 * 账号入口可以移到首页顶部后，账号设置才允许从底栏移除。
 */
internal fun defaultBottomBarSelectionKeys(
    accountEntryAtTop: Boolean,
    maximumSelection: Int? = 5,
): Set<String> = if (maximumSelection == null) {
    if (accountEntryAtTop) {
        linkedSetOf(
            Home.name,
            Follow.name,
            HotList.name,
            Daily.name,
            OnlineHistory.name,
            MyCollections.name,
        )
    } else {
        linkedSetOf(
            Home.name,
            Follow.name,
            HotList.name,
            Daily.name,
            OnlineHistory.name,
            MyCollections.name,
            Account.name,
        )
    }
} else if (accountEntryAtTop) {
    linkedSetOf(Home.name, Follow.name, HotList.name, Daily.name)
} else {
    linkedSetOf(Home.name, Follow.name, HotList.name, Daily.name, Account.name)
}

internal fun normalizeBottomBarSelection(
    selectedKeys: Collection<String>,
    accountEntryAtTop: Boolean,
    enforceMinimumSelection: Boolean = false,
    maximumSelection: Int? = 5,
): Set<String> {
    val allowedKeys = topLevelDestinationsInOrder.map { it.first }.toSet()
    val normalized = selectedKeys
        .filterTo(linkedSetOf()) { it in allowedKeys }
        .ifEmpty { defaultBottomBarSelectionKeys(accountEntryAtTop, maximumSelection).toMutableSet() }

    // 账号入口在首页顶部且首页仍在底栏时，账号设置项才可以被移除。
    if (accountEntryAtTop && Home.name in normalized) {
        normalized.remove(Account.name)
    } else {
        normalized.add(Account.name)
    }

    while (maximumSelection != null && normalized.size > maximumSelection) {
        val removableKey = listOf(
            HotList.name,
            MyCollections.name,
            OnlineHistory.name,
            Daily.name,
            Follow.name,
            Home.name,
        ).firstOrNull { it in normalized } ?: break
        normalized.remove(removableKey)
    }

    if (enforceMinimumSelection) {
        val fillOrder = if (accountEntryAtTop && Home.name in normalized) {
            listOf(Follow.name, Daily.name, HotList.name, OnlineHistory.name, MyCollections.name)
        } else if (accountEntryAtTop) {
            listOf(Follow.name, Daily.name, HotList.name, OnlineHistory.name, Home.name, MyCollections.name)
        } else {
            listOf(
                Home.name,
                Follow.name,
                Daily.name,
                HotList.name,
                OnlineHistory.name,
                MyCollections.name,
                Account.name,
            )
        }
        fillOrder.forEach { key ->
            if (normalized.size < 2) {
                normalized.add(key)
            }
        }
    }

    return normalized
}

internal fun normalizeBottomBarItemOrder(
    preferredOrderKeys: List<String>,
    selectedKeys: Set<String>,
): List<String> {
    val allowedKeys = topLevelDestinationsInOrder.map { it.first }.toSet()
    val orderedKeys = mutableListOf<String>()
    preferredOrderKeys.forEach { key ->
        if (key in allowedKeys && key in selectedKeys && key !in orderedKeys) {
            orderedKeys.add(key)
        }
    }
    topLevelDestinationsInOrder.forEach { (key, _) ->
        if (key in selectedKeys && key !in orderedKeys) {
            orderedKeys.add(key)
        }
    }
    return orderedKeys
}

internal fun bottomBarItemOrderPreferenceValue(keys: List<String>): String =
    keys.joinToString(BOTTOM_BAR_ITEM_ORDER_SEPARATOR)

internal fun bottomBarItemOrderFromPreference(
    preferenceValue: String?,
    selectedKeys: Set<String>,
): List<String> = normalizeBottomBarItemOrder(
    preferenceValue
        .orEmpty()
        .split(BOTTOM_BAR_ITEM_ORDER_SEPARATOR)
        .map { it.trim() }
        .filter { it.isNotEmpty() },
    selectedKeys,
)

/** 外观页顶部分栏。 */
private enum class AppearanceCategory(val label: String) {
    Theme("主题"),
    Interface("界面"),
    Reading("阅读"),
}

private fun appearanceCategoryForSetting(settingKey: String): AppearanceCategory = when (settingKey) {
    ALWAYS_WHITE_BACKGROUND_PREFERENCE_KEY -> AppearanceCategory.Theme

    TOP_BAR_STYLE_PREFERENCE_KEY,
    MOCHI_REALTIME_GLASS_PREFERENCE_KEY,
    COMMENT_STYLE_PREFERENCE_KEY,
    PREF_FAB_OPACITY,
    READ_TITLE_GRAY_PREFERENCE_KEY,
    BOTTOM_ACCOUNT_AVATAR_PREFERENCE_KEY,
    LINE_SEPARATED_LIST_PREFERENCE_KEY,
    ARTICLE_BOTTOM_BAR_DOCKED_PREFERENCE_KEY,
    -> AppearanceCategory.Interface

    PREF_VOLUME_KEY_PAGE_TURN,
    PREF_PAGE_TURN_SWITCH_ANSWER,
    PREF_SHOW_PAGE_TURN_FAB,
    PREF_PAGE_TURN_PERCENT,
    PREF_SHOW_PAGE_TURN_GUIDE,
    PREF_SHOW_CONTENT_END_MARKER,
    CONTINUOUS_ANSWERS_PREFERENCE_KEY,
    PREF_FONT_SIZE,
    PREF_LINE_HEIGHT,
    PREF_BLOCK_SPACING,
    -> AppearanceCategory.Reading

    else -> AppearanceCategory.Theme
}

/**
 * 外观设置页。
 *
 * 按“主题 / 界面 / 阅读”分栏：主题放配色与背景，界面放顶栏、列表、账号和文章操作栏，
 * 阅读放正文排版、翻页与回答阅读。
 * 这样每栏只显示同一种用途的设置，避免把十余项开关平铺在一页；`setting` 深链会自动选到对应栏。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceSettingsScreen(
    setting: String?,
    onExit: () -> Unit,
) {
    val settingKey = setting.orEmpty()
    val settings = rememberSettingsStore()
    val userMessages = rememberUserMessageSink()
    val navigator = LocalNavigator.current
    val listState = rememberLazyListState()
    val pageTurnTarget = rememberPageTurnTarget(listState, enabled = true)
    val bringIntoViewRequesters = remember { mutableStateMapOf<String, BringIntoViewRequester>() }
    var scrolledSetting by remember { mutableStateOf<String?>(null) }
    var showColorPicker by remember { mutableStateOf(false) }
    var appearanceCategory by rememberSaveable {
        mutableIntStateOf(appearanceCategoryForSetting(settingKey).ordinal)
    }
    val useDynamicColor = ThemeManager.getUseDynamicColor()
    val customColor = ThemeManager.getCustomColor()
    val monochromeSelected = !useDynamicColor && isGrayscaleColor(customColor)
    val customColorHex = "#" + customColor.toArgb().toUInt().toString(16).padStart(8, '0').takeLast(6).uppercase()

    fun selectMonochromePalette() {
        ThemeManager.setUseDynamicColor(false)
        ThemeManager.setCustomColor(Color.Black)
        ThemeManager.setBackgroundColor(Color.White, isDark = false)
        ThemeManager.setBackgroundColor(Color.Black, isDark = true)
        settings.putBoolean("useDynamicColor", false)
        settings.putInt("customThemeColor", Color.Black.toArgb())
        settings.putInt("backgroundColorLight", Color.White.toArgb())
        settings.putInt("backgroundColorDark", Color.Black.toArgb())
        userMessages.showShortMessage("配色：黑白")
    }

    fun selectSystemPalette() {
        ThemeManager.setUseDynamicColor(true)
        settings.putBoolean("useDynamicColor", true)
        userMessages.showShortMessage("配色：跟随系统")
    }

    fun requesterFor(key: String): BringIntoViewRequester =
        bringIntoViewRequesters.getOrPut(key) { BringIntoViewRequester() }

    DisposableEffect(Unit) {
        onDispose {
            onExit()
        }
    }

    LaunchedEffect(settingKey, bringIntoViewRequesters[settingKey]) {
        if (settingKey.isNotEmpty() && scrolledSetting != settingKey) {
            bringIntoViewRequesters[settingKey]?.let { requester ->
                scrolledSetting = settingKey
                delay(200.milliseconds)
                requester.bringIntoView()
            }
        }
    }

    MochiLazyCompactTitlePage(
        title = "外观",
        onBack = navigator.onNavigateBack,
        listState = listState,
        modifier = Modifier
            .fillMaxSize()
            .pageTurnViewportWithGuide(pageTurnTarget)
            .testTag(APPEARANCE_SETTINGS_SCROLL_TAG),
    ) {
        item {
            MochiSegmentedOptions(
                labels = AppearanceCategory.entries.map { it.label },
                selectedIndex = appearanceCategory,
                onSelect = { appearanceCategory = it },
            )
        }

        if (appearanceCategory == AppearanceCategory.Theme.ordinal) {
            item {
                MochiSettingsSection(
                    header = "配色",
                footer = "默认黑白。跟随系统会使用系统壁纸颜色；也可以自选主题颜色。",
            ) {
                MochiSettingsRow(
                    title = "黑白",
                    subtitle = "默认。白底黑字；关闭常白底后，系统深色模式才会显示黑底白字。",
                    modifier = Modifier.testTag(APPEARANCE_SETTINGS_PALETTE_MONOCHROME_TAG),
                    trailing = {
                        if (monochromeSelected) {
                            Icon(Icons.Default.Check, contentDescription = "已选择")
                        }
                    },
                    onClick = { selectMonochromePalette() },
                )
                MochiSettingsRow(
                    title = "跟随系统",
                    subtitle = "使用系统壁纸的主色。",
                    modifier = Modifier.testTag(APPEARANCE_SETTINGS_PALETTE_SYSTEM_TAG),
                    trailing = {
                        if (useDynamicColor) {
                            Icon(Icons.Default.Check, contentDescription = "已选择")
                        }
                    },
                    onClick = { selectSystemPalette() },
                )
                MochiSettingsRow(
                    title = "自选颜色",
                    subtitle = if (monochromeSelected || useDynamicColor) "选择主题颜色" else "当前 $customColorHex",
                    modifier = Modifier.testTag(APPEARANCE_SETTINGS_PALETTE_CUSTOM_TAG),
                    trailing = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (!useDynamicColor && !monochromeSelected) {
                                Icon(Icons.Default.Check, contentDescription = "已选择")
                            }
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(customColor)
                                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                            )
                        }
                    },
                    onClick = { showColorPicker = true },
                )
            }
        }
        }

        if (appearanceCategory == AppearanceCategory.Theme.ordinal) {
            item {
                MochiSettingsSection(
                    header = "背景",
                    footer = "开启常白底时，配色和系统深浅只影响界面元素，其它页面、卡片和面板背景保持白色；文章阅读页固定使用知乎柔和灰白底（深色模式除外），不受这里开关影响。关闭常白底后其它页面恢复跟随主题。",
                ) {
                    var alwaysWhiteBackground by remember {
                        mutableStateOf(
                            settings.getBoolean(ALWAYS_WHITE_BACKGROUND_PREFERENCE_KEY, true),
                        )
                    }
                    MochiSettingsSwitchRow(
                        title = "常白底",
                        subtitle = "不管选择什么颜色，背景始终保持白色，只改按钮、图标、链接等界面元素颜色。",
                        checked = alwaysWhiteBackground,
                        settingKey = ALWAYS_WHITE_BACKGROUND_PREFERENCE_KEY,
                        highlightedKey = settingKey,
                        bringIntoViewRequester = requesterFor(ALWAYS_WHITE_BACKGROUND_PREFERENCE_KEY),
                        onCheckedChange = {
                            alwaysWhiteBackground = it
                            settings.putBoolean(ALWAYS_WHITE_BACKGROUND_PREFERENCE_KEY, it)
                            ThemeManager.setAlwaysWhiteBackground(it)
                        },
                    )
                }
            }
        }

        if (appearanceCategory == AppearanceCategory.Interface.ordinal) {
            item {
                MochiSettingsSection(header = "顶栏样式") {
                val currentTopBarStyle = ThemeManager.getTopBarStyle()
                TopBarStyle.entries.forEach { style ->
                    MochiSettingsRow(
                        title = style.displayName,
                        subtitle = when (style) {
                            TopBarStyle.Frosted -> "滚动时顶栏使用均匀模糊。"
                            TopBarStyle.GradientBlur -> "滚动时顶栏使用渐变模糊。"
                            TopBarStyle.SolidFade -> "滚动时顶栏使用实色渐隐。"
                            TopBarStyle.TranslucentFade -> "滚动时顶栏使用半透明渐隐。"
                        },
                        modifier = Modifier.testTag("$APPEARANCE_SETTINGS_TOP_BAR_STYLE_TAG.${style.prefValue}"),
                        trailing = {
                            if (style == currentTopBarStyle) {
                                Icon(Icons.Default.Check, contentDescription = "已选择")
                            }
                        },
                        onClick = {
                            ThemeManager.setTopBarStyle(style)
                            settings.putString(TOP_BAR_STYLE_PREFERENCE_KEY, style.prefValue)
                            userMessages.showShortMessage("顶栏样式：${style.displayName}")
                        },
                    )
                }
            }
        }

        item {
            MochiSettingsSection(
                header = "性能",
                footer = "关闭后停止 Mochi 实时背景录制、滚动边缘模糊和着色器玻璃（毛玻璃/折射均退回纯色），滚动更流畅、更省电；开启可保留液态玻璃效果，但更耗 GPU。默认关闭。",
            ) {
                var mochiRealtimeGlass by remember {
                    mutableStateOf(
                        settings.getBoolean(
                            MOCHI_REALTIME_GLASS_PREFERENCE_KEY,
                            DEFAULT_MOCHI_REALTIME_GLASS,
                        ),
                    )
                }
                MochiSettingsSwitchRow(
                    title = "Mochi 实时玻璃背景",
                    subtitle = "关闭更流畅；停用实时背景录制、滚动边缘模糊和玻璃着色器，顶栏/玻璃按钮退回纯色。默认关闭；开启可恢复毛玻璃/折射。",
                    modifier = Modifier.testTag(APPEARANCE_SETTINGS_MOCHI_REALTIME_GLASS_TAG),
                    checked = mochiRealtimeGlass,
                    settingKey = MOCHI_REALTIME_GLASS_PREFERENCE_KEY,
                    highlightedKey = settingKey,
                    bringIntoViewRequester = requesterFor(MOCHI_REALTIME_GLASS_PREFERENCE_KEY),
                    onCheckedChange = {
                        mochiRealtimeGlass = it
                        settings.putBoolean(MOCHI_REALTIME_GLASS_PREFERENCE_KEY, it)
                    },
                )
            }
        }

        item {
            MochiSettingsSection(
                header = "界面简化",
                footer = "常用简化选项放回外观页，避免把有用设置一起删掉。",
            ) {
                var compactComments by remember {
                    mutableStateOf(
                        settings.getString(COMMENT_STYLE_PREFERENCE_KEY, COMMENT_STYLE_DEFAULT) ==
                            COMMENT_STYLE_COMPACT,
                    )
                }
                MochiSettingsSwitchRow(
                    title = "紧凑评论",
                    subtitle = "减少评论列表间距；关闭后使用默认样式。",
                    modifier = Modifier.testTag(APPEARANCE_SETTINGS_COMMENT_STYLE_TAG),
                    checked = compactComments,
                    settingKey = COMMENT_STYLE_PREFERENCE_KEY,
                    highlightedKey = settingKey,
                    bringIntoViewRequester = requesterFor(COMMENT_STYLE_PREFERENCE_KEY),
                    onCheckedChange = {
                        compactComments = it
                        settings.putString(
                            COMMENT_STYLE_PREFERENCE_KEY,
                            if (it) COMMENT_STYLE_COMPACT else COMMENT_STYLE_DEFAULT,
                        )
                    },
                )

                var fabOpacity by remember {
                    mutableIntStateOf(settings.getInt(PREF_FAB_OPACITY, DEFAULT_FAB_OPACITY).coerceIn(10, 100))
                }
                MochiSettingsRow(
                    title = "悬浮按钮透明度",
                    subtitle = "控制创作、刷新、翻页等悬浮按钮的透明度（$fabOpacity%）。",
                    settingKey = PREF_FAB_OPACITY,
                    highlightedKey = settingKey,
                    bringIntoViewRequester = requesterFor(PREF_FAB_OPACITY),
                    bottom = {
                        AppSlider(
                            value = fabOpacity.toFloat(),
                            onValueChange = {
                                val value = (it / 5).roundToInt() * 5
                                fabOpacity = value
                                settings.putInt(PREF_FAB_OPACITY, value)
                            },
                            valueRange = 10f..100f,
                            steps = 17,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                        )
                    },
                )
            }
        }

        item {
            MochiSettingsSection(header = "列表与账号") {
                var lineSeparatedList by remember {
                    mutableStateOf(settings.getBoolean(LINE_SEPARATED_LIST_PREFERENCE_KEY, false))
                }
                MochiSettingsSwitchRow(
                    title = "线条分隔",
                    subtitle = "信息流、搜索结果等列表改用知乎原版式细线分隔，不再用卡片色块。",
                    checked = lineSeparatedList,
                    settingKey = LINE_SEPARATED_LIST_PREFERENCE_KEY,
                    highlightedKey = settingKey,
                    bringIntoViewRequester = requesterFor(LINE_SEPARATED_LIST_PREFERENCE_KEY),
                    onCheckedChange = {
                        lineSeparatedList = it
                        settings.putBoolean(LINE_SEPARATED_LIST_PREFERENCE_KEY, it)
                    },
                )
                var grayReadTitles by remember {
                    mutableStateOf(settings.getBoolean(READ_TITLE_GRAY_PREFERENCE_KEY, true))
                }
                MochiSettingsSwitchRow(
                    title = "已读标题变灰",
                    subtitle = "打开过的回答、文章、问题在列表中整个标题变灰，像知乎原版。",
                    checked = grayReadTitles,
                    settingKey = READ_TITLE_GRAY_PREFERENCE_KEY,
                    highlightedKey = settingKey,
                    bringIntoViewRequester = requesterFor(READ_TITLE_GRAY_PREFERENCE_KEY),
                    onCheckedChange = {
                        grayReadTitles = it
                        settings.putBoolean(READ_TITLE_GRAY_PREFERENCE_KEY, it)
                    },
                )
                var bottomAccountAvatar by remember {
                    mutableStateOf(settings.getBoolean(BOTTOM_ACCOUNT_AVATAR_PREFERENCE_KEY, false))
                }
                MochiSettingsSwitchRow(
                    title = "底栏显示头像",
                    subtitle = "底部“我的”显示当前账号头像，像知乎原版；顶栏账号入口仍保留。",
                    checked = bottomAccountAvatar,
                    settingKey = BOTTOM_ACCOUNT_AVATAR_PREFERENCE_KEY,
                    highlightedKey = settingKey,
                    bringIntoViewRequester = requesterFor(BOTTOM_ACCOUNT_AVATAR_PREFERENCE_KEY),
                    onCheckedChange = {
                        bottomAccountAvatar = it
                        settings.putBoolean(BOTTOM_ACCOUNT_AVATAR_PREFERENCE_KEY, it)
                    },
                )
            }
        }

        }

        if (appearanceCategory == AppearanceCategory.Interface.ordinal) {
            item {
                MochiSettingsSection(
                    header = "文章操作栏",
                    footer = "贴底模式：阅读时操作栏跟着当前回答贴在屏幕下方；滚到该回答末尾后随正文一起上移。悬浮模式：始终固定在屏幕底部。追加回答始终各自带操作栏。",
                ) {
                    var articleBottomBarDocked by remember {
                        mutableStateOf(
                            settings.getBoolean(ARTICLE_BOTTOM_BAR_DOCKED_PREFERENCE_KEY, true),
                        )
                    }
                    MochiSettingsSwitchRow(
                        title = "贴底（跟随回答）",
                        subtitle = "阅读时操作栏贴在屏幕底部、跟随当前回答；滚到回答末尾后随正文上移。关闭后始终固定在屏幕底部。",
                        checked = articleBottomBarDocked,
                        settingKey = ARTICLE_BOTTOM_BAR_DOCKED_PREFERENCE_KEY,
                        highlightedKey = settingKey,
                        bringIntoViewRequester = requesterFor(ARTICLE_BOTTOM_BAR_DOCKED_PREFERENCE_KEY),
                        onCheckedChange = {
                            articleBottomBarDocked = it
                            settings.putBoolean(ARTICLE_BOTTOM_BAR_DOCKED_PREFERENCE_KEY, it)
                        },
                    )
                }
            }
        }

        if (appearanceCategory == AppearanceCategory.Reading.ordinal) {
            item {
                MochiSettingsSection(
                    header = "正文排版",
                    footer = "文字大小会按比例作用于整个应用的所有文字；行高和段落间距主要作用于正文。修改后立即生效。",
                ) {
                    var fontSizePercent by remember {
                        val stored = settings.getInt(PREF_FONT_SIZE, 100).coerceIn(
                            contentFontSizeLevels.first(),
                            contentFontSizeLevels.last(),
                        )
                        val snapped = nearestContentFontSize(stored.toFloat())
                        if (stored != snapped) {
                            settings.putInt(PREF_FONT_SIZE, snapped)
                        }
                        mutableIntStateOf(snapped)
                    }
                    MochiSettingsRow(
                        title = "文字大小",
                        subtitle = "调整全应用文字大小 ($fontSizePercent%)",
                        settingKey = PREF_FONT_SIZE,
                        highlightedKey = settingKey,
                        bringIntoViewRequester = requesterFor(PREF_FONT_SIZE),
                        bottom = {
                            AppSlider(
                                value = contentFontSizeLevels.indexOf(fontSizePercent)
                                    .coerceAtLeast(0)
                                    .toFloat(),
                                onValueChange = { raw ->
                                    val index = raw.roundToInt().coerceIn(0, contentFontSizeLevels.lastIndex)
                                    fontSizePercent = contentFontSizeLevels[index]
                                    settings.putInt(PREF_FONT_SIZE, fontSizePercent)
                                },
                                valueRange = 0f..contentFontSizeLevels.lastIndex.toFloat(),
                                steps = contentFontSizeLevels.size - 2,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                            )
                        },
                    )

                    var lineHeightPercent by remember {
                        mutableIntStateOf(settings.getInt(PREF_LINE_HEIGHT, 160).coerceIn(100, 300))
                    }
                    MochiSettingsRow(
                        title = "行高",
                        subtitle = "调整内容行间距 (${lineHeightPercent / 100f})",
                        settingKey = PREF_LINE_HEIGHT,
                        highlightedKey = settingKey,
                        bringIntoViewRequester = requesterFor(PREF_LINE_HEIGHT),
                        bottom = {
                            AppSlider(
                                value = lineHeightPercent.toFloat(),
                                onValueChange = { raw ->
                                    val value = (raw / 10f).roundToInt() * 10
                                    if (value != lineHeightPercent) {
                                        lineHeightPercent = value
                                        settings.putInt(PREF_LINE_HEIGHT, value)
                                    }
                                },
                                valueRange = 100f..300f,
                                steps = 19,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                            )
                        },
                    )

                    var blockSpacingPercent by remember {
                        mutableIntStateOf(settings.getInt(PREF_BLOCK_SPACING, 100).coerceIn(0, 300))
                    }
                    MochiSettingsRow(
                        title = "段间距",
                        subtitle = "调整正文段落和块级内容间距 ($blockSpacingPercent%)",
                        settingKey = PREF_BLOCK_SPACING,
                        highlightedKey = settingKey,
                        bringIntoViewRequester = requesterFor(PREF_BLOCK_SPACING),
                        bottom = {
                            AppSlider(
                                value = blockSpacingPercent.toFloat(),
                                onValueChange = { raw ->
                                    val value = (raw / 10f).roundToInt() * 10
                                    if (value != blockSpacingPercent) {
                                        blockSpacingPercent = value
                                        settings.putInt(PREF_BLOCK_SPACING, value)
                                    }
                                },
                                valueRange = 0f..300f,
                                steps = 29,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                            )
                        },
                    )
                }
            }

            item {
                if (isPageTurnSupported) {
                MochiSettingsSection(
                    header = "电纸书翻页",
                    footer = "在内容列表、正文、评论区和设置等可滚动页面生效，私聊除外。",
                ) {
                    var volumeKeyPageTurn by remember {
                        mutableStateOf(settings.getBoolean(PREF_VOLUME_KEY_PAGE_TURN, false))
                    }
                    MochiSettingsSwitchRow(
                        title = "音量键翻页",
                        subtitle = "短按翻页，长按跳到顶部或底部。",
                        checked = volumeKeyPageTurn,
                        settingKey = PREF_VOLUME_KEY_PAGE_TURN,
                        highlightedKey = settingKey,
                        bringIntoViewRequester = requesterFor(PREF_VOLUME_KEY_PAGE_TURN),
                        onCheckedChange = {
                            volumeKeyPageTurn = it
                            settings.putBoolean(PREF_VOLUME_KEY_PAGE_TURN, it)
                        },
                    )

                    var pageTurnSwitchAnswer by remember {
                        mutableStateOf(
                            settings.getBoolean(
                                PREF_PAGE_TURN_SWITCH_ANSWER,
                                DEFAULT_PAGE_TURN_SWITCH_ANSWER,
                            ),
                        )
                    }
                    MochiSettingsSwitchRow(
                        title = "翻页切换回答",
                        subtitle = "默认开启。在回答顶部继续上翻进入上一个回答，在底部继续下翻进入下一个回答。",
                        checked = pageTurnSwitchAnswer,
                        settingKey = PREF_PAGE_TURN_SWITCH_ANSWER,
                        highlightedKey = settingKey,
                        bringIntoViewRequester = requesterFor(PREF_PAGE_TURN_SWITCH_ANSWER),
                        onCheckedChange = {
                            pageTurnSwitchAnswer = it
                            settings.putBoolean(PREF_PAGE_TURN_SWITCH_ANSWER, it)
                        },
                    )

                    var showPageTurnFab by remember {
                        mutableStateOf(settings.getBoolean(PREF_SHOW_PAGE_TURN_FAB, false))
                    }
                    MochiSettingsSwitchRow(
                        title = "显示翻页悬浮按钮",
                        subtitle = "只在支持翻页的可滚动页面显示。",
                        checked = showPageTurnFab,
                        settingKey = PREF_SHOW_PAGE_TURN_FAB,
                        highlightedKey = settingKey,
                        bringIntoViewRequester = requesterFor(PREF_SHOW_PAGE_TURN_FAB),
                        onCheckedChange = {
                            showPageTurnFab = it
                            settings.putBoolean(PREF_SHOW_PAGE_TURN_FAB, it)
                        },
                    )

                    var pageTurnPercent by remember {
                        mutableIntStateOf(
                            settings.getInt(PREF_PAGE_TURN_PERCENT, DEFAULT_PAGE_TURN_PERCENT)
                                .coerceIn(50, 100),
                        )
                    }
                    MochiSettingsRow(
                        title = "翻页距离",
                        subtitle = "每次滚动可见区域的 $pageTurnPercent%。",
                        settingKey = PREF_PAGE_TURN_PERCENT,
                        highlightedKey = settingKey,
                        bringIntoViewRequester = requesterFor(PREF_PAGE_TURN_PERCENT),
                        bottom = {
                            AppSlider(
                                value = pageTurnPercent.toFloat(),
                                onValueChange = {
                                    val value = (it / 5).roundToInt() * 5
                                    pageTurnPercent = value
                                    settings.putInt(PREF_PAGE_TURN_PERCENT, value)
                                },
                                valueRange = 50f..100f,
                                steps = 9,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                            )
                        },
                    )

                    var showGuide by remember {
                        mutableStateOf(
                            settings.getBoolean(
                                PREF_SHOW_PAGE_TURN_GUIDE,
                                DEFAULT_SHOW_PAGE_TURN_GUIDE,
                            ),
                        )
                    }
                    MochiSettingsSwitchRow(
                        title = "显示翻页位置线",
                        subtitle = "翻页后标记上一页与下一页的重叠位置。",
                        checked = showGuide,
                        settingKey = PREF_SHOW_PAGE_TURN_GUIDE,
                        highlightedKey = settingKey,
                        bringIntoViewRequester = requesterFor(PREF_SHOW_PAGE_TURN_GUIDE),
                        onCheckedChange = {
                            showGuide = it
                            settings.putBoolean(PREF_SHOW_PAGE_TURN_GUIDE, it)
                        },
                    )

                    var showContentEndMarker by remember {
                        mutableStateOf(
                            settings.getBoolean(
                                PREF_SHOW_CONTENT_END_MARKER,
                                DEFAULT_SHOW_CONTENT_END_MARKER,
                            ),
                        )
                    }
                    MochiSettingsSwitchRow(
                        title = "显示内容结束标记",
                        subtitle = "方便电纸书用户确认内容结束；继续下翻会进入下一个内容或无效果。",
                        checked = showContentEndMarker,
                        settingKey = PREF_SHOW_CONTENT_END_MARKER,
                        highlightedKey = settingKey,
                        bringIntoViewRequester = requesterFor(PREF_SHOW_CONTENT_END_MARKER),
                        onCheckedChange = {
                            showContentEndMarker = it
                            settings.putBoolean(PREF_SHOW_CONTENT_END_MARKER, it)
                        },
                    )
                }
            }
            }

            item {
                MochiSettingsSection(header = "回答阅读") {
                    var continuousAnswers by remember {
                        mutableStateOf(settings.getBoolean(CONTINUOUS_ANSWERS_PREFERENCE_KEY, true))
                    }
                    MochiSettingsSwitchRow(
                        title = "同屏展示多个回答",
                        subtitle = "回答页把同一问题下的更多回答连续接在当前回答底部，不必逐页切换。",
                        checked = continuousAnswers,
                        settingKey = CONTINUOUS_ANSWERS_PREFERENCE_KEY,
                        highlightedKey = settingKey,
                        bringIntoViewRequester = requesterFor(CONTINUOUS_ANSWERS_PREFERENCE_KEY),
                        onCheckedChange = {
                            continuousAnswers = it
                            settings.putBoolean(CONTINUOUS_ANSWERS_PREFERENCE_KEY, it)
                        },
                    )
                }
            }
        }
    }

    if (showColorPicker) {
        ColorPickerDialog(
            title = "主题颜色",
            initialColor = customColor,
            onDismiss = { showColorPicker = false },
            onColorSelected = { selectedColor ->
                ThemeManager.setUseDynamicColor(false)
                ThemeManager.setCustomColor(selectedColor)
                settings.putBoolean("useDynamicColor", false)
                settings.putInt("customThemeColor", selectedColor.toArgb())
                showColorPicker = false
                userMessages.showShortMessage("已切换主题色")
            },
        )
    }
}
