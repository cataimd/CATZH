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
import androidx.compose.foundation.gestures.BringIntoViewSpec
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.abs

@Stable
internal class ArticleBottomBarState {
    var offsetPx by mutableFloatStateOf(0f)
    var heightPx by mutableFloatStateOf(0f)
    var isScrollingUp: Boolean = false
    var showSlot by mutableStateOf(false)
        internal set
    internal var navigationBarHeightPx by mutableFloatStateOf(0f)
    internal var previousDirectionScrollValue: Int = 0
    internal var previousOffsetScrollValue: Int = 0
    internal var isSnapping: Boolean = false

    val obscuredHeightPx by derivedStateOf {
        val visibleHeight = if (showSlot) {
            (heightPx - offsetPx).coerceIn(0f, heightPx)
        } else {
            0f
        }
        navigationBarHeightPx + visibleHeight
    }
}

@Composable
internal fun rememberArticleBottomBarState(
    scrollState: ScrollState,
    autoHide: Boolean,
    scrollDeltaThreshold: Float,
    showSlot: Boolean,
    navigationBarHeightPx: Float,
): ArticleBottomBarState {
    val state = remember { ArticleBottomBarState() }

    SideEffect {
        state.showSlot = showSlot
        state.navigationBarHeightPx = navigationBarHeightPx
    }
    LaunchedEffect(autoHide) {
        if (!autoHide) state.offsetPx = 0f
    }
    LaunchedEffect(scrollState, autoHide) {
        snapshotFlow { scrollState.value }.collect { currentScroll ->
            if (abs(currentScroll - state.previousDirectionScrollValue) > scrollDeltaThreshold) {
                state.isScrollingUp = currentScroll < state.previousDirectionScrollValue
                state.previousDirectionScrollValue = currentScroll
            }

            if (!state.isSnapping) {
                val delta = currentScroll - state.previousOffsetScrollValue
                if (currentScroll == 0) {
                    state.offsetPx = 0f
                } else if (autoHide && state.heightPx > 0f) {
                    val deltaBasedOffset = (state.offsetPx + delta).coerceIn(0f, state.heightPx)
                    val distanceFromBottom = (scrollState.maxValue - currentScroll).coerceAtLeast(0)
                    state.offsetPx = if (distanceFromBottom < state.heightPx.toInt()) {
                        val distanceBasedOffset = distanceFromBottom.toFloat().coerceIn(0f, state.heightPx)
                        minOf(distanceBasedOffset, deltaBasedOffset)
                    } else {
                        deltaBasedOffset
                    }
                }
            }
            state.previousOffsetScrollValue = currentScroll
        }
    }

    LaunchedEffect(scrollState, autoHide) {
        snapshotFlow { scrollState.isScrollInProgress }.collectLatest { isScrollInProgress ->
            if (isScrollInProgress) return@collectLatest
            val target = if (autoHide && state.heightPx > 0f) {
                if (state.offsetPx > state.heightPx / 2) state.heightPx else 0f
            } else {
                state.offsetPx
            }
            if (target != state.offsetPx) {
                try {
                    state.isSnapping = true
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

@Composable
internal fun rememberBottomBarAvoidingBringIntoViewSpec(
    obscuredBottomPx: () -> Float,
): BringIntoViewSpec {
    val density = LocalDensity.current
    return remember {
        object : BringIntoViewSpec {
            override fun calculateScrollDistance(
                offset: Float,
                size: Float,
                containerSize: Float,
            ): Float {
                val effectiveContainerSize = (containerSize - obscuredBottomPx()).coerceAtLeast(0f)
                val effectiveContainerTop = density.run { 110.dp.toPx() }
                val trailingEdge = offset + size
                return when {
                    offset >= effectiveContainerTop && trailingEdge <= effectiveContainerSize -> 0f
                    offset < effectiveContainerTop && trailingEdge > effectiveContainerSize -> 0f
                    abs(offset) < abs(trailingEdge + effectiveContainerTop - effectiveContainerSize) -> {
                        offset - effectiveContainerTop
                    }
                    else -> trailingEdge + effectiveContainerTop - effectiveContainerSize
                }
            }
        }
    }
}
