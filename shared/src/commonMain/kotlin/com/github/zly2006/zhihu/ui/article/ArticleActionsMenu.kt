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

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterCenterFocus
import androidx.compose.material.icons.filled.GetApp
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import com.github.zly2006.zhihu.account.rememberZhihuAccountStore
import com.github.zly2006.zhihu.navigation.Article
import com.github.zly2006.zhihu.navigation.ArticleType
import com.github.zly2006.zhihu.navigation.LocalNavigator
import com.github.zly2006.zhihu.navigation.WriteAnswer
import com.github.zly2006.zhihu.theme.ReaderColors
import com.github.zly2006.zhihu.theme.ThemeManager
import com.github.zly2006.zhihu.ui.articleActionText
import com.github.zly2006.zhihu.ui.components.MochiSettingsRow
import com.github.zly2006.zhihu.ui.components.MochiSettingsSection
import com.github.zly2006.zhihu.ui.components.MochiSettingsSheet
import com.github.zly2006.zhihu.ui.components.ShareAction
import com.github.zly2006.zhihu.ui.components.rememberShareActionExecutor
import com.github.zly2006.zhihu.ui.rememberArticleBrowserOpener
import com.github.zly2006.zhihu.viewmodel.ArticleViewModel
import kotlinx.coroutines.launch

@Composable
internal fun voteUpNeutralContent() = MaterialTheme.colorScheme.primary

/** 中性操作胶囊在浅色阅读页用知乎式浅灰，深色模式继续跟随主题。 */
@Composable
internal fun neutralActionContainerColor() =
    if (ThemeManager.isDarkTheme()) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        ReaderColors.NeutralActionContainer
    }

@Composable
internal fun neutralActionContentColor() =
    if (ThemeManager.isDarkTheme()) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        ReaderColors.NeutralActionContent
    }

@Composable
internal fun voteUpActiveButtonColors() = ButtonDefaults.buttonColors(
    containerColor = voteUpNeutralContent(),
    contentColor = MaterialTheme.colorScheme.onPrimary,
)

@Composable
internal fun voteUpNeutralButtonColors() = ButtonDefaults.buttonColors(
    containerColor = neutralActionContainerColor(),
    contentColor = neutralActionContentColor(),
)

/**
 * 文章页“更多”操作。按钮在右上角，弹出内容使用原生 MochiSheet + MochiSettingsRow，
 * 不再用自绘 Surface 按钮或 Material 底部面板。
 */
@Composable
fun ArticleActionsMenu(
    article: Article,
    viewModel: ArticleViewModel,
    showMenu: Boolean,
    onDismissRequest: () -> Unit,
    onExportRequest: () -> Unit,
    onSetImmersiveDoubleTap: () -> Unit = {},
) {
    val navigator = LocalNavigator.current
    val accounts by rememberZhihuAccountStore().accountsState.collectAsState()
    val openArticleInBrowser = rememberArticleBrowserOpener()
    val executeShareAction = rememberShareActionExecutor()
    val coroutineScope = rememberCoroutineScope()

    val shareText = articleActionText(
        article = article,
        questionId = viewModel.questionId,
        title = viewModel.title,
        authorName = viewModel.authorName,
    )
    val ownAnswer = article.type == ArticleType.Answer &&
        accounts.session.login &&
        viewModel.authorId.isNotBlank() &&
        accounts.session.profile?.id == viewModel.authorId &&
        viewModel.questionId > 0

    MochiSettingsSheet(
        show = showMenu,
        title = "更多",
        onDismissRequest = onDismissRequest,
    ) {
        if (showMenu) {
            if (ownAnswer) {
                MochiSettingsSection(header = "作者操作") {
                    MochiSettingsRow(
                        title = "编辑回答",
                        leading = {
                            Icon(Icons.Filled.Edit, contentDescription = null)
                        },
                        onClick = {
                            onDismissRequest()
                            navigator.onNavigate(
                                WriteAnswer(
                                    questionId = viewModel.questionId,
                                    questionTitle = viewModel.title,
                                ),
                            )
                        },
                    )
                }
            }

            MochiSettingsSection(header = "文章操作") {
                MochiSettingsRow(
                    title = "分享",
                    leading = {
                        Icon(Icons.Filled.Share, contentDescription = null)
                    },
                    onClick = {
                        onDismissRequest()
                        executeShareAction(ShareAction.Share, article, shareText)
                    },
                )
                MochiSettingsRow(
                    title = "复制链接",
                    leading = {
                        Icon(Icons.Filled.ContentCopy, contentDescription = null)
                    },
                    onClick = {
                        onDismissRequest()
                        executeShareAction(ShareAction.CopyLink, article, shareText)
                    },
                )
                MochiSettingsRow(
                    title = "分享 Markdown 正文",
                    leading = {
                        Icon(Icons.Filled.Share, contentDescription = null)
                    },
                    onClick = {
                        onDismissRequest()
                        executeShareAction(ShareAction.DirectShare, article, viewModel.convertToMarkdown())
                    },
                )
                MochiSettingsRow(
                    title = "导出文章",
                    subtitle = "Markdown、图片、HTML、PDF",
                    leading = {
                        Icon(Icons.Filled.GetApp, contentDescription = null)
                    },
                    onClick = {
                        onDismissRequest()
                        onExportRequest()
                    },
                )
                MochiSettingsRow(
                    title = "在电脑打开",
                    leading = {
                        Icon(Icons.Outlined.DesktopWindows, contentDescription = null)
                    },
                    onClick = {
                        coroutineScope.launch {
                            openArticleInBrowser(article)
                            onDismissRequest()
                        }
                    },
                )
            }

            MochiSettingsSection(header = "阅读") {
                MochiSettingsRow(
                    title = "进入沉浸式",
                    leading = {
                        Icon(Icons.Filled.FilterCenterFocus, contentDescription = null)
                    },
                    onClick = {
                        onDismissRequest()
                        onSetImmersiveDoubleTap()
                    },
                )
            }
        }
    }
}
