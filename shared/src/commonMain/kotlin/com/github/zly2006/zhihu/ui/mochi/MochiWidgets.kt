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

package com.github.zly2006.zhihu.ui.mochi

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.FabPosition
import androidx.compose.material3.IconButtonColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp

/**
 * 共享界面调用 Mochi 控件时使用的轻量外观种类。
 * 真正的 Mochi 类型只在 Android 实现中暴露，避免其他平台被强制依赖 Android-only 产物。
 */
@Immutable
enum class MochiButtonKind {
    Filled,
    Tonal,
    Outlined,
    Text,
    Glass,
}

/** 底部导航栏数据：与 [AppNavigationItem] 保持一一对应，页面只负责提供业务点击。 */
@Immutable
class MochiNavigationBarItem(
    val label: String,
    val icon: ImageVector,
    val unselectedIcon: ImageVector,
    val selected: Boolean,
    val tag: String,
    val onClick: () -> Unit,
    val iconContent: (@Composable () -> Unit)? = null,
)

/**
 * Android 端把共享 App* 控件接到 Mochi Compose 的接口。
 *
 * 该接口只暴露 Compose / Material 的通用类型，因此公共代码可以安全地按 `UiStyle.Mochi`
 * 分派；实际的 Mochi 实现位于 androidMain，其他平台提供 null，并由皮肤枚举回退到 Material 3。
 */
@Stable
interface MochiWidgets {
    @Composable
    fun Button(
        kind: MochiButtonKind,
        onClick: () -> Unit,
        modifier: Modifier,
        enabled: Boolean,
        colors: ButtonColors,
        contentPadding: PaddingValues,
        content: @Composable RowScope.() -> Unit,
    )

    @Composable
    fun IconButton(
        kind: MochiButtonKind,
        onClick: () -> Unit,
        modifier: Modifier,
        enabled: Boolean,
        colors: IconButtonColors,
        content: @Composable () -> Unit,
    )

    @Composable
    fun FloatingActionButton(
        onClick: () -> Unit,
        modifier: Modifier,
        containerColor: Color,
        contentColor: Color,
        content: @Composable () -> Unit,
    )

    @Composable
    fun ExtendedFloatingActionButton(
        onClick: () -> Unit,
        modifier: Modifier,
        expanded: Boolean,
        containerColor: Color,
        contentColor: Color,
        text: @Composable () -> Unit,
        icon: @Composable () -> Unit,
    )

    @Composable
    fun IconToggleButton(
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit,
        modifier: Modifier,
        enabled: Boolean,
        checkedContainerColor: Color,
        checkedContentColor: Color,
        uncheckedContainerColor: Color,
        uncheckedContentColor: Color,
        content: @Composable () -> Unit,
    )

    @Composable
    fun Switch(
        checked: Boolean,
        onCheckedChange: ((Boolean) -> Unit)?,
        modifier: Modifier,
        enabled: Boolean,
    )

    @Composable
    fun Checkbox(
        checked: Boolean,
        onCheckedChange: ((Boolean) -> Unit)?,
        modifier: Modifier,
        enabled: Boolean,
    )

    @Composable
    fun RadioButton(
        selected: Boolean,
        onClick: (() -> Unit)?,
        modifier: Modifier,
        enabled: Boolean,
    )

    @Composable
    fun Slider(
        value: Float,
        onValueChange: (Float) -> Unit,
        modifier: Modifier,
        enabled: Boolean,
        valueRange: ClosedFloatingPointRange<Float>,
        steps: Int,
        onValueChangeFinished: (() -> Unit)?,
    )

    @Composable
    fun ActivityIndicator(
        modifier: Modifier,
        color: Color,
        strokeWidth: Dp,
        trackColor: Color,
    )

    @Composable
    fun LinearProgressIndicator(
        modifier: Modifier,
        progress: (() -> Float)?,
        color: Color,
        trackColor: Color,
    )

    @Composable
    fun Card(
        modifier: Modifier,
        onClick: (() -> Unit)?,
        enabled: Boolean,
        containerColor: Color?,
        contentColor: Color?,
        content: @Composable ColumnScope.() -> Unit,
    )

    @Composable
    fun Surface(
        modifier: Modifier,
        onClick: (() -> Unit)?,
        enabled: Boolean,
        shape: Shape?,
        color: Color?,
        contentColor: Color?,
        content: @Composable BoxScope.() -> Unit,
    )

    @Composable
    fun NavigationBar(
        items: List<MochiNavigationBarItem>,
        modifier: Modifier,
    )

    /** 一整页的 Scaffold：内容作为玻璃背景源，顶栏/底栏可消费同一份背景。 */
    @Composable
    fun PageScaffold(
        modifier: Modifier,
        topBar: @Composable () -> Unit,
        bottomBar: @Composable () -> Unit,
        snackbarHost: @Composable () -> Unit,
        floatingActionButton: @Composable () -> Unit,
        floatingActionButtonPosition: FabPosition,
        containerColor: Color,
        contentColor: Color,
        contentWindowInsets: WindowInsets,
        enableBackdrop: Boolean,
        content: @Composable (PaddingValues) -> Unit,
    )

    /**
     * Mochi 原生紧凑标题 + 懒加载列表页面骨架，直接对应 MochiLazyCompactTitleScaffold。
     *
     * 适合有卡片外分组小标题的设置页/列表页。标题、返回、列表滚动、内容间距、安全区、越界回弹和背景
     * 全部由 Mochi 接管；页面不要把内容再套进旧 AppScaffold 或自行 verticalScroll。每个分组用 item。
     */
    @Composable
    fun LazyCompactTitlePage(
        title: String,
        modifier: Modifier,
        listState: LazyListState,
        navigationIcon: @Composable () -> Unit,
        content: LazyListScope.() -> Unit,
    )

    /** Mochi 原生返回按钮，支持系统返回兜底，不再使用自绘圆形返回图标。 */
    @Composable
    fun BackButton(
        onClick: () -> Unit,
        modifier: Modifier,
    )

    /** 绘制一块纯玻璃底色，用于现有顶栏容器接入 Mochi 液态玻璃。 */
    @Composable
    fun GlassBackground(modifier: Modifier)

    /** 绘制当前设置的 Mochi 顶栏滚动边缘样式，用于替换传统顶栏容器背景。 */
    @Composable
    fun TopBarBackground(
        modifier: Modifier,
        backgroundColor: Color,
        progress: () -> Float,
    )

    /** Mochi 紧凑标题栏：居中标题、50dp 栏高，背景跟随当前顶栏样式。 */
    @Composable
    fun TitleBar(
        modifier: Modifier,
        title: @Composable () -> Unit,
        navigationIcon: @Composable () -> Unit,
        actions: @Composable RowScope.() -> Unit,
        backgroundColor: Color,
        progress: () -> Float,
        centerTitle: Boolean,
        subtitle: (@Composable () -> Unit)?,
    )

    /** 原生 Mochi 页面文字标签行（等价于 MochiTabRow）。 */
    @Composable
    fun PageTabs(
        labels: List<String>,
        selectedIndex: Int,
        onSelect: (Int) -> Unit,
        modifier: Modifier,
        scrollable: Boolean,
    )

    /** 原生 Mochi 分段控制器（等价于 MochiSegmentedControl）。 */
    @Composable
    fun SegmentedControl(
        labels: List<String>,
        selectedIndex: Int,
        onSelect: (Int) -> Unit,
        modifier: Modifier,
    )

    /** 输入框：保留原有标签/图标槽，但正文输入使用 MochiTextField。 */
    @Composable
    fun TextField(
        value: String,
        onValueChange: (String) -> Unit,
        modifier: Modifier,
        enabled: Boolean,
        label: (@Composable () -> Unit)?,
        placeholder: (@Composable () -> Unit)?,
        leadingIcon: (@Composable () -> Unit)?,
        trailingIcon: (@Composable () -> Unit)?,
        supportingText: (@Composable () -> Unit)?,
        singleLine: Boolean,
        maxLines: Int,
        keyboardOptions: KeyboardOptions,
        keyboardActions: KeyboardActions,
        textStyle: TextStyle,
    )

    /** Mochi Composer：评论输入、表情托盘、引用回复与发送键。 */
    @Composable
    fun Composer(
        value: String,
        onValueChange: (String) -> Unit,
        onSend: () -> Unit,
        modifier: Modifier,
        enabled: Boolean,
        placeholder: String,
        maxLines: Int,
        canSend: Boolean,
        trayExpanded: Boolean,
        onTrayExpandedChange: ((Boolean) -> Unit)?,
        replySender: String?,
        replyPreview: String?,
        onDismissReply: (() -> Unit)?,
        replyBannerModifier: Modifier,
        attachmentTray: (@Composable () -> Unit)?,
    )

    /** Mochi 原生分组卡片：账号/设置页的分组容器。 */
    @Composable
    fun SettingsSection(
        header: String?,
        footer: String?,
        modifier: Modifier,
        content: @Composable () -> Unit,
    )

    /** Mochi 原生列表行。标题/副标题直接使用字符串，leading/trailing 由共享页面提供。 */
    @Composable
    fun SettingsRow(
        title: String,
        modifier: Modifier,
        subtitle: String?,
        value: String?,
        leading: (@Composable () -> Unit)?,
        trailing: (@Composable () -> Unit)?,
        onClick: (() -> Unit)?,
        enabled: Boolean,
        destructive: Boolean,
        chevron: Boolean,
        leadingTile: Boolean,
        leadingSize: Dp,
        toggleableState: ToggleableState?,
    )

    /** 原生分组卡片内、紧跟在设置行之后的自定义内容（滑块、输入框等）。 */
    @Composable
    fun SettingsRowBottom(
        inset: Dp,
        content: @Composable () -> Unit,
    )

    /** 原生 MochiSheet；show 变化时由实现内部完成打开/收起动画。 */
    @Composable
    fun Sheet(
        show: Boolean,
        title: String,
        onDismiss: () -> Unit,
        modifier: Modifier,
        content: @Composable ColumnScope.() -> Unit,
    )

    /**
     * 原生 MochiDialog 外壳，用于承载页面自己的标题/正文/按钮等任意内容。
     * 它保留 MochiDialog 的卡片、遮罩、进出场动画与返回手势，避免弹窗继续沿用 Material 外壳。
     */
    @Composable
    fun Dialog(
        onDismissRequest: () -> Unit,
        modifier: Modifier,
        content: @Composable ColumnScope.() -> Unit,
    )

    /** 原生 MochiSheet，用于承载自带标题/操作的自定义底部面板内容。 */
    @Composable
    fun BottomSheet(
        onDismissRequest: () -> Unit,
        modifier: Modifier,
        content: @Composable ColumnScope.() -> Unit,
    )

    /**
     * 原生 Mochi 页面覆盖层：内部用 MochiNavHost 推入页面，返回和系统预测性返回都走 Mochi 页面转场。
     * [content] 的 onBack 必须触发 Mochi 的 pop（不要在页面里直接清掉覆盖层状态）。
     */
    @Composable
    fun PageOverlay(
        onDismissRequest: () -> Unit,
        content: @Composable (onBack: () -> Unit) -> Unit,
    )

    /** 原生 Mochi 弹出菜单面板，承载页面传入的自定义菜单项。 */
    @Composable
    fun MenuPopover(
        expanded: Boolean,
        onDismissRequest: () -> Unit,
        modifier: Modifier,
        content: @Composable ColumnScope.() -> Unit,
    )
}

/** 仅 Android 的 Mochi 主题根会提供实现；未提供时调用方必须回退到 Material 3。 */
val LocalMochiWidgets = staticCompositionLocalOf<MochiWidgets?> { null }
