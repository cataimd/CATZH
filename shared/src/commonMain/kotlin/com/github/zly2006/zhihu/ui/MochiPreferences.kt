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

package com.github.zly2006.zhihu.ui

/** 首页右下角“创作”加号是否显示。 */
const val SHOW_CREATE_FAB_PREFERENCE_KEY = "showCreateFab"

/** 首页及信息流/搜索页的可拖动刷新按钮是否显示。 */
const val SHOW_REFRESH_FAB_PREFERENCE_KEY = "showRefreshFab"

/** 是否隐藏主壳的全部底部导航栏。 */
const val HIDE_BOTTOM_NAVIGATION_BAR_PREFERENCE_KEY = "hideBottomNavigationBar"

/** 信息流与搜索结果使用线条分隔，而不是 Mochi 卡片色块。 */
const val LINE_SEPARATED_LIST_PREFERENCE_KEY = "lineSeparatedList"

/** 打开过的回答、文章、问题在列表中是否将整个标题显示为灰色。 */
const val READ_TITLE_GRAY_PREFERENCE_KEY = "readTitleGray"

/** 底部导航栏的账号项是否使用账号头像（显示为“我的”）。 */
const val BOTTOM_ACCOUNT_AVATAR_PREFERENCE_KEY = "bottomAccountAvatar"

/** 回答页是否把同一问题下的更多回答连续渲染在同一滚动页中。 */
const val CONTINUOUS_ANSWERS_PREFERENCE_KEY = "continuousAnswers"

/** 文章底部操作栏使用贴底栏（true）还是悬浮胶囊（false）。 */
const val ARTICLE_BOTTOM_BAR_DOCKED_PREFERENCE_KEY = "articleBottomBarDocked"
