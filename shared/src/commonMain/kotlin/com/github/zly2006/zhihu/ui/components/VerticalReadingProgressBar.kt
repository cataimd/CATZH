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

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private fun calculateReadingProgress(
    scrollValue: Int,
    maxValue: Int,
): Float {
    if (maxValue <= 0 || maxValue == Int.MAX_VALUE) return 0f
    return (scrollValue.toFloat() / maxValue.toFloat()).coerceIn(0f, 1f)
}

private fun calculateScrollbarThumbHeightPx(
    viewportHeightPx: Float,
    maxScrollPx: Int,
    minThumbHeightPx: Float,
): Float {
    if (viewportHeightPx <= 0f || maxScrollPx < 0 || maxScrollPx == Int.MAX_VALUE) return 0f
    val contentHeightPx = viewportHeightPx + maxScrollPx
    if (contentHeightPx <= 0f) return 0f
    val rawThumbHeight = viewportHeightPx * (viewportHeightPx / contentHeightPx)
    return rawThumbHeight.coerceIn(minThumbHeightPx, viewportHeightPx)
}

private fun calculateScrollbarThumbOffsetPx(
    progress: Float,
    viewportHeightPx: Float,
    thumbHeightPx: Float,
): Float {
    val clampedProgress = progress.coerceIn(0f, 1f)
    val trackRangePx = (viewportHeightPx - thumbHeightPx).coerceAtLeast(0f)
    return (trackRangePx * clampedProgress).coerceIn(0f, trackRangePx)
}

@Composable
fun VerticalReadingProgressBar(
    scrollState: ScrollState,
    modifier: Modifier = Modifier,
    fadeOutDelayMillis: Long = 1200L,
    minThumbHeight: Dp = 24.dp,
    trackColor: Color = Color.Unspecified,
    thumbColor: Color = Color.Unspecified,
) {
    // 只在“能否滚动/是否正在滚动”这些布尔值变化时重组；滚动位置在 Canvas 绘制阶段读取，
    // 这样上滑时不会每个像素都重组 BoxWithConstraints / 子组合。
    val hasScrollableContent = scrollState.maxValue > 0 && scrollState.maxValue != Int.MAX_VALUE
    val isScrollInProgress = scrollState.isScrollInProgress
    var shouldKeepVisible by remember { mutableStateOf(false) }
    var isDragging by remember { mutableStateOf(false) }

    LaunchedEffect(hasScrollableContent, isScrollInProgress, isDragging, fadeOutDelayMillis) {
        if (!hasScrollableContent) {
            shouldKeepVisible = false
            return@LaunchedEffect
        }
        shouldKeepVisible = true
        if (!isScrollInProgress && !isDragging) {
            delay(fadeOutDelayMillis)
            if (!isScrollInProgress && !isDragging) {
                shouldKeepVisible = false
            }
        }
    }

    val alpha by animateFloatAsState(
        targetValue = if (shouldKeepVisible) 1f else 0f,
        animationSpec = tween(durationMillis = if (shouldKeepVisible) 120 else 260),
        label = "readingProgressBarAlpha",
    )
    if (alpha <= 0f && !isDragging) return

    val resolvedTrackColor = if (trackColor == Color.Unspecified) {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    } else {
        trackColor
    }
    val resolvedThumbColor = if (thumbColor == Color.Unspecified) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.88f)
    } else {
        thumbColor
    }

    val density = LocalDensity.current
    val minThumbHeightPx = with(density) { minThumbHeight.toPx() }
    var viewportHeightPx by remember { mutableFloatStateOf(0f) }
    val scope = rememberCoroutineScope()

    val draggableState = rememberDraggableState { delta ->
        if (!isDragging || viewportHeightPx <= 0f) return@rememberDraggableState
        val maxScroll = scrollState.maxValue
        val thumbHeightPx = calculateScrollbarThumbHeightPx(
            viewportHeightPx = viewportHeightPx,
            maxScrollPx = maxScroll,
            minThumbHeightPx = minThumbHeightPx,
        )
        if (thumbHeightPx <= 0f) return@rememberDraggableState
        val maxThumbOffsetPx = (viewportHeightPx - thumbHeightPx).coerceAtLeast(0f)
        val currentOffset = calculateScrollbarThumbOffsetPx(
            progress = calculateReadingProgress(scrollState.value, maxScroll),
            viewportHeightPx = viewportHeightPx,
            thumbHeightPx = thumbHeightPx,
        )
        val newOffset = (currentOffset + delta).coerceIn(0f, maxThumbOffsetPx)
        val newProgress = if (maxThumbOffsetPx > 0f) newOffset / maxThumbOffsetPx else 0f
        scope.launch {
            scrollState.scrollTo((newProgress * maxScroll).toInt())
        }
    }

    Box(
        modifier = modifier
            .width(12.dp)
            .fillMaxHeight()
            .graphicsLayer { this.alpha = alpha }
            .onSizeChanged { viewportHeightPx = it.height.toFloat() }
            .draggable(
                state = draggableState,
                startDragImmediately = true,
                orientation = Orientation.Vertical,
                onDragStarted = { isDragging = true },
                onDragStopped = { isDragging = false },
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val viewportPx = size.height
            val maxScroll = scrollState.maxValue
            val thumbHeightPx = calculateScrollbarThumbHeightPx(
                viewportHeightPx = viewportPx,
                maxScrollPx = maxScroll,
                minThumbHeightPx = minThumbHeightPx,
            )
            if (thumbHeightPx <= 0f) return@Canvas

            val trackWidthPx = 2.dp.toPx()
            val thumbWidthPx = 4.dp.toPx()
            drawRoundRect(
                color = resolvedTrackColor,
                topLeft = Offset((size.width - trackWidthPx) / 2f, 0f),
                size = Size(trackWidthPx, viewportPx),
                cornerRadius = CornerRadius(trackWidthPx / 2f),
            )
            val progress = calculateReadingProgress(scrollState.value, maxScroll)
            val thumbOffsetPx = calculateScrollbarThumbOffsetPx(
                progress = progress,
                viewportHeightPx = viewportPx,
                thumbHeightPx = thumbHeightPx,
            )
            drawRoundRect(
                color = resolvedThumbColor,
                topLeft = Offset((size.width - thumbWidthPx) / 2f, thumbOffsetPx),
                size = Size(thumbWidthPx, thumbHeightPx),
                cornerRadius = CornerRadius(thumbWidthPx / 2f),
            )
        }
    }
}