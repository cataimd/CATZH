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

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.zly2006.zhihu.theme.AppSpacing
import coil3.compose.AsyncImage
import com.github.zly2006.zhihu.data.Collection
import com.github.zly2006.zhihu.data.CollectionResponse
import com.github.zly2006.zhihu.data.VoteUpState
import com.github.zly2006.zhihu.data.ZhihuJson
import com.github.zly2006.zhihu.markdown.RenderMarkdown
import com.github.zly2006.zhihu.navigation.Article
import com.github.zly2006.zhihu.platform.rememberUserMessageSink
import com.github.zly2006.zhihu.ui.AnswerEndorsementChip
import com.github.zly2006.zhihu.ui.components.CollectionDialogComponent
import com.github.zly2006.zhihu.ui.components.AppIconButton
import com.github.zly2006.zhihu.ui.components.AppTextButton
import com.github.zly2006.zhihu.ui.components.AuthorBadge
import com.github.zly2006.zhihu.ui.components.CommentScreenComponent
import com.github.zly2006.zhihu.util.formatCompactCount
import com.github.zly2006.zhihu.util.raiseForStatus
import com.github.zly2006.zhihu.viewmodel.ArticleViewModel.CachedAnswerContent
import com.github.zly2006.zhihu.viewmodel.ZhihuApiEnvironment
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * 回答页“同屏展示”追加的后续回答。
 *
 * 采用知乎原版式回答卡：作者头、赞同人数、可收起的正文、底部三角号操作栏。
 * 点头像/作者/收藏/更多都不强制跳转：投票、评论、收藏夹和分享直接在当前回答操作。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun InlineAnswersSection(
    answers: List<CachedAnswerContent>,
    isLoading: Boolean,
    canLoadMore: Boolean,
    onLoadMore: () -> Unit,
    onOpenAnswer: (Article) -> Unit,
    onVote: (CachedAnswerContent, VoteUpState) -> Unit,
    environment: ZhihuApiEnvironment,
    useTiqianMarkdown: Boolean,
) {
    if (answers.isEmpty() && !isLoading) return

    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        if (answers.isNotEmpty()) {
            Text(
                text = "更多回答",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = AppSpacing.Space16, bottom = AppSpacing.Space8),
            )
        }

        answers.forEach { cached ->
            key(cached.article.id) {
                InlineAnswer(
                    cached = cached,
                    onOpenAnswer = onOpenAnswer,
                    onVote = onVote,
                    environment = environment,
                    useTiqianMarkdown = useTiqianMarkdown,
                )
            }
        }

        if (isLoading) {
            AnswerLoadingSkeleton(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = AppSpacing.Space16, bottom = AppSpacing.Space8)
                    .semantics { contentDescription = "正在加载更多回答" },
            )
        } else if (canLoadMore) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.Center,
            ) {
                AppTextButton(
                    onClick = onLoadMore,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = "加载更多回答",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InlineAnswer(
    cached: CachedAnswerContent,
    onOpenAnswer: (Article) -> Unit,
    onVote: (CachedAnswerContent, VoteUpState) -> Unit,
    environment: ZhihuApiEnvironment,
    useTiqianMarkdown: Boolean,
) {
    var expanded by rememberSaveable(cached.article.id) { mutableStateOf(true) }
    var showComments by rememberSaveable(cached.article.id) { mutableStateOf(false) }
    var showFavoriteSheet by rememberSaveable(cached.article.id) { mutableStateOf(false) }
    var isFavorited by rememberSaveable(cached.article.id) { mutableStateOf(cached.isFavorited) }
    var favoriteCollections by remember(cached.article.id) { mutableStateOf<List<Collection>>(emptyList()) }
    val userMessages = rememberUserMessageSink()
    val coroutineScope = rememberCoroutineScope()

    suspend fun fetchFavoriteCollections(): List<Collection> {
        val jojo = environment.fetchJson(
            "https://api.zhihu.com/collections/contents/answer/${cached.article.id}?limit=50",
            "",
        ) ?: return emptyList()
        return ZhihuJson.decodeJson<CollectionResponse>(jojo).data
    }

    fun applyFavoriteCollections(data: List<Collection>) {
        val nowFavorited = data.any { it.isFavorited }
        favoriteCollections = data
        isFavorited = nowFavorited
    }

    fun loadFavoriteCollections() {
        coroutineScope.launch {
            try {
                applyFavoriteCollections(fetchFavoriteCollections())
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                userMessages.showShortMessage("收藏夹加载失败: ${error.message}")
            }
        }
    }

    fun toggleFavorite(collection: Collection) {
        coroutineScope.launch {
            try {
                val action = if (collection.isFavorited) "remove" else "add"
                environment.put(
                    "https://api.zhihu.com/collections/contents/answer/${cached.article.id}",
                ) {
                    contentType(ContentType.Application.FormUrlEncoded)
                    setBody("${action}_collections=${collection.id}")
                }.raiseForStatus()
                applyFavoriteCollections(fetchFavoriteCollections())
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                userMessages.showShortMessage("收藏操作失败: ${error.message}")
            }
        }
    }

    fun createFavoriteCollection(title: String, description: String, isPublic: Boolean) {
        coroutineScope.launch {
            try {
                environment.post("https://www.zhihu.com/api/v4/collections") {
                    contentType(ContentType.Application.Json)
                    setBody(
                        buildJsonObject {
                            put("title", title)
                            put("description", description)
                            put("is_public", isPublic)
                        },
                    )
                }.raiseForStatus()
                loadFavoriteCollections()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                userMessages.showShortMessage("新建收藏夹失败: ${error.message}")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = AppSpacing.Space16, bottom = AppSpacing.Space8),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenAnswer(cached.article) },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (cached.authorAvatarUrl.isNotBlank()) {
                AsyncImage(
                    model = cached.authorAvatarUrl,
                    contentDescription = "作者头像",
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape),
                )
                Spacer(Modifier.width(8.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = cached.authorName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    cached.authorBadge?.let { badge ->
                        Spacer(Modifier.width(4.dp))
                        AuthorBadge(badge = badge)
                    }
                }
                if (cached.authorBio.isNotBlank()) {
                    Text(
                        text = cached.authorBio,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            AppIconButton(
                onClick = { expanded = !expanded },
                modifier = Modifier.size(32.dp),
            ) {
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expanded) "收起回答" else "展开回答",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (expanded) {
            if (cached.voteUpCount > 0) {
                Spacer(Modifier.height(AppSpacing.Space8))
                Text(
                    text = "${formatCompactCount(cached.voteUpCount)} 人赞同了该回答",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (cached.endorsements.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    cached.endorsements.forEach { endorsement ->
                        AnswerEndorsementChip(endorsement)
                    }
                }
            }
            if (cached.content.isNotBlank()) {
                Spacer(Modifier.height(AppSpacing.Space16))
                RenderMarkdown(
                    html = cached.content,
                    modifier = Modifier,
                    selectable = true,
                    useTiqianRenderer = useTiqianMarkdown,
                    enableScroll = false,
                    header = {},
                    footer = {},
                )
            }
            Spacer(Modifier.height(AppSpacing.Space16))
        }

        ZhihuAnswerActionBar(
            voteUpState = cached.voteUpState,
            voteUpCount = cached.voteUpCount,
            commentCount = cached.commentCount,
            isFavorited = isFavorited,
            onVoteUp = { onVote(cached, VoteUpState.Up) },
            onVoteDown = { onVote(cached, VoteUpState.Down) },
            onFavorite = { showFavoriteSheet = true },
            onComments = { showComments = true },
            favoriteContentDescription = "收藏",
        )
        Spacer(Modifier.height(8.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }

    if (showComments) {
        CommentScreenComponent(
            showComments = true,
            onDismiss = { showComments = false },
            content = cached.article,
        )
    }

    CollectionDialogComponent(
        showDialog = showFavoriteSheet,
        onDismiss = { showFavoriteSheet = false },
        collections = favoriteCollections,
        onLoadCollections = { loadFavoriteCollections() },
        onToggleFavorite = { collection -> toggleFavorite(collection) },
        onCreateCollection = { title, description, isPublic ->
            createFavoriteCollection(title, description, isPublic)
        },
    )
}
