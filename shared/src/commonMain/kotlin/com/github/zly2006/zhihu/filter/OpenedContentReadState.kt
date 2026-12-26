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

package com.github.zly2006.zhihu.filter

import androidx.compose.runtime.mutableStateMapOf
import com.github.zly2006.zhihu.viewmodel.filter.getContentFilterDatabase

/**
 * 进程内可观察的“已打开内容”集合。
 *
 * 数据源沿用已有的 content_open_events 表（不是推荐曝光记录）：首次进入主壳时加载，
 * 之后每次 recordOpenEvent 或 FeedCard 点击都会立即写入，列表里的已读标题因此可以实时变灰。
 */
object OpenedContentReadState {
    private val readKeys = mutableStateMapOf<String, Boolean>()
    private var loaded = false

    fun keyOf(identity: TrackedContentIdentity): String = "${identity.type}:${identity.id}"

    fun isRead(key: String): Boolean = readKeys[key] == true

    fun markRead(key: String) {
        if (key.isNotEmpty()) readKeys[key] = true
    }

    suspend fun ensureLoaded() {
        if (loaded) return
        val result = runCatching {
            getContentFilterDatabase().contentOpenEventDao().getAllOpenedReadKeys()
        }
        if (result.isSuccess) {
            result.getOrThrow().forEach { readKeys[it] = true }
            loaded = true
        }
    }
}
