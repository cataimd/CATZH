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

import android.graphics.drawable.ColorDrawable
import android.view.View
import android.view.ViewParent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonColors
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.window.DialogProperties
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.flow.collect
import ui.feice.mochi.basic.MochiBarIconButton
import ui.feice.mochi.basic.MochiAlign
import ui.feice.mochi.basic.MochiButton
import ui.feice.mochi.basic.MochiButtonColors
import ui.feice.mochi.basic.MochiButtonDefaults
import ui.feice.mochi.basic.MochiButtonStyle
import ui.feice.mochi.basic.MochiCheckbox
import ui.feice.mochi.basic.MochiComposerBar
import ui.feice.mochi.basic.MochiComposerReplyBanner
import ui.feice.mochi.basic.MochiDialog
import ui.feice.mochi.basic.MochiFloatingActionButton
import ui.feice.mochi.basic.MochiIconButton
import ui.feice.mochi.basic.MochiProgressBar
import ui.feice.mochi.basic.MochiProgressRing
import ui.feice.mochi.basic.MochiRadioButton
import ui.feice.mochi.basic.MochiSegmentedControl
import ui.feice.mochi.basic.MochiSheet
import ui.feice.mochi.basic.MochiSheetDetent
import ui.feice.mochi.basic.MochiPopoverBox
import ui.feice.mochi.basic.MochiSheetHeader
import ui.feice.mochi.basic.MochiSheetScaffold
import ui.feice.mochi.basic.MochiSlider
import ui.feice.mochi.basic.MochiSurface
import ui.feice.mochi.basic.MochiSurfaceDefaults
import ui.feice.mochi.basic.MochiSwitch
import ui.feice.mochi.basic.MochiTabBar
import ui.feice.mochi.basic.MochiTabItem
import ui.feice.mochi.basic.MochiTabRow
import ui.feice.mochi.basic.MochiTextField
import ui.feice.mochi.basic.rememberMochiSheetState
import ui.feice.mochi.effect.glass.LocalMochiBackdrop
import ui.feice.mochi.effect.glass.MochiGlassSurface
import ui.feice.mochi.effect.glass.mochiBackdropSource
import ui.feice.mochi.effect.glass.rememberMochiBackdrop
import ui.feice.mochi.effect.mask.mochiScrollEdgeBlur
import ui.feice.mochi.list.MochiListDefaults
import ui.feice.mochi.list.MochiListLeadingStyle
import ui.feice.mochi.list.MochiListRow
import ui.feice.mochi.list.MochiListSection
import ui.feice.mochi.list.mochiListDivider
import ui.feice.mochi.navigation.MochiBackButton
import ui.feice.mochi.navigation.MochiLazyCompactTitleScaffold
import ui.feice.mochi.navigation.MochiNavDefaults
import ui.feice.mochi.navigation.MochiNavHost
import ui.feice.mochi.navigation.MochiPageTransition
import ui.feice.mochi.navigation.mochiScrollEdgeFade
import ui.feice.mochi.navigation.MochiTitleBarDefaults
import ui.feice.mochi.navigation.rememberMochiNavigator
import ui.feice.mochi.shape.MochiRoundedRectangle
import ui.feice.mochi.theme.MochiDefaults
import ui.feice.mochi.theme.MochiTheme as MochiThemeTokens

/**
 * 知乎++ 公共 `App*` 控件到 Mochi Compose 组件库的适配器。
 *
 * 这里刻意保留 Material 的内容插槽与参数语义：业务页面不需要知道某个控件在 Mochi 皮肤下
 * 用的是什么材质或圆角，只负责把状态和点击事件传进来。
 */
internal object AndroidMochiWidgets : MochiWidgets {
    @Composable
    override fun Button(
        kind: MochiButtonKind,
        onClick: () -> Unit,
        modifier: Modifier,
        enabled: Boolean,
        colors: ButtonColors,
        contentPadding: PaddingValues,
        content: @Composable RowScope.() -> Unit,
    ) {
        val style = kind.toMochiStyle()
        val resolvedColors = colors.toMochiButtonColors(style)
        val resolvedContentColor = if (enabled) resolvedColors.content else resolvedColors.disabledContent
        MochiButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            style = style,
            colors = resolvedColors,
            contentPadding = contentPadding,
        ) {
            CompositionLocalProvider(LocalContentColor provides resolvedContentColor) {
                content()
            }
        }
    }

    @Composable
    override fun IconButton(
        kind: MochiButtonKind,
        onClick: () -> Unit,
        modifier: Modifier,
        enabled: Boolean,
        colors: IconButtonColors,
        content: @Composable () -> Unit,
    ) {
        if (kind == MochiButtonKind.Glass) {
            val barColors = MochiButtonDefaults.barColors()
            MochiBarIconButton(
                onClick = onClick,
                modifier = modifier,
                enabled = enabled,
                colors = barColors,
            ) {
                CompositionLocalProvider(LocalContentColor provides barColors.content) {
                    content()
                }
            }
            return
        }
        val style = kind.toMochiStyle()
        val fallback = MochiButtonDefaults.colors(style)
        val resolvedColors = fallback.copy(
            container = colors.containerColor.orFallback(fallback.container),
            content = colors.contentColor.orFallback(fallback.content),
            disabledContainer = colors.disabledContainerColor.orFallback(fallback.disabledContainer),
            disabledContent = colors.disabledContentColor.orFallback(fallback.disabledContent),
        )
        val resolvedContentColor = if (enabled) resolvedColors.content else resolvedColors.disabledContent
        MochiIconButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            style = style,
            colors = resolvedColors,
        ) {
            CompositionLocalProvider(LocalContentColor provides resolvedContentColor) {
                content()
            }
        }
    }

    @Composable
    override fun FloatingActionButton(
        onClick: () -> Unit,
        modifier: Modifier,
        containerColor: Color,
        contentColor: Color,
        content: @Composable () -> Unit,
    ) {
        val fallback = MochiButtonDefaults.colors(MochiButtonStyle.Filled)
        val colors = fallback.copy(
            container = containerColor.orFallback(fallback.container),
            content = contentColor.orFallback(fallback.content),
            disabledContainer = fallback.disabledContainer,
            disabledContent = fallback.disabledContent,
        )
        MochiFloatingActionButton(
            onClick = onClick,
            modifier = modifier,
            colors = colors,
        ) {
            CompositionLocalProvider(LocalContentColor provides colors.content) {
                content()
            }
        }
    }

    @Composable
    override fun ExtendedFloatingActionButton(
        onClick: () -> Unit,
        modifier: Modifier,
        expanded: Boolean,
        containerColor: Color,
        contentColor: Color,
        text: @Composable () -> Unit,
        icon: @Composable () -> Unit,
    ) {
        val fallback = MochiButtonDefaults.colors(MochiButtonStyle.Filled)
        val colors = fallback.copy(
            container = containerColor.orFallback(fallback.container),
            content = contentColor.orFallback(fallback.content),
            disabledContainer = fallback.disabledContainer,
            disabledContent = fallback.disabledContent,
        )
        MochiButton(
            onClick = onClick,
            modifier = modifier,
            style = MochiButtonStyle.Filled,
            colors = colors,
            minHeight = 56.dp,
        ) {
            CompositionLocalProvider(LocalContentColor provides colors.content) {
                if (expanded) {
                    icon()
                    Spacer(Modifier.width(8.dp))
                    text()
                } else {
                    icon()
                }
            }
        }
    }

    @Composable
    override fun IconToggleButton(
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit,
        modifier: Modifier,
        enabled: Boolean,
        checkedContainerColor: Color,
        checkedContentColor: Color,
        uncheckedContainerColor: Color,
        uncheckedContentColor: Color,
        content: @Composable () -> Unit,
    ) {
        val hasContainer = (if (checked) checkedContainerColor else uncheckedContainerColor).alpha > 0f
        val style = if (hasContainer) MochiButtonStyle.Tonal else MochiButtonStyle.Text
        val fallback = MochiButtonDefaults.colors(style)
        val container = if (checked) checkedContainerColor else uncheckedContainerColor
        val contentColor = if (checked) checkedContentColor else uncheckedContentColor
        val colors = fallback.copy(
            container = container.orFallback(fallback.container),
            content = contentColor.orFallback(fallback.content),
            disabledContainer = fallback.disabledContainer,
            disabledContent = fallback.disabledContent,
        )
        MochiIconButton(
            onClick = { onCheckedChange(!checked) },
            modifier = modifier.semantics {
                role = Role.Switch
            },
            enabled = enabled,
            style = style,
            colors = colors,
        ) {
            CompositionLocalProvider(LocalContentColor provides colors.content) {
                content()
            }
        }
    }

    @Composable
    override fun Switch(
        checked: Boolean,
        onCheckedChange: ((Boolean) -> Unit)?,
        modifier: Modifier,
        enabled: Boolean,
    ) {
        MochiSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            enabled = enabled,
        )
    }

    @Composable
    override fun Checkbox(
        checked: Boolean,
        onCheckedChange: ((Boolean) -> Unit)?,
        modifier: Modifier,
        enabled: Boolean,
    ) {
        MochiCheckbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            enabled = enabled,
        )
    }

    @Composable
    override fun RadioButton(
        selected: Boolean,
        onClick: (() -> Unit)?,
        modifier: Modifier,
        enabled: Boolean,
    ) {
        MochiRadioButton(
            selected = selected,
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
        )
    }

    @Composable
    override fun Slider(
        value: Float,
        onValueChange: (Float) -> Unit,
        modifier: Modifier,
        enabled: Boolean,
        valueRange: ClosedFloatingPointRange<Float>,
        steps: Int,
        onValueChangeFinished: (() -> Unit)?,
    ) {
        MochiSlider(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            enabled = enabled,
            valueRange = valueRange,
            steps = steps,
            onValueChangeFinished = onValueChangeFinished,
        )
    }

    @Composable
    override fun ActivityIndicator(
        modifier: Modifier,
        color: Color,
        strokeWidth: Dp,
        trackColor: Color,
    ) {
        MochiProgressRing(
            progress = null,
            modifier = modifier,
            strokeWidth = strokeWidth,
            color = color.takeUnless { it == Color.Unspecified } ?: MochiThemeTokens.colorScheme.primary,
            trackColor = trackColor.takeUnless { it == Color.Unspecified }
                ?: MochiThemeTokens.colorScheme.primary.copy(alpha = 0.14f),
        )
    }

    @Composable
    override fun LinearProgressIndicator(
        modifier: Modifier,
        progress: (() -> Float)?,
        color: Color,
        trackColor: Color,
    ) {
        val resolvedColor = color.takeUnless { it == Color.Unspecified } ?: MochiThemeTokens.colorScheme.primary
        val resolvedTrack = trackColor.takeUnless { it == Color.Unspecified }
            ?: resolvedColor.copy(alpha = 0.14f)
        if (progress != null) {
            MochiProgressBar(
                progress = progress(),
                modifier = modifier,
                color = resolvedColor,
                trackColor = resolvedTrack,
            )
        } else {
            MochiProgressBar(
                modifier = modifier,
                color = resolvedColor,
                trackColor = resolvedTrack,
            )
        }
    }

    @Composable
    override fun Card(
        modifier: Modifier,
        onClick: (() -> Unit)?,
        enabled: Boolean,
        containerColor: Color?,
        contentColor: Color?,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        val resolvedColor = containerColor ?: MochiDefaults.groupedContainer()
        val resolvedContentColor = contentColor ?: MochiSurfaceDefaults.contentColor(resolvedColor)
        val shape = remember { MochiRoundedRectangle(MochiListDefaults.SectionCorner) }
        MochiSurface(
            modifier = modifier,
            enabled = enabled,
            shape = shape,
            color = resolvedColor,
            contentColor = resolvedContentColor,
            onClick = onClick,
        ) {
            CompositionLocalProvider(LocalContentColor provides resolvedContentColor) {
                Column(content = content)
            }
        }
    }

    @Composable
    override fun Surface(
        modifier: Modifier,
        onClick: (() -> Unit)?,
        enabled: Boolean,
        shape: Shape?,
        color: Color?,
        contentColor: Color?,
        content: @Composable BoxScope.() -> Unit,
    ) {
        val resolvedShape = shape ?: remember { MochiRoundedRectangle(MochiListDefaults.SectionCorner) }
        val resolvedColor = color ?: MochiDefaults.groupedContainer()
        val resolvedContentColor = contentColor ?: MochiSurfaceDefaults.contentColor(resolvedColor)
        MochiSurface(
            modifier = modifier,
            enabled = enabled,
            shape = resolvedShape,
            color = resolvedColor,
            contentColor = resolvedContentColor,
            onClick = onClick,
        ) {
            CompositionLocalProvider(LocalContentColor provides resolvedContentColor) {
                content()
            }
        }
    }

    @Composable
    override fun NavigationBar(
        items: List<MochiNavigationBarItem>,
        modifier: Modifier,
    ) {
        if (items.isEmpty()) return
        val selectedIndex = items.indexOfFirst { it.selected }.coerceAtLeast(0)
        val tabItems = items.map { item ->
            val avatarContent = item.iconContent
            if (avatarContent != null) {
                MochiTabItem(
                    label = item.label,
                    icon = { _ -> avatarContent() },
                    selectedIcon = { _ -> avatarContent() },
                )
            } else {
                MochiTabItem(
                    label = item.label,
                    icon = { tint -> TabIcon(item, item.unselectedIcon, tint) },
                    selectedIcon = { tint -> TabIcon(item, item.icon, tint) },
                )
            }
        }.toPersistentList()
        MochiTabBar(
            selectedIndex = selectedIndex,
            onSelect = { index -> items.getOrNull(index)?.onClick?.invoke() },
            onReselect = { index -> items.getOrNull(index)?.onClick?.invoke() },
            items = tabItems,
            modifier = modifier.fillMaxWidth(),
        )
    }

    @Composable
    override fun PageScaffold(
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
    ) {
        val backdrop = rememberMochiBackdrop(background = containerColor)
        val density = LocalDensity.current
        var topBarHeight by remember { mutableStateOf(0.dp) }
        Scaffold(
            modifier = modifier,
            topBar = {
                Box(
                    modifier = Modifier.onSizeChanged {
                        topBarHeight = with(density) { it.height.toDp() }
                    },
                ) {
                    if (enableBackdrop) {
                        CompositionLocalProvider(LocalMochiBackdrop provides backdrop) { topBar() }
                    } else {
                        topBar()
                    }
                }
            },
            bottomBar = {
                if (enableBackdrop) {
                    CompositionLocalProvider(LocalMochiBackdrop provides backdrop) { bottomBar() }
                } else {
                    bottomBar()
                }
            },
            snackbarHost = snackbarHost,
            floatingActionButton = floatingActionButton,
            floatingActionButtonPosition = floatingActionButtonPosition,
            containerColor = containerColor,
            contentColor = contentColor,
            contentWindowInsets = contentWindowInsets,
        ) { padding ->
            Box(
                Modifier
                    .fillMaxSize()
                    .then(if (enableBackdrop) Modifier.mochiBackdropSource(backdrop) else Modifier)
                    .then(
                        if (enableBackdrop && topBarHeight > 0.dp) {
                            Modifier.mochiScrollEdgeBlur(topBarHeight, alpha = { 1f })
                        } else {
                            Modifier
                        },
                    ),
            ) {
                content(padding)
            }
        }
    }

    @Composable
    override fun GlassBackground(modifier: Modifier) {
        MochiGlassSurface(
            modifier = modifier,
            material = MochiThemeTokens.materials.bar,
            cornerRadius = 0.dp,
        ) {}
    }

    @Composable
    override fun LazyCompactTitlePage(
        title: String,
        modifier: Modifier,
        listState: LazyListState,
        navigationIcon: @Composable () -> Unit,
        content: LazyListScope.() -> Unit,
    ) {
        MochiLazyCompactTitleScaffold(
            title = title,
            modifier = modifier,
            listState = listState,
            navigationIcon = navigationIcon,
            content = content,
        )
    }

    @Composable
    override fun BackButton(
        onClick: () -> Unit,
        modifier: Modifier,
    ) {
        MochiBackButton(
            modifier = modifier,
            onClick = onClick,
        )
    }

    @Composable
    override fun TopBarBackground(
        modifier: Modifier,
        backgroundColor: Color,
        progress: () -> Float,
    ) {
        Box(
            modifier = modifier.mochiScrollEdgeFade(
                color = backgroundColor,
                alpha = progress,
            ),
        )
    }

    @Composable
    override fun TitleBar(
        modifier: Modifier,
        title: @Composable () -> Unit,
        navigationIcon: @Composable () -> Unit,
        actions: @Composable RowScope.() -> Unit,
        backgroundColor: Color,
        progress: () -> Float,
        centerTitle: Boolean,
        subtitle: (@Composable () -> Unit)?,
    ) {
        val onSurface = MochiThemeTokens.colorScheme.onSurface
        val onSurfaceVariant = MochiThemeTokens.colorScheme.onSurfaceVariant
        val navTitle = MochiThemeTokens.textStyles.navTitle
        val density = LocalDensity.current
        Box(
            modifier = modifier
                .fillMaxWidth()
                .mochiScrollEdgeFade(color = backgroundColor, alpha = progress)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
        ) {
            Layout(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .height(MochiTitleBarDefaults.Height)
                    .offset(y = -MochiTitleBarDefaults.ContentLift)
                    .padding(horizontal = MochiButtonDefaults.BarHorizontalPadding),
                content = {
                    Box(contentAlignment = Alignment.CenterStart) { navigationIcon() }
                    Box(
                        modifier = Modifier.clipToBounds(),
                        contentAlignment = Alignment.Center,
                    ) {
                        CompositionLocalProvider(LocalContentColor provides onSurface) {
                            ProvideTextStyle(navTitle.copy(color = onSurface)) {
                                if (subtitle != null) {
                                    Column(
                                        horizontalAlignment = if (centerTitle) {
                                            Alignment.CenterHorizontally
                                        } else {
                                            Alignment.Start
                                        },
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        title()
                                        CompositionLocalProvider(LocalContentColor provides onSurfaceVariant) {
                                            ProvideTextStyle(MaterialTheme.typography.labelSmall.copy(color = onSurfaceVariant)) {
                                                subtitle()
                                            }
                                        }
                                    }
                                } else {
                                    title()
                                }
                            }
                        }
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        content = actions,
                    )
                },
            ) { measurables, constraints ->
                val loose = constraints.copy(minWidth = 0, minHeight = 0)
                val nav = measurables[0].measure(loose)
                val titleMeasurable = measurables[1]
                val action = measurables[2].measure(loose)
                val gap = with(density) { 16.dp.roundToPx() }
                val minSide = with(density) { 64.dp.roundToPx() }
                val navInset = if (nav.width > 0) nav.width + gap else 0
                val actionInset = if (action.width > 0) action.width + gap else 0
                val titleMaxWidth = if (centerTitle) {
                    val sideInset = maxOf(minSide, navInset, actionInset)
                    (constraints.maxWidth - sideInset * 2).coerceAtLeast(0)
                } else {
                    (constraints.maxWidth - navInset - actionInset).coerceAtLeast(0)
                }
                val titleMeasured = titleMeasurable.measure(
                    loose.copy(maxWidth = titleMaxWidth, maxHeight = constraints.maxHeight),
                )
                layout(constraints.maxWidth, constraints.maxHeight) {
                    nav.placeRelative(0, (constraints.maxHeight - nav.height) / 2)
                    titleMeasured.place(
                        if (centerTitle) {
                            (constraints.maxWidth - titleMeasured.width) / 2
                        } else {
                            navInset
                        },
                        (constraints.maxHeight - titleMeasured.height) / 2,
                    )
                    action.placeRelative(
                        constraints.maxWidth - action.width,
                        (constraints.maxHeight - action.height) / 2,
                    )
                }
            }
        }
    }

    @Composable
    override fun PageTabs(
        labels: List<String>,
        selectedIndex: Int,
        onSelect: (Int) -> Unit,
        modifier: Modifier,
        scrollable: Boolean,
    ) {
        if (labels.isEmpty()) return
        MochiTabRow(
            tabs = labels.toPersistentList(),
            selectedIndex = selectedIndex.coerceIn(0, labels.lastIndex),
            onSelect = onSelect,
            modifier = modifier,
            scrollable = scrollable,
        )
    }

    @Composable
    override fun SegmentedControl(
        labels: List<String>,
        selectedIndex: Int,
        onSelect: (Int) -> Unit,
        modifier: Modifier,
    ) {
        if (labels.isEmpty()) return
        MochiSegmentedControl(
            selectedIndex = selectedIndex.coerceIn(0, labels.lastIndex),
            onSelect = onSelect,
            items = labels.toPersistentList(),
            modifier = modifier,
        )
    }

    @Composable
    override fun TextField(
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
    ) {
        val muted = MaterialTheme.colorScheme.onSurfaceVariant
        // Keep the caller's layout modifier on the outermost node. In particular, a Row child
        // using Modifier.weight(1f) must receive that weight here; putting it on the inner
        // MochiTextField while this Column always used fillMaxWidth() squeezed the sibling
        // "获取验证码" button out of the phone-login row.
        Column(modifier = modifier.fillMaxWidth()) {
            label?.let { slot ->
                CompositionLocalProvider(LocalContentColor provides muted) {
                    ProvideTextStyle(MaterialTheme.typography.labelLarge) {
                        Box(Modifier.padding(bottom = 4.dp)) { slot() }
                    }
                }
            }
            Box(Modifier.fillMaxWidth()) {
                val leading: (@Composable () -> Unit)? = leadingIcon?.let { slot ->
                    {
                        CompositionLocalProvider(LocalContentColor provides muted) {
                            slot()
                        }
                    }
                }
                val trailing: (@Composable () -> Unit)? = trailingIcon?.let { slot ->
                    {
                        CompositionLocalProvider(LocalContentColor provides muted) {
                            slot()
                        }
                    }
                }
                MochiTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "",
                    enabled = enabled,
                    singleLine = singleLine,
                    maxLines = maxLines,
                    clearButton = false,
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                    textStyle = textStyle,
                    leading = leading,
                    trailing = trailing,
                )
                if (value.isEmpty() && placeholder != null) {
                    CompositionLocalProvider(LocalContentColor provides muted) {
                        ProvideTextStyle(MaterialTheme.typography.bodyLarge) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .padding(start = if (leadingIcon != null) 48.dp else 16.dp, end = 16.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                placeholder()
                            }
                        }
                    }
                }
            }
            supportingText?.let { slot ->
                CompositionLocalProvider(LocalContentColor provides muted) {
                    ProvideTextStyle(MaterialTheme.typography.bodySmall) {
                        Box(Modifier.padding(top = 4.dp)) { slot() }
                    }
                }
            }
        }
    }

    @Composable
    override fun Composer(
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
    ) {
        MochiComposerBar(
            value = value,
            onValueChange = onValueChange,
            onSend = onSend,
            modifier = modifier,
            enabled = enabled,
            placeholder = placeholder,
            maxLines = maxLines,
            canSend = canSend,
            trayExpanded = trayExpanded,
            onTrayExpandedChange = onTrayExpandedChange,
            replyBanner = if (replySender != null) {
                {
                    MochiComposerReplyBanner(
                        sender = replySender,
                        previewText = replyPreview.orEmpty(),
                        onDismiss = onDismissReply ?: {},
                        modifier = replyBannerModifier,
                    )
                }
            } else {
                null
            },
            attachmentTray = attachmentTray,
        )
    }

    @Composable
    override fun SettingsSection(
        header: String?,
        footer: String?,
        modifier: Modifier,
        content: @Composable () -> Unit,
    ) {
        MochiListSection(
            modifier = modifier,
            header = header,
            footer = footer,
            content = content,
        )
    }

    @Composable
    override fun SettingsRow(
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
    ) {
        MochiListRow(
            title = title,
            modifier = modifier,
            onClick = onClick,
            subtitle = subtitle,
            value = value,
            leading = leading,
            trailing = trailing,
            chevron = chevron,
            enabled = enabled,
            destructive = destructive,
            leadingStyle = if (leadingTile) MochiListLeadingStyle.Tile else MochiListLeadingStyle.Symbol,
            leadingSize = leadingSize,
            toggleableState = toggleableState,
        )
    }

    @Composable
    override fun SettingsRowBottom(
        inset: Dp,
        content: @Composable () -> Unit,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .mochiListDivider(inset),
        ) {
            content()
        }
    }

    @Composable
    override fun Sheet(
        show: Boolean,
        title: String,
        onDismiss: () -> Unit,
        modifier: Modifier,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        val state = rememberMochiSheetState(
            detents = listOf(MochiSheetDetent.Medium, MochiSheetDetent.Large),
            initial = MochiSheetDetent.Large,
        )
        LaunchedEffect(show) {
            if (show) state.show() else state.hide()
        }
        MochiSheet(
            state = state,
            modifier = modifier,
            onDismiss = onDismiss,
        ) {
            MochiSheetScaffold(
                header = {
                    MochiSheetHeader(
                        title = title,
                        actions = {
                            MochiBarIconButton(
                                onClick = {
                                    state.hide()
                                    onDismiss()
                                },
                                modifier = Modifier.semantics { contentDescription = "关闭" },
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = null,
                                    tint = MochiThemeTokens.colorScheme.onSurface,
                                )
                            }
                        },
                    )
                },
            ) {
                content()
            }
        }
    }

    @Composable
    override fun Dialog(
        onDismissRequest: () -> Unit,
        modifier: Modifier,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        MochiDialog(
            visible = true,
            onDismissRequest = onDismissRequest,
            title = "",
            actions = persistentListOf(),
            modifier = modifier,
            content = content,
        )
    }

    @Composable
    override fun BottomSheet(
        onDismissRequest: () -> Unit,
        modifier: Modifier,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        val state = rememberMochiSheetState(
            detents = listOf(MochiSheetDetent.Medium, MochiSheetDetent.Large),
            initial = MochiSheetDetent.Large,
        )
        LaunchedEffect(Unit) { state.show() }
        MochiSheet(
            state = state,
            modifier = modifier,
            onDismiss = onDismissRequest,
            content = content,
        )
    }

    @Composable
    override fun PageOverlay(
        onDismissRequest: () -> Unit,
        content: @Composable (onBack: () -> Unit) -> Unit,
    ) {
        val rootRoute = "catzh-page-overlay-root"
        val pageRoute = "catzh-page-overlay-page"
        val navigator = rememberMochiNavigator(rootRoute)
        Dialog(
            onDismissRequest = {
                if (navigator.canPop) navigator.pop() else onDismissRequest()
            },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false,
                dismissOnClickOutside = false,
            ),
        ) {
            val view = LocalView.current
            DisposableEffect(view) {
                var provider: DialogWindowProvider? = view.rootView as? DialogWindowProvider
                var parent: ViewParent? = view.parent
                while (provider == null && parent != null) {
                    provider = parent as? DialogWindowProvider
                    parent = (parent as? View)?.parent
                }
                provider?.window?.let { window ->
                    window.setWindowAnimations(0)
                    window.setDimAmount(0f)
                    window.setBackgroundDrawable(
                        ColorDrawable(android.graphics.Color.TRANSPARENT),
                    )
                }
                onDispose {}
            }
            LaunchedEffect(navigator) {
                if (navigator.current == rootRoute) {
                    navigator.push(pageRoute, transition = MochiPageTransition.IosPush)
                }
                var pageSeen = false
                var dismissed = false
                snapshotFlow { navigator.current to navigator.isTransitioning }.collect { (route, inTransition) ->
                    if (route == pageRoute) pageSeen = true
                    if (!dismissed && pageSeen && route == rootRoute && !inTransition) {
                        dismissed = true
                        onDismissRequest()
                    }
                }
            }
            val overlaySpec = MochiNavDefaults.spec(
                backdrop = Color.Transparent,
                pushBackdrop = Color.Transparent,
                scrim = Color.Black.copy(alpha = 0.18f),
                sourceScrim = Color.Transparent,
            )
            MochiNavHost(
                navigator = navigator,
                defaultTransition = MochiPageTransition.IosPush,
                modifier = Modifier.fillMaxSize(),
                spec = overlaySpec,
                predictiveBack = true,
                windowGlass = false,
            ) { route ->
                if (route == pageRoute) {
                    content {
                        if (navigator.canPop) navigator.pop() else onDismissRequest()
                    }
                } else {
                    Box(Modifier.fillMaxSize())
                }
            }
        }
    }

    @Composable
    override fun MenuPopover(
        expanded: Boolean,
        onDismissRequest: () -> Unit,
        modifier: Modifier,
        content: @Composable ColumnScope.() -> Unit,
    ) {
        MochiPopoverBox(
            expanded = expanded,
            onExpandedChange = { if (!it) onDismissRequest() },
            popover = content,
            modifier = modifier,
            width = 280.dp,
            align = MochiAlign.Start,
            contentPadding = PaddingValues(vertical = 8.dp),
            anchor = { Box(Modifier.size(1.dp)) },
        )
    }
}

@Composable
private fun TabIcon(
    item: MochiNavigationBarItem,
    icon: ImageVector,
    tint: Color,
) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .testTag(item.tag),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = item.label,
            tint = tint,
        )
    }
}

private fun MochiButtonKind.toMochiStyle(): MochiButtonStyle = when (this) {
    MochiButtonKind.Filled -> MochiButtonStyle.Filled
    MochiButtonKind.Tonal -> MochiButtonStyle.Tonal
    MochiButtonKind.Outlined -> MochiButtonStyle.Outlined
    MochiButtonKind.Text -> MochiButtonStyle.Text
    MochiButtonKind.Glass -> MochiButtonStyle.Glass
}

@Composable
private fun ButtonColors.toMochiButtonColors(style: MochiButtonStyle): MochiButtonColors {
    val fallback = MochiButtonDefaults.colors(style)
    return fallback.copy(
        container = containerColor.orFallback(fallback.container),
        content = contentColor.orFallback(fallback.content),
        disabledContainer = disabledContainerColor.orFallback(fallback.disabledContainer),
        disabledContent = disabledContentColor.orFallback(fallback.disabledContent),
    )
}

@Composable
private fun Color.orFallback(fallback: Color): Color = takeUnless { it == Color.Unspecified } ?: fallback
