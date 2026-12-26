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

package com.github.zly2006.zhihu.ui.article

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.abs

@Stable
internal class ArticleTopBarState {
    var offsetPx by mutableFloatStateOf(0f)
    var heightPx by mutableFloatStateOf(0f)
    internal var previousScrollValue: Int = 0
    internal var isSnapping: Boolean = false
}

@Composable
internal fun rememberArticleTopBarState(
    scrollState: ScrollState,
    autoHide: Boolean,
): ArticleTopBarState {
    val state = remember { ArticleTopBarState() }

    LaunchedEffect(autoHide) {
        if (!autoHide) state.offsetPx = 0f
    }
    LaunchedEffect(scrollState, autoHide) {
        // 普通 collect 直接写 Float 状态，不在每个滚动像素上启动/取消协程或走 Animatable.snapTo。
        snapshotFlow { scrollState.value }.collect { currentScroll ->
            if (!state.isSnapping) {
                val delta = currentScroll - state.previousScrollValue
                if (currentScroll == 0) {
                    state.offsetPx = 0f
                } else if (autoHide && state.heightPx > 0f) {
                    val deltaBasedOffset = (state.offsetPx - delta).coerceIn(-state.heightPx, 0f)
                    val distanceFromBottom = (scrollState.maxValue - currentScroll).coerceAtLeast(0)
                    state.offsetPx = if (distanceFromBottom < state.heightPx.toInt()) {
                        val distanceBasedOffset = (-distanceFromBottom.toFloat()).coerceIn(-state.heightPx, 0f)
                        maxOf(distanceBasedOffset, deltaBasedOffset)
                    } else {
                        deltaBasedOffset
                    }
                }
            }
            state.previousScrollValue = currentScroll
        }
    }

    LaunchedEffect(scrollState, autoHide) {
        snapshotFlow { scrollState.isScrollInProgress }.collectLatest { isScrollInProgress ->
            if (isScrollInProgress) return@collectLatest
            val target = if (autoHide && state.heightPx > 0f) {
                if (abs(state.offsetPx) > state.heightPx / 2) -state.heightPx else 0f
            } else {
                state.offsetPx
            }
            if (target != state.offsetPx) {
                try {
                    state.isSnapping = true
                    // This collector observes ScrollState.isScrollInProgress. Mutating that same
                    // ScrollState while settling would restart the flow and trap input dispatch
                    // in a cancellation loop, so snapping is limited to the app bar itself.
                    val animation = Animatable(state.offsetPx)
                    animation.animateTo(target, tween(150)) {
                        state.offsetPx = value
                    }
                } finally {
                    state.isSnapping = false
                }
            }
        }
    }

    return state
}
