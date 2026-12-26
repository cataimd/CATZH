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

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.ui.unit.IntOffset

/**
 * Mochi IosPush 风格的页面侧推与视差参数。
 *
 * Jetpack Navigation 的根/详情 NavHost 仍负责预测性返回，这里只替换它们默认的页面转场：
 * 新页从尾部全幅进入，旧页向左视差退让约 30%，返回方向对称反向。真正的 MochiNavHost
 * source morph（一镜到底）需要把整棵路由迁到 MochiNavigator，不能用 Jetpack NavHost 模拟；
 * 这个 helper 是做不到 source morph 时的门面转场。
 */
private fun mochiPageSpec(): SpringSpec<IntOffset> = spring(
    dampingRatio = 1f,
    stiffness = 380f,
)

internal fun mochiPushEnter(): EnterTransition =
    slideInHorizontally(animationSpec = mochiPageSpec()) { it }

internal fun mochiPushExit(): ExitTransition =
    slideOutHorizontally(animationSpec = mochiPageSpec()) { -it / 3 }

internal fun mochiPopEnter(): EnterTransition =
    slideInHorizontally(animationSpec = mochiPageSpec()) { -it / 3 }

internal fun mochiPopExit(): ExitTransition =
    slideOutHorizontally(animationSpec = mochiPageSpec()) { it }
