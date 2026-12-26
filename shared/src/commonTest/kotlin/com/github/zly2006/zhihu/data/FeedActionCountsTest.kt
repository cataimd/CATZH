/*
 * Zhihu++ - Free & Ad-Free Zhihu client for all platforms.
 * Copyright (C) 2026, zly2006 <i@zly2006.me>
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

package com.github.zly2006.zhihu.data

import kotlin.test.Test
import kotlin.test.assertEquals

class FeedActionCountsTest {
    @Test
    fun parsesLegacyDetailsCountsWhenFeedAndFieldsAreMissing() {
        val item = FeedDisplayItem(
            title = "旧缓存卡片",
            summary = null,
            details = "896 赞同 · 266 评论 · 手机版推荐",
            feed = null,
        )

        val counts = item.resolveFeedActionCounts()

        assertEquals(896, counts.voteUpCount)
        assertEquals(null, counts.favoriteCount)
        assertEquals(266, counts.commentCount)
    }

    @Test
    fun usesAvailableFieldsAndFallsBackForTheMissingFavoriteCount() {
        val item = FeedDisplayItem(
            title = "仅赞同和评论的移动版推荐",
            summary = null,
            details = "896 赞同 · 266 评论",
            feed = null,
            voteUpCount = 1000,
        )

        val counts = item.resolveFeedActionCounts()

        assertEquals(1000, counts.voteUpCount)
        assertEquals(null, counts.favoriteCount)
        assertEquals(266, counts.commentCount)
    }

    @Test
    fun parsesCompactChineseCountsFromDetails() {
        val item = FeedDisplayItem(
            title = "带万的旧详情",
            summary = null,
            details = "3.3 万赞同 · 2.1 万收藏 · 896 评论",
            feed = null,
        )

        val counts = item.resolveFeedActionCounts()

        assertEquals(33_000, counts.voteUpCount)
        assertEquals(21_000, counts.favoriteCount)
        assertEquals(896, counts.commentCount)
    }
}
