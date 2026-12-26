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

package com.github.zly2006.zhihu.ui.article

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.zly2006.zhihu.data.VoteUpState
import com.github.zly2006.zhihu.ui.components.AppButton
import com.github.zly2006.zhihu.ui.components.AppIconButton
import com.github.zly2006.zhihu.util.formatCompactCount
import org.jetbrains.compose.resources.painterResource
import catzh.shared.generated.resources.Res
import catzh.shared.generated.resources.ic_vote_down_24dp
import catzh.shared.generated.resources.ic_vote_down_outline_24dp
import catzh.shared.generated.resources.ic_vote_up_24dp
import catzh.shared.generated.resources.ic_vote_up_outline_24dp

/**
 * 旧版知乎++ 操作栏（胶囊样式）：
 * 赞同三角 → 赞同数 → 反对三角 → 收藏夹书签 → 评论图标 + 评论数。
 *
 * 按钮都走 AppButton / AppIconButton 的 Mochi 分支；未投票用空心三角，
 * 投票后实心并隐藏另一边，保留此前确认的交互。
 */
@Composable
internal fun ZhihuAnswerActionBar(
    voteUpState: VoteUpState,
    voteUpCount: Int,
    commentCount: Int,
    isFavorited: Boolean,
    onVoteUp: () -> Unit,
    onVoteDown: () -> Unit,
    onFavorite: () -> Unit,
    onComments: () -> Unit,
    modifier: Modifier = Modifier,
    favoriteContentDescription: String = "收藏",
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(
                    color = if (voteUpState == VoteUpState.Neutral) {
                        neutralActionContainerColor()
                    } else {
                        voteUpNeutralContent()
                    },
                ),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when (voteUpState) {
                VoteUpState.Neutral -> {
                    AppButton(
                        onClick = onVoteUp,
                        colors = voteUpNeutralButtonColors(),
                        shape = RectangleShape,
                        contentPadding = PaddingValues(horizontal = 0.dp),
                    ) {
                        Spacer(Modifier.width(4.dp))
                        Icon(painterResource(Res.drawable.ic_vote_up_outline_24dp), "赞同")
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = formatCompactCount(voteUpCount),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    AppButton(
                        onClick = onVoteDown,
                        colors = voteUpNeutralButtonColors(),
                        shape = RectangleShape,
                        contentPadding = PaddingValues(horizontal = 0.dp),
                        modifier = Modifier
                            .height(ButtonDefaults.MinHeight)
                            .width(ButtonDefaults.MinHeight),
                    ) {
                        Icon(painterResource(Res.drawable.ic_vote_down_outline_24dp), "反对")
                    }
                }

                VoteUpState.Up -> {
                    AppButton(
                        onClick = onVoteUp,
                        colors = voteUpActiveButtonColors(),
                        shape = RectangleShape,
                        contentPadding = PaddingValues(horizontal = 0.dp),
                    ) {
                        Spacer(Modifier.width(4.dp))
                        Icon(painterResource(Res.drawable.ic_vote_up_24dp), "赞同")
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = formatCompactCount(voteUpCount),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                }

                VoteUpState.Down -> {
                    AppButton(
                        onClick = onVoteDown,
                        colors = voteUpActiveButtonColors(),
                        shape = RectangleShape,
                        contentPadding = PaddingValues(horizontal = 0.dp),
                        modifier = Modifier.height(ButtonDefaults.MinHeight),
                    ) {
                        Icon(painterResource(Res.drawable.ic_vote_down_24dp), "反对")
                        Spacer(Modifier.width(4.dp))
                        Text("反对")
                        Spacer(Modifier.width(8.dp))
                    }
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AppIconButton(
                onClick = onFavorite,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = if (isFavorited) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        neutralActionContainerColor()
                    },
                    contentColor = if (isFavorited) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        neutralActionContentColor()
                    },
                ),
            ) {
                Icon(
                    imageVector = if (isFavorited) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    contentDescription = favoriteContentDescription,
                )
            }
            AppButton(
                onClick = onComments,
                contentPadding = PaddingValues(start = 8.dp, end = 12.dp),
                colors = voteUpNeutralButtonColors(),
            ) {
                Icon(Icons.AutoMirrored.Filled.Comment, contentDescription = "评论")
                Spacer(Modifier.width(4.dp))
                Text(
                    text = formatCompactCount(commentCount),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
