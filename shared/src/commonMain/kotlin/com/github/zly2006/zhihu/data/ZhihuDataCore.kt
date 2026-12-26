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

package com.github.zly2006.zhihu.data

import com.fleeksoft.ksoup.Ksoup
import kotlinx.serialization.Serializable
import kotlin.math.roundToInt

@Serializable
data class FeedDisplayItem(
    val title: String,
    val summary: String?,
    val details: String,
    val feed: Feed?,
    val navDestinationJson: String? = null,
    val avatarSrc: String? = null,
    val authorName: String? = null,
    val authorBadgeV2: DataHolder.BadgeV2? = null,
    val isFiltered: Boolean = false,
    val isQualityFiltered: Boolean = false,
    val content: String? = null,
    var raw: DataHolder.Content? = null,
    /** 外部操作区由数据源直接提供的计数；为空时再从 Feed.target 推导。 */
    val voteUpCount: Int? = null,
    val favoriteCount: Int? = null,
    val commentCount: Int? = null,
    /** 例如“手机版推荐”，显示在操作区最右侧。 */
    val recommendationLabel: String? = null,
) {
    val stableKey: String
        get() = navDestinationJson
            ?: feed?.target?.stableTargetKey
            ?: "$title|${summary.orEmpty()}|$details"
}

data class FeedActionCounts(
    val voteUpCount: Int? = null,
    val favoriteCount: Int? = null,
    val commentCount: Int? = null,
) {
    val hasAny: Boolean
        get() = voteUpCount != null || favoriteCount != null || commentCount != null
}

/**
 * 外部操作区的计数可能来自新解析字段、Feed target 或旧缓存里的 details 文本。
 * Android 版推荐 footer 有时只给赞同/评论而没有收藏反应；至少要保证已有计数能显示成图标。
 */
fun FeedDisplayItem.resolveFeedActionCounts(): FeedActionCounts {
    val target = feed?.target
    val parsed = parseFeedActionCounts(details)
    val targetVoteUp = target?.feedVoteUpCount
    val targetFavorite = target?.feedFavoriteCount
    val targetComment = target?.feedCommentCount
    return FeedActionCounts(
        voteUpCount = voteUpCount ?: targetVoteUp ?: parsed.voteUpCount,
        favoriteCount = favoriteCount ?: targetFavorite?.takeIf { it > 0 } ?: parsed.favoriteCount ?: targetFavorite,
        commentCount = commentCount ?: targetComment ?: parsed.commentCount,
    )
}

private val FEED_VOTE_COUNT_REGEX = Regex("""([0-9]+(?:\.[0-9]+)?)\s*(万)?\s*(?:赞同|赞)""")
private val FEED_FAVORITE_COUNT_REGEX = Regex("""([0-9]+(?:\.[0-9]+)?)\s*(万)?\s*收藏""")
private val FEED_COMMENT_COUNT_REGEX = Regex("""([0-9]+(?:\.[0-9]+)?)\s*(万)?\s*评论""")

private fun parseFeedActionCounts(details: String): FeedActionCounts = FeedActionCounts(
    voteUpCount = findCount(FEED_VOTE_COUNT_REGEX, details),
    favoriteCount = findCount(FEED_FAVORITE_COUNT_REGEX, details),
    commentCount = findCount(FEED_COMMENT_COUNT_REGEX, details),
)

private fun findCount(pattern: Regex, details: String): Int? {
    val match = pattern.find(details) ?: return null
    val value = match.groupValues[1].toDoubleOrNull() ?: return null
    val multiplier = if (match.groupValues[2].isNotEmpty()) 10_000.0 else 1.0
    return (value * multiplier).roundToInt()
}

private val Feed.Target.feedVoteUpCount: Int?
    get() = when (this) {
        is Feed.AnswerTarget -> voteupCount.takeIf { it >= 0 }
        is Feed.ArticleTarget -> voteupCount.takeIf { it >= 0 }
        is Feed.PinTarget -> likeCount
        is Feed.VideoTarget -> voteCount.takeIf { it >= 0 }
        is Feed.QuestionTarget -> null
    }

private val Feed.Target.feedFavoriteCount: Int?
    get() = when (this) {
        is Feed.AnswerTarget -> favoriteCount
        is Feed.ArticleTarget -> favoriteCount
        is Feed.PinTarget -> favoriteCount
        is Feed.VideoTarget, is Feed.QuestionTarget -> null
    }

private val Feed.Target.feedCommentCount: Int?
    get() = when (this) {
        is Feed.AnswerTarget -> commentCount.takeIf { it >= 0 }
        is Feed.ArticleTarget -> commentCount
        is Feed.PinTarget -> commentCount
        is Feed.VideoTarget -> commentCount
        is Feed.QuestionTarget -> null
    }

private val Feed.Target.stableTargetKey: String
    get() = when (this) {
        is Feed.AnswerTarget -> "answer:$id"
        is Feed.ArticleTarget -> "article:$id"
        is Feed.QuestionTarget -> "question:$id"
        is Feed.PinTarget -> "pin:$id"
        is Feed.VideoTarget -> "video:$id"
    }

fun List<Feed>.flattenFeeds(): List<Feed> = flatMap {
    (it as? GroupFeed)?.list ?: listOf(it)
}

fun Feed.toDisplayItem(
    enableQualityFilter: Boolean = true,
    reverseBlock: Boolean = false,
    qualityFilterSettings: QualityFilterSettings = QualityFilterSettings(),
): FeedDisplayItem = when (this) {
    is CommonFeed, is FeedItemIndexGroup, is MomentsFeed, is HotListFeed, is TopicFeed -> toTargetDisplayItem(
        enableQualityFilter = enableQualityFilter,
        reverseBlock = reverseBlock,
        qualityFilterSettings = qualityFilterSettings,
    )

    is AdvertisementFeed -> FeedDisplayItem(
        title = if (reverseBlock) {
            ad.creatives
                .firstOrNull()
                ?.title ?: ""
        } else {
            ""
        },
        summary = if (reverseBlock) {
            ad.creatives
                .firstOrNull()
                ?.description ?: actionText
        } else {
            actionText
        },
        details = actionText + "广告",
        feed = this,
        isFiltered = !reverseBlock,
        content = ad.creatives
            .firstOrNull()
            ?.landingUrl,
    )

    is GroupFeed -> error("GroupFeed should be flattened before creating display items")
    is QuestionFeedCard -> FeedDisplayItem(
        title = target.title,
        summary = target.excerpt,
        details = listOfNotNull(target.detailsText, actionText).joinToString(" · "),
        avatarSrc = target.author?.avatarUrl,
        authorName = target.author?.name,
        authorBadgeV2 = target.author?.badgeV2,
        feed = this,
    )
}

private fun Feed.toTargetDisplayItem(
    enableQualityFilter: Boolean,
    reverseBlock: Boolean,
    qualityFilterSettings: QualityFilterSettings,
): FeedDisplayItem {
    val target = target
    val filterReason = if (!enableQualityFilter || reverseBlock) {
        null
    } else {
        when (target) {
            is Feed.AnswerTarget -> target.filterReason(qualityFilterSettings)
            is Feed.ArticleTarget -> target.filterReason(qualityFilterSettings)
            is Feed.VideoTarget -> target.filterReason(qualityFilterSettings)
            is Feed.QuestionTarget -> target.filterReason(qualityFilterSettings)
            else -> target?.filterReason()
        }
    }

    if (filterReason != null) {
        return FeedDisplayItem(
            title = "已屏蔽",
            summary = filterReason,
            details = target!!.detailsText,
            feed = this,
            isFiltered = true,
            isQualityFiltered = true,
        )
    }

    return when (target) {
        is Feed.AnswerTarget,
        is Feed.ArticleTarget,
        is Feed.QuestionTarget,
        -> FeedDisplayItem(
            title = target.title,
            summary = target.excerpt,
            details = listOfNotNull(target.detailsText, actionText).joinToString(" · "),
            avatarSrc = target.author?.avatarUrl,
            authorName = target.author?.name,
            authorBadgeV2 = target.author?.badgeV2,
            feed = this,
        )

        is Feed.PinTarget -> {
            val textContent = target.content
                .filterIsInstance<DataHolder.Pin.ContentText>()
                .firstOrNull()
            val title = textContent?.title.orEmpty()
            val contentSummary = textContent
                ?.content
                ?.let { Ksoup.parse(it).text() }
                ?.takeIf { it.isNotBlank() }
            val excerptSummary = target.excerpt
                ?.let { Ksoup.parse(it).text() }
                ?.takeIf { it.isNotBlank() }
            val summary = (contentSummary ?: excerptSummary)?.takeUnless { it == title }

            FeedDisplayItem(
                title = title,
                summary = summary,
                details = target.detailsText,
                avatarSrc = target.author.avatarUrl,
                authorName = target.author.name,
                authorBadgeV2 = target.author.badgeV2,
                feed = this,
            )
        }

        else -> FeedDisplayItem(
            title = target?.description() ?: "广告",
            summary = "Not Implemented",
            details = target?.detailsText ?: "广告",
            feed = this,
        )
    }
}
