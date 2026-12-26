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

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.network.NetworkHeaders
import coil3.network.httpHeaders
import coil3.request.ImageRequest
import com.github.zly2006.zhihu.data.DataHolder
import com.github.zly2006.zhihu.data.Feed
import com.github.zly2006.zhihu.data.FeedActionCounts
import com.github.zly2006.zhihu.data.FeedDisplayItem
import com.github.zly2006.zhihu.data.navDestination
import com.github.zly2006.zhihu.data.officialBadge
import com.github.zly2006.zhihu.data.prepareNavigation
import com.github.zly2006.zhihu.data.resolveFeedActionCounts
import com.github.zly2006.zhihu.data.sourceLabel
import com.github.zly2006.zhihu.data.target
import com.github.zly2006.zhihu.filter.ContentOpenEventSupport
import com.github.zly2006.zhihu.filter.OpenedContentReadState
import com.github.zly2006.zhihu.navigation.Article
import com.github.zly2006.zhihu.navigation.LocalNavigator
import com.github.zly2006.zhihu.navigation.NavDestination
import com.github.zly2006.zhihu.platform.UserMessageDuration
import com.github.zly2006.zhihu.platform.rememberSettingsStore
import com.github.zly2006.zhihu.platform.rememberUserMessageSink
import com.github.zly2006.zhihu.ui.LINE_SEPARATED_LIST_PREFERENCE_KEY
import com.github.zly2006.zhihu.ui.READ_TITLE_GRAY_PREFERENCE_KEY
import com.github.zly2006.zhihu.ui.LocalSelectedContentDestination
import com.github.zly2006.zhihu.ui.rememberObservedSetting
import com.github.zly2006.zhihu.ui.mochi.LocalMochiWidgets
import com.github.zly2006.zhihu.util.formatCompactCount
import com.github.zly2006.zhihu.util.parseEmphasizedHtmlText
import org.jetbrains.compose.resources.painterResource
import catzh.shared.generated.resources.Res
import catzh.shared.generated.resources.ic_vote_up_outline_24dp

/**
 * 信息流卡片。
 *
 * 安卓端使用原生 Mochi 卡片，标题、摘要、作者、徽章、缩略图与更多菜单保持原有数据来源和点击行为。
 */
@Composable
fun FeedCard(
    item: FeedDisplayItem,
    modifier: Modifier = Modifier,
    readingQueueSourceId: String? = null,
    maxHeight: Dp = 240.dp,
    thumbnailUrl: String? = null,
    horizontalPadding: Dp = 16.dp,
    menuItems: (@Composable ColumnScope.(dismissMenu: () -> Unit) -> Unit)? = null,
    showSourceLabel: Boolean = false,
    onClick: ((item: FeedDisplayItem, destination: NavDestination?) -> Unit)? = null,
) {
    val navigator = LocalNavigator.current
    val uriHandler = LocalUriHandler.current
    val userMessages = rememberUserMessageSink()
    val selectedDestination = LocalSelectedContentDestination.current
    val settings = rememberSettingsStore()
    val lineSeparatedList by rememberObservedSetting(settings, LINE_SEPARATED_LIST_PREFERENCE_KEY) {
        getBoolean(LINE_SEPARATED_LIST_PREFERENCE_KEY, false)
    }
    val grayReadTitles by rememberObservedSetting(settings, READ_TITLE_GRAY_PREFERENCE_KEY) {
        getBoolean(READ_TITLE_GRAY_PREFERENCE_KEY, true)
    }
    var showMenu by remember { mutableStateOf(false) }
    val imageContext = LocalPlatformContext.current
    val thumbnailModel = remember(imageContext, thumbnailUrl) {
        thumbnailUrl?.takeIf { it.isNotBlank() }?.let {
            ImageRequest
                .Builder(imageContext)
                .data(it)
                .httpHeaders(NetworkHeaders.Builder().set("User-Agent", "Mozilla/5.0").build())
                .build()
        }
    }
    val destination = remember(item) { item.navDestination }
    val pinImages = remember(item) {
        (item.feed?.target as? Feed.PinTarget)
            ?.content
            ?.filterIsInstance<DataHolder.Pin.ContentImage>()
            .orEmpty()
    }
    val isSelected = destination != null && destination == selectedDestination
    val selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer
    val selectedContentColor = MaterialTheme.colorScheme.onSecondaryContainer
    val feedPrimaryColor = if (isSelected) selectedContentColor else MaterialTheme.colorScheme.onSurface
    val feedSecondaryColor = if (isSelected) selectedContentColor else MaterialTheme.colorScheme.onSurfaceVariant
    val feedAccentColor = if (isSelected) selectedContentColor else MaterialTheme.colorScheme.primary
    val readKeys = remember(item, destination) {
        buildList {
            val readKey = destination
                ?.let(ContentOpenEventSupport::toTrackedContentIdentity)
                ?.let(OpenedContentReadState::keyOf)
            if (readKey != null) add(readKey)
            if (destination is Article && destination.questionId != 0L) {
                add("question:${destination.questionId}")
            }
        }
    }
    val isReadTitle = grayReadTitles && readKeys.any(OpenedContentReadState::isRead)
    val readTitleColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
    val titleTextColor = when {
        isSelected -> selectedContentColor
        isReadTitle -> readTitleColor
        else -> MaterialTheme.colorScheme.onSurface
    }
    val titleEmphasisColor = when {
        isSelected -> selectedContentColor
        isReadTitle -> readTitleColor
        else -> MaterialTheme.colorScheme.primary
    }
    // 列表滚动/选择时避免反复解析标题 HTML。
    val titleText = remember(item.title, titleEmphasisColor) {
        parseEmphasizedHtmlText(item.title, titleEmphasisColor)
    }
    val summaryEmphasisColor = if (isSelected) feedSecondaryColor else MaterialTheme.colorScheme.primary
    // 同理缓存摘要解析，减少滚动时的分配。
    val summaryText = remember(item.summary, summaryEmphasisColor) {
        item.summary?.let { parseEmphasizedHtmlText(it, summaryEmphasisColor) }
    }
    val feedSourceLabel = item.feed?.sourceLabel?.takeIf { it.isNotBlank() }
    val trailingLabel = if (item.isFiltered) {
        null
    } else {
        item.recommendationLabel
            ?: inferRecommendationLabel(item.details)
            ?: feedSourceLabel?.takeIf { !showSourceLabel }
    }
    val detailsWithoutTrailingLabel = remember(item.details, trailingLabel) {
        stripRecommendationLabel(item.details, trailingLabel)
    }
    val recommendationShareText = remember(destination) { destination?.let { getShareText(it) } }
    // “手机版推荐”这类推荐来源可点开推荐面板；普通推荐来源保持纯文字。
    val canRecommend = trailingLabel?.contains("推荐") == true && recommendationShareText != null
    var showRecommendSheet by remember { mutableStateOf(false) }
    // 旧首页缓存没有新字段时，从 details / Feed.target 推导计数，避免返回后图标消失。
    val actionCounts = remember(item) { item.resolveFeedActionCounts() }
    val performClick: (FeedDisplayItem) -> Unit = { clickedItem ->
        val destination = clickedItem.prepareNavigation(readingQueueSourceId)
        destination
            ?.let(ContentOpenEventSupport::toTrackedContentIdentity)
            ?.let(OpenedContentReadState::keyOf)
            ?.let(OpenedContentReadState::markRead)
        if (destination is Article && destination.questionId != 0L) {
            OpenedContentReadState.markRead("question:${destination.questionId}")
        }
        if (onClick != null) {
            onClick(clickedItem, destination)
        } else {
            destination?.let(navigator.onNavigate) ?: run {
                if (clickedItem.content?.startsWith("http") == true) {
                    uriHandler.openUri(clickedItem.content)
                } else {
                    userMessages.showMessage("暂不支持打开该内容", UserMessageDuration.Short)
                }
            }
        }
    }

    val cardContent: @Composable ColumnScope.() -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 16.dp,
                    vertical = if (lineSeparatedList) 10.dp else 16.dp,
                ),
        ) {
            if ((showSourceLabel && feedSourceLabel != null) || menuItems != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (showSourceLabel && feedSourceLabel != null) {
                        Text(
                            text = feedSourceLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = feedAccentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                    if (menuItems != null) {
                        FeedCardMenuBox(
                            showMenu = showMenu,
                            onShowMenuChange = { showMenu = it },
                            menuItems = menuItems,
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
            }

            if (item.title.isNotBlank() && !item.isFiltered) {
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 17.sp,
                        lineHeight = 23.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = titleTextColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(8.dp))
            }

            val avatarSrc = item.avatarSrc
            val authorName = item.authorName
            if (avatarSrc != null || authorName != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (avatarSrc != null) {
                        AsyncImage(
                            model = avatarSrc,
                            contentDescription = "作者头像",
                            modifier = Modifier
                                .clip(CircleShape)
                                .size(20.dp),
                        )
                        if (authorName != null) Spacer(Modifier.width(8.dp))
                    }
                    if (authorName != null) {
                        Text(
                            text = authorName,
                            style = MaterialTheme.typography.labelMedium,
                            color = feedPrimaryColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    val authorBadge = item.authorBadgeV2.officialBadge()
                    if (authorBadge?.isUsefulInList == true) {
                        Spacer(Modifier.width(4.dp))
                        AuthorBadge(authorBadge, compact = true)
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    summaryText?.takeIf { it.isNotBlank() }?.let { summary ->
                        Text(
                            text = summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = feedSecondaryColor,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    PinFeedImages(
                        images = if (item.isFiltered) emptyList() else pinImages,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
                if (thumbnailModel != null && !item.isFiltered) {
                    AsyncImage(
                        model = thumbnailModel,
                        contentDescription = "缩略图",
                        modifier = Modifier
                            .size(width = 104.dp, height = 72.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop,
                    )
                }
            }

            val hasActionCounts = !item.isFiltered && actionCounts.hasAny
            if (hasActionCounts) {
                Spacer(Modifier.height(8.dp))
                FeedCardActionRow(
                    actionCounts = actionCounts,
                    trailingLabel = trailingLabel,
                    recommendationEnabled = canRecommend,
                    onRecommendClick = { showRecommendSheet = true },
                    color = feedSecondaryColor,
                )
            } else if (detailsWithoutTrailingLabel.isNotBlank() || trailingLabel != null) {
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (detailsWithoutTrailingLabel.isNotBlank()) {
                        Text(
                            text = detailsWithoutTrailingLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = feedSecondaryColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                    if (trailingLabel != null) {
                        FeedRecommendationLabel(
                            label = trailingLabel,
                            enabled = canRecommend,
                            onClick = { showRecommendSheet = true },
                            color = feedSecondaryColor,
                        )
                    }
                }
            }

            if (showRecommendSheet && canRecommend && destination != null && recommendationShareText != null) {
                FeedRecommendSheet(
                    destination = destination,
                    shareText = recommendationShareText,
                    sourceLabel = trailingLabel,
                    onDismiss = { showRecommendSheet = false },
                )
            }
        }
    }

    if (lineSeparatedList) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(
                    if (isSelected) selectedContainerColor else MaterialTheme.colorScheme.background,
                ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { selected = isSelected }
                    .clickable { performClick(item) },
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    cardContent()
                }
            }
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = horizontalPadding),
                color = MaterialTheme.colorScheme.outlineVariant,
                thickness = 0.5.dp,
            )
        }
        return
    }

    val mochi = LocalMochiWidgets.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .semantics { selected = isSelected }
            .padding(horizontal = horizontalPadding, vertical = 6.dp),
    ) {
        if (mochi != null) {
            mochi.Card(
                modifier = Modifier.fillMaxWidth(),
                onClick = { performClick(item) },
                enabled = true,
                containerColor = if (isSelected) selectedContainerColor else null,
                contentColor = if (isSelected) selectedContentColor else null,
                content = cardContent,
            )
        } else {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { performClick(item) },
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) selectedContainerColor else MaterialTheme.colorScheme.surfaceContainer,
                    contentColor = if (isSelected) selectedContentColor else MaterialTheme.colorScheme.onSurface,
                ),
            ) {
                cardContent()
            }
        }
    }
}

@Composable
private fun FeedCardActionRow(
    actionCounts: FeedActionCounts,
    trailingLabel: String?,
    recommendationEnabled: Boolean,
    onRecommendClick: () -> Unit,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FeedActionCount(count = actionCounts.voteUpCount, color = color) {
                Icon(
                    painter = painterResource(Res.drawable.ic_vote_up_outline_24dp),
                    contentDescription = "赞同",
                    tint = color,
                    modifier = Modifier.size(18.dp),
                )
            }
            FeedActionCount(count = actionCounts.favoriteCount, color = color) {
                Icon(
                    imageVector = Icons.Filled.BookmarkBorder,
                    contentDescription = "收藏",
                    tint = color,
                    modifier = Modifier.size(18.dp),
                )
            }
            FeedActionCount(count = actionCounts.commentCount, color = color) {
                Icon(
                    imageVector = Icons.Outlined.ChatBubbleOutline,
                    contentDescription = "评论",
                    tint = color,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Spacer(Modifier.weight(1f))
        if (trailingLabel != null) {
            FeedRecommendationLabel(
                label = trailingLabel,
                enabled = recommendationEnabled,
                onClick = onRecommendClick,
                color = color,
            )
        }
    }
}

@Composable
private fun FeedActionCount(
    count: Int?,
    color: Color,
    icon: @Composable () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        icon()
        if (count != null) {
            Text(
                text = formatCompactCount(count),
                style = MaterialTheme.typography.labelMedium,
                color = color,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun FeedRecommendationLabel(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .clickable(enabled = enabled, onClickLabel = "推荐") { onClick() }
            .padding(start = 8.dp, top = 6.dp, bottom = 6.dp),
    )
}

@Composable
private fun FeedRecommendSheet(
    destination: NavDestination,
    shareText: String,
    sourceLabel: String?,
    onDismiss: () -> Unit,
) {
    val executeShareAction = rememberShareActionExecutor()
    MochiSettingsSheet(
        show = true,
        title = "推荐",
        onDismissRequest = onDismiss,
    ) {
        MochiSettingsSection(
            header = sourceLabel?.let { "推荐来源：$it" } ?: "推荐方式",
        ) {
            MochiSettingsRow(
                title = "推荐给朋友",
                subtitle = "把内容分享给好友",
                leading = {
                    Icon(Icons.Filled.Share, contentDescription = null)
                },
                onClick = {
                    onDismiss()
                    executeShareAction(ShareAction.Share, destination, shareText)
                },
            )
            MochiSettingsRow(
                title = "复制链接",
                leading = {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null)
                },
                onClick = {
                    onDismiss()
                    executeShareAction(ShareAction.CopyLink, destination, shareText)
                },
            )
        }
    }
}

private fun inferRecommendationLabel(details: String): String? {
    val candidate = details.split('·').lastOrNull()?.trim().orEmpty()
    return candidate.takeIf { it.endsWith("推荐") && it.length <= 12 }
}

private fun stripRecommendationLabel(details: String, label: String?): String {
    if (label.isNullOrBlank()) return details
    val withoutLabel = when {
        details == label -> ""
        details.endsWith("· $label") -> details.removeSuffix("· $label")
        details.endsWith("·$label") -> details.removeSuffix("·$label")
        else -> details
    }
    return withoutLabel.trim().trimEnd('·').trim()
}

@Composable
private fun FeedCardMenuBox(
    showMenu: Boolean,
    onShowMenuChange: (Boolean) -> Unit,
    menuItems: @Composable ColumnScope.(dismissMenu: () -> Unit) -> Unit,
) {
    Box {
        AppIconButton(
            onClick = { onShowMenuChange(true) },
            modifier = Modifier.size(24.dp),
        ) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "更多选项",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
        }
        if (showMenu) {
            AppDropdownMenu(
                expanded = showMenu,
                onDismissRequest = { onShowMenuChange(false) },
            ) {
                menuItems { onShowMenuChange(false) }
            }
        }
    }
}

@Composable
private fun PinFeedImages(
    images: List<DataHolder.Pin.ContentImage>,
    modifier: Modifier = Modifier,
) {
    when (images.size) {
        0 -> return
        1 -> {
            val image = images.single()
            AsyncImage(
                model = image.feedThumbnailUrl,
                contentDescription = "想法图片 1/1",
                modifier = modifier
                    .fillMaxWidth(1f / 3f)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .testTag("pin_feed_image_0"),
                contentScale = ContentScale.Crop,
            )
        }
        in 2..4 -> {
            Row(
                modifier = modifier
                    .fillMaxWidth()
                    .testTag("pin_feed_images"),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                images.forEachIndexed { index, image ->
                    PinFeedImage(
                        image = image,
                        index = index,
                        totalCount = images.size,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f),
                    )
                }
                repeat((3 - images.size).coerceAtLeast(0)) {
                    Spacer(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f),
                    )
                }
            }
        }
        else -> {
            val visibleImages = images.take(9)
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .testTag("pin_feed_images"),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                visibleImages.chunked(3).forEachIndexed { rowIndex, rowImages ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        rowImages.forEachIndexed { columnIndex, image ->
                            val index = rowIndex * 3 + columnIndex
                            PinFeedImage(
                                image = image,
                                index = index,
                                totalCount = images.size,
                                remainingCount = (images.size - 9).takeIf { index == 8 && it > 0 },
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f),
                            )
                        }
                        repeat(3 - rowImages.size) {
                            Spacer(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PinFeedImage(
    image: DataHolder.Pin.ContentImage,
    index: Int,
    totalCount: Int,
    remainingCount: Int? = null,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .testTag("pin_feed_image_$index"),
    ) {
        AsyncImage(
            model = image.feedThumbnailUrl,
            contentDescription = "想法图片 ${index + 1}/$totalCount",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        if (remainingCount != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "+$remainingCount",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        }
    }
}

internal val DataHolder.Pin.ContentImage.feedThumbnailUrl: String
    get() = thumbnail.ifBlank { url }
