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

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.currentBackStackEntryAsState
import coil3.compose.AsyncImage
import com.github.zly2006.zhihu.data.DataHolder
import com.github.zly2006.zhihu.data.VoteUpState
import com.github.zly2006.zhihu.markdown.RenderMarkdown
import com.github.zly2006.zhihu.navigation.Article
import com.github.zly2006.zhihu.navigation.ArticleType
import com.github.zly2006.zhihu.navigation.QuestionAnswerNavigator
import com.github.zly2006.zhihu.navigation.LocalNavigator
import com.github.zly2006.zhihu.navigation.Question
import com.github.zly2006.zhihu.navigation.Topic
import com.github.zly2006.zhihu.platform.PlatformBackHandler
import com.github.zly2006.zhihu.platform.isAnswerSwipeSupported
import com.github.zly2006.zhihu.platform.isArticleHtmlExportSupported
import com.github.zly2006.zhihu.platform.isArticleImageExportSupported
import com.github.zly2006.zhihu.platform.rememberSettingsStore
import com.github.zly2006.zhihu.platform.rememberUserMessageSink
import com.github.zly2006.zhihu.theme.LocalUiStyle
import com.github.zly2006.zhihu.theme.UiStyle
import com.github.zly2006.zhihu.theme.AppSpacing
import com.github.zly2006.zhihu.theme.ReaderColors
import com.github.zly2006.zhihu.theme.ThemeManager
import com.github.zly2006.zhihu.ui.AnswerDoubleTapAction
import com.github.zly2006.zhihu.ui.article.ArticleActionsMenu
import com.github.zly2006.zhihu.ui.article.ArticleLoadingPlaceholder
import com.github.zly2006.zhihu.ui.article.AnswerLoadingSkeleton
import com.github.zly2006.zhihu.ui.article.ArticleVideoAttachmentContent
import com.github.zly2006.zhihu.ui.article.CachedAnswerPreview
import com.github.zly2006.zhihu.ui.article.InlineAnswersSection
import com.github.zly2006.zhihu.ui.article.ZhihuAnswerActionBar
import com.github.zly2006.zhihu.ui.article.rememberArticleAnswerNavigationState
import com.github.zly2006.zhihu.ui.article.rememberArticleBottomBarState
import com.github.zly2006.zhihu.ui.article.rememberArticleTopBarState
import com.github.zly2006.zhihu.ui.article.rememberBottomBarAvoidingBringIntoViewSpec
import com.github.zly2006.zhihu.ui.article.voteUpActiveButtonColors
import com.github.zly2006.zhihu.ui.article.neutralActionContainerColor
import com.github.zly2006.zhihu.ui.article.neutralActionContentColor
import com.github.zly2006.zhihu.ui.article.voteUpNeutralButtonColors
import com.github.zly2006.zhihu.ui.article.voteUpNeutralContent
import com.github.zly2006.zhihu.ui.components.MochiBackButton
import com.github.zly2006.zhihu.ui.components.ANSWER_SWITCH_SENSITIVITY_PREFERENCE_KEY
import com.github.zly2006.zhihu.ui.components.AnswerHorizontalOverscroll
import com.github.zly2006.zhihu.ui.components.AnswerVerticalOverscroll
import com.github.zly2006.zhihu.ui.components.AppButton
import com.github.zly2006.zhihu.ui.components.AppCircularProgressIndicator
import com.github.zly2006.zhihu.ui.components.AppIconButton
import com.github.zly2006.zhihu.ui.components.AppScaffold
import com.github.zly2006.zhihu.ui.components.AppTextButton
import com.github.zly2006.zhihu.ui.components.CollectionDialogComponent
import com.github.zly2006.zhihu.ui.components.CommentScreenComponent
import com.github.zly2006.zhihu.ui.components.ContentEndMarker
import com.github.zly2006.zhihu.ui.components.DEFAULT_ANSWER_SWITCH_SENSITIVITY
import com.github.zly2006.zhihu.ui.components.ExportDialogComponent
import com.github.zly2006.zhihu.ui.components.LiquidToolbar
import com.github.zly2006.zhihu.ui.components.MyModalBottomSheet
import com.github.zly2006.zhihu.ui.components.VerticalReadingProgressBar
import com.github.zly2006.zhihu.ui.components.VotersSheet
import com.github.zly2006.zhihu.ui.components.ZhihuTwoRowsTopAppBar
import com.github.zly2006.zhihu.ui.components.normalizedAnswerSwitchSensitivity
import com.github.zly2006.zhihu.ui.components.pageTurnViewportWithGuide
import com.github.zly2006.zhihu.ui.components.rememberPageTurnTarget
import com.github.zly2006.zhihu.ui.components.rememberPreferCollapsedExitUntilCollapsedScrollBehavior
import com.github.zly2006.zhihu.ui.mochi.LocalMochiWidgets
import com.github.zly2006.zhihu.ui.subscreens.DEFAULT_PAGE_TURN_SWITCH_ANSWER
import com.github.zly2006.zhihu.ui.subscreens.ARTICLE_TIQIAN_MARKDOWN_KEY
import com.github.zly2006.zhihu.ui.subscreens.PREF_PAGE_TURN_SWITCH_ANSWER
import com.github.zly2006.zhihu.util.formatCompactCount
import com.github.zly2006.zhihu.util.formatFullDateTime
import com.github.zly2006.zhihu.util.jsonObject
import com.github.zly2006.zhihu.util.parseEmphasizedHtmlTextWithTheme
import com.github.zly2006.zhihu.util.smoothGradient
import com.github.zly2006.zhihu.viewmodel.ArticleViewModel
import com.github.zly2006.zhihu.viewmodel.ArticleViewModel.CachedAnswerContent
import com.github.zly2006.zhihu.viewmodel.addReadHistory
import com.github.zly2006.zhihu.viewmodel.rememberPaginationEnvironment
import com.github.zly2006.zhihu.viewmodel.sharedArticleAnswerSwitchState
import com.materialkolor.ktx.harmonize
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonPrimitive
import org.jetbrains.compose.resources.painterResource
import catzh.shared.generated.resources.Res
import catzh.shared.generated.resources.ic_vote_down_24dp
import catzh.shared.generated.resources.ic_vote_up_24dp
import kotlin.math.max
import kotlin.math.abs
import kotlin.math.roundToInt

private const val SCROLL_THRESHOLD = 10 // 滑动阈值，单位为dp

@Composable
private fun ReaderBackChevron(modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.onSurface
    Canvas(modifier) {
        val path = Path().apply {
            moveTo(size.width * 0.68f, size.height * 0.12f)
            lineTo(size.width * 0.34f, size.height * 0.50f)
            lineTo(size.width * 0.68f, size.height * 0.88f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(
                width = 2.4.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }
}

private val ScrollThresholdDp = SCROLL_THRESHOLD.dp

/**
 * 文章/回答详情页。
 *
 * 页面负责加载知乎回答或专栏文章，展示标题、作者、正文、附件视频、评论入口、分享/复制/朗读/浏览器打开等底部操作，
 * 正文主路径使用 Compose Markdown 渲染。回答页还承载同题回答切换手势和对应转场状态，因此改动时要同时关注
 * `answerSwitchMode`、`autoHideArticleBottomBar`、`titleAutoHide`、`answerDoubleTapAction`。
 */
@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalFoundationApi::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalLayoutApi::class,
)
@Composable
fun ArticleScreen(
    article: Article,
    viewModel: ArticleViewModel,
) {
    val navigator = LocalNavigator.current
    val articleUiStyle = LocalUiStyle.current
    val articleMochi = LocalMochiWidgets.current
    val environment = rememberPaginationEnvironment(allowGuestAccess = false)
    val articleNavController = LocalArticleNavController.current
    val backStackEntry by articleNavController?.currentBackStackEntryAsState()
        ?: remember { mutableStateOf(null) }

    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    val settings = rememberSettingsStore()
    val isTitleAutoHide by rememberObservedSetting(settings, "titleAutoHide") { getBoolean("titleAutoHide", true) }
    val autoHideArticleBottomBar by rememberObservedSetting(settings, "autoHideArticleBottomBar") {
        getBoolean("autoHideArticleBottomBar", false)
    }
    val configuredAnswerSwitchMode by rememberObservedSetting(settings, "answerSwitchMode") {
        getString("answerSwitchMode", "vertical")
    }
    val answerSwitchMode = configuredAnswerSwitchMode.takeIf { isAnswerSwipeSupported } ?: "off"
    val answerSwitchSensitivity by rememberObservedSetting(settings, ANSWER_SWITCH_SENSITIVITY_PREFERENCE_KEY) {
        normalizedAnswerSwitchSensitivity(getFloat(ANSWER_SWITCH_SENSITIVITY_PREFERENCE_KEY, DEFAULT_ANSWER_SWITCH_SENSITIVITY))
    }
    val continuousAnswers by rememberObservedSetting(settings, CONTINUOUS_ANSWERS_PREFERENCE_KEY) {
        getBoolean(CONTINUOUS_ANSWERS_PREFERENCE_KEY, true)
    }
    val articleBottomBarDocked by rememberObservedSetting(settings, ARTICLE_BOTTOM_BAR_DOCKED_PREFERENCE_KEY) {
        getBoolean(ARTICLE_BOTTOM_BAR_DOCKED_PREFERENCE_KEY, true)
    }
    val pinAnswerDate by rememberObservedSetting(settings, "pinAnswerDate") { getBoolean("pinAnswerDate", false) }
    var answerDoubleTapAction by rememberObservedSetting(settings, ANSWER_DOUBLE_TAP_ACTION_PREFERENCE_KEY) {
        AnswerDoubleTapAction.fromPreference(
            getString(ANSWER_DOUBLE_TAP_ACTION_PREFERENCE_KEY, AnswerDoubleTapAction.Ask.preferenceValue),
        )
    }
    // catzh 简洁阅读版固定使用 Compose Markdown 正文，旧的 WebView 回退偏好不再生效，
    // 这样正文字体设置（系统字体/导入字体）才能覆盖全部文章。
    val useTiqianMarkdown by rememberObservedSetting(settings, ARTICLE_TIQIAN_MARKDOWN_KEY) {
        getBoolean(ARTICLE_TIQIAN_MARKDOWN_KEY, false)
    }
    // 日间阅读页使用知乎式柔和灰白底+深灰正文；即使“常白底”开启也覆盖，
    // 但只作用在文章阅读界面，不改首页/设置/弹窗的白色表面。
    val useReaderLightPalette = !ThemeManager.isDarkTheme()
    val readerBackgroundColor = if (useReaderLightPalette) {
        ReaderColors.LightBackground
    } else {
        MaterialTheme.colorScheme.background
    }
    val readerColorScheme = if (useReaderLightPalette) {
        MaterialTheme.colorScheme.copy(
            onSurface = ReaderColors.LightTextPrimary,
            onBackground = ReaderColors.LightTextPrimary,
            onSurfaceVariant = ReaderColors.LightTextSecondary,
        )
    } else {
        MaterialTheme.colorScheme
    }
    val pageTurnSwitchAnswer by rememberObservedSetting(settings, PREF_PAGE_TURN_SWITCH_ANSWER) {
        getBoolean(PREF_PAGE_TURN_SWITCH_ANSWER, DEFAULT_PAGE_TURN_SWITCH_ANSWER)
    }

    fun saveAnswerDoubleTapAction(action: AnswerDoubleTapAction) {
        answerDoubleTapAction = action
        settings.putString(ANSWER_DOUBLE_TAP_ACTION_PREFERENCE_KEY, action.preferenceValue)
    }
    val userMessages = rememberUserMessageSink()
    val density = LocalDensity.current
    val effectiveScrollMaxValue by remember { derivedStateOf { scrollState.maxValue } }
    val latestEffectiveScrollMaxValue by rememberUpdatedState(effectiveScrollMaxValue)
    var showComments by rememberSaveable(article.type, article.id) { mutableStateOf(false) }
    var showCollectionDialog by remember { mutableStateOf(false) }
    var showActionsMenu by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showDoubleTapActionDialog by remember { mutableStateOf(false) }
    var showVoters by rememberSaveable(article.type, article.id) { mutableStateOf(false) }
    val topBarState = rememberArticleTopBarState(
        scrollState = scrollState,
        autoHide = isTitleAutoHide,
    )
    val bottomBarState = rememberArticleBottomBarState(
        scrollState = scrollState,
        autoHide = autoHideArticleBottomBar,
        scrollDeltaThreshold = with(density) { ScrollThresholdDp.toPx() },
        showSlot = backStackEntry?.hasRoute(Article::class) == true || articleNavController == null,
        navigationBarHeightPx = density.run {
            WindowInsets.navigationBars
                .asPaddingValues()
                .calculateBottomPadding()
                .toPx()
                .coerceAtLeast(0f)
        },
    )
    val sharedData = sharedArticleAnswerSwitchState.takeIf { article.type == ArticleType.Answer }
    var isImmersiveMode by remember(sharedData) {
        mutableStateOf(sharedData?.isImmersiveMode ?: false)
    }
    val answerNavigationState = rememberArticleAnswerNavigationState(
        switchState = sharedData,
        viewModel = viewModel,
        navigator = navigator,
        navController = articleNavController,
        answerSwitchMode = answerSwitchMode,
        readingQueueSourceId = article.readingQueueSourceId,
    )
    val continuousAnswersActive =
        continuousAnswers &&
            article.type == ArticleType.Answer &&
            answerNavigationState.answerNavigator is QuestionAnswerNavigator
    var inlineAnswerLimit by remember(article.id, continuousAnswersActive) {
        mutableIntStateOf(if (continuousAnswersActive) 3 else 0)
    }
    var inlineAnswers by remember(article.id) {
        mutableStateOf<List<CachedAnswerContent>>(emptyList())
    }
    var inlineAnswersLoading by remember(article.id) { mutableStateOf(false) }
    var inlineAnswersExhausted by remember(article.id) { mutableStateOf(false) }
    var currentAnswerActionBarTopInContentPx by remember(article.id) { mutableStateOf<Float?>(null) }
    var rootHeightPx by remember { mutableIntStateOf(0) }
    LaunchedEffect(
        continuousAnswersActive,
        article.id,
        answerNavigationState.answerNavigator,
        inlineAnswerLimit,
    ) {
        val activeNavigator = answerNavigationState.answerNavigator as? QuestionAnswerNavigator
        if (!continuousAnswersActive || activeNavigator == null) {
            inlineAnswers = emptyList()
            inlineAnswersLoading = false
            inlineAnswersExhausted = true
            return@LaunchedEffect
        }
        inlineAnswersLoading = true
        try {
            val loaded = activeNavigator.loadNextAnswerContents(article.id, inlineAnswerLimit)
            val previous = inlineAnswers.associateBy { it.article.id }
            inlineAnswers = loaded.map { item -> previous[item.article.id] ?: item }
            inlineAnswersExhausted = loaded.size < inlineAnswerLimit
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            inlineAnswersExhausted = true
        } finally {
            inlineAnswersLoading = false
        }
    }
    fun toggleInlineAnswerVote(cached: CachedAnswerContent, target: VoteUpState) {
        val current = inlineAnswers.firstOrNull { it.article.id == cached.article.id } ?: cached
        val newState = if (current.voteUpState == target) VoteUpState.Neutral else target
        val delta = when {
            newState == VoteUpState.Up && current.voteUpState != VoteUpState.Up -> 1
            current.voteUpState == VoteUpState.Up && newState != VoteUpState.Up -> -1
            else -> 0
        }
        val optimistic = current.copy(
            voteUpState = newState,
            voteUpCount = (current.voteUpCount + delta).coerceAtLeast(0),
        )
        inlineAnswers = inlineAnswers.map { answer ->
            if (answer.article.id == current.article.id) optimistic else answer
        }
        coroutineScope.launch {
            try {
                val response = environment.post(
                    "https://www.zhihu.com/api/v4/answers/${current.article.id}/voters",
                ) {
                    setBody(mapOf("type" to newState.key))
                    contentType(ContentType.Application.Json)
                }.jsonObject()
                val newCount = response["voteup_count"]?.jsonPrimitive?.int
                inlineAnswers = inlineAnswers.map { answer ->
                    if (answer.article.id == current.article.id && answer.voteUpState == newState) {
                        if (newCount != null) answer.copy(voteUpCount = newCount) else answer
                    } else {
                        answer
                    }
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                inlineAnswers = inlineAnswers.map { answer ->
                    if (answer.article.id == current.article.id && answer.voteUpState == newState) {
                        current
                    } else {
                        answer
                    }
                }
                userMessages.showShortMessage("操作失败: ${error.message}")
            }
        }
    }
    val usesVerticalAnswerSwitch = article.type == ArticleType.Answer && answerSwitchMode == "vertical"
    val pageTurnActive =
        !showComments &&
        !showCollectionDialog &&
        !showActionsMenu &&
        !showExportDialog &&
        !showDoubleTapActionDialog &&
        !showVoters
    val pageTurnTarget = rememberPageTurnTarget(
        scrollState = scrollState,
        enabled = pageTurnActive,
        maxScrollValue = effectiveScrollMaxValue,
        onPageUpAtStart = (answerNavigationState::navigateToPrevious)
            .takeIf { article.type == ArticleType.Answer && pageTurnSwitchAnswer && !continuousAnswersActive },
        onPageDownAtEnd = (answerNavigationState::navigateToNext)
            .takeIf { article.type == ArticleType.Answer && pageTurnSwitchAnswer && !continuousAnswersActive },
    )
    val hapticFeedback = LocalHapticFeedback.current
    LaunchedEffect(sharedData, isImmersiveMode) {
        if (sharedData != null) sharedData.isImmersiveMode = isImmersiveMode
    }
    ArticleImmersiveModeEffect(isImmersiveMode)

    LaunchedEffect(Unit) {
        environment.addReadHistory(
            contentToken = article.id.toString(),
            contentTypeName = article.type.name.lowercase(),
        )
    }

    fun upVoteFromDoubleTap() {
        hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
        if (viewModel.voteUpState != VoteUpState.Up) {
            viewModel.toggleVoteUp(environment, VoteUpState.Up)
        }
    }

    fun performAnswerDoubleTapAction(action: AnswerDoubleTapAction) {
        when (action) {
            AnswerDoubleTapAction.None -> Unit
            AnswerDoubleTapAction.Ask -> showDoubleTapActionDialog = true
            AnswerDoubleTapAction.VoteUp -> upVoteFromDoubleTap()
            AnswerDoubleTapAction.OpenComments -> {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                showComments = true
            }
            AnswerDoubleTapAction.ToggleImmersive -> {
                isImmersiveMode = !isImmersiveMode
            }
            AnswerDoubleTapAction.JumpToTop -> coroutineScope.launch {
                scrollState.scrollTo(0)
            }
            AnswerDoubleTapAction.JumpToBottom -> coroutineScope.launch {
                if (latestEffectiveScrollMaxValue != Int.MAX_VALUE) {
                    scrollState.scrollTo(latestEffectiveScrollMaxValue)
                }
            }
        }
    }

    fun handleAnswerDoubleTap() {
        if (article.type != ArticleType.Answer) return
        performAnswerDoubleTapAction(answerDoubleTapAction)
    }

    val answerDoubleTapModifier = if (
        article.type == ArticleType.Answer &&
        answerDoubleTapAction != AnswerDoubleTapAction.None
    ) {
        Modifier.pointerInput(answerDoubleTapAction) {
            detectTapGestures(
                onDoubleTap = { handleAnswerDoubleTap() },
            )
        }
    } else {
        Modifier
    }

    LaunchedEffect(scrollState) {
        snapshotFlow { scrollState.value }.collectLatest { currentScroll ->
            if (viewModel.rememberedScrollYSync) {
                viewModel.rememberedScrollY = currentScroll
            }
            if (currentScroll == viewModel.rememberedScrollY && scrollState.maxValue != Int.MAX_VALUE) {
                viewModel.rememberedScrollYSync = true
            }
        }
    }

    val articleBringIntoViewSpec = rememberBottomBarAvoidingBringIntoViewSpec {
        bottomBarState.obscuredHeightPx
    }
    LaunchedEffect(article.id) {
        answerNavigationState.prepareArticle()
        viewModel.loadArticle(environment)
    }

    @Composable
    fun CurrentAnswerActionBar(
        modifier: Modifier = Modifier,
    ) {
        ZhihuAnswerActionBar(
            voteUpState = viewModel.voteUpState,
            voteUpCount = viewModel.voteUpCount,
            commentCount = viewModel.commentCount,
            isFavorited = viewModel.isFavorited,
            onVoteUp = {
                viewModel.toggleVoteUp(
                    environment,
                    if (viewModel.voteUpState == VoteUpState.Up) {
                        VoteUpState.Neutral
                    } else {
                        VoteUpState.Up
                    },
                )
            },
            onVoteDown = {
                viewModel.toggleVoteUp(
                    environment,
                    if (viewModel.voteUpState == VoteUpState.Down) {
                        VoteUpState.Neutral
                    } else {
                        VoteUpState.Down
                    },
                )
            },
            onFavorite = { showCollectionDialog = true },
            onComments = { showComments = true },
            modifier = modifier,
        )
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun MainContent() {
        val scrollBehavior = rememberPreferCollapsedExitUntilCollapsedScrollBehavior()
        // 记录历史最大滚动范围，避免顶栏展开/收起时 maxValue 短暂变化导致 scrollBehavior 抖动。
        var scrollStateMaxValue by remember { mutableIntStateOf(0) }
        LaunchedEffect(scrollState) {
            snapshotFlow { scrollState.maxValue }.collectLatest { maxValue ->
                if (maxValue != Int.MAX_VALUE) {
                    scrollStateMaxValue = max(maxValue, scrollStateMaxValue)
                }
            }
        }
        AppScaffold(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (!isImmersiveMode && (articleUiStyle != UiStyle.Mochi || articleMochi == null)) {
                        Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
                    } else {
                        Modifier
                    },
                ),
            containerColor = readerBackgroundColor,
            // 阅读页顶栏完全用实色普通顶栏；Mochi 风格的背景录制/滚动边缘模糊在这里不再需要。
            enableBackdrop = articleUiStyle != UiStyle.Mochi,
            topBar = if (isImmersiveMode) {
                {}
            } else {
                {
                    Box(
                        modifier = Modifier
                            .onSizeChanged {
                                topBarState.heightPx = it.height.toFloat()
                            }.graphicsLayer {
                                translationY = topBarState.offsetPx
                                alpha = if (topBarState.heightPx > 0f) 1f + (topBarState.offsetPx / topBarState.heightPx) else 1f
                            },
                    ) {
                        if (articleUiStyle == UiStyle.Mochi && articleMochi != null) {
                            // 阅读页顶栏按知乎原版：44dp 普通实色顶栏；返回箭头、标题尺寸和左侧间距对齐原版；
                            // 左上角是细长返回箭头，不是 Mochi 的白色玻璃圆按钮。
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(readerBackgroundColor)
                                    .statusBarsPadding(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp)
                                        .padding(start = 5.dp, end = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 34.dp, height = 44.dp)
                                            .clip(CircleShape)
                                            .semantics { contentDescription = "返回" }
                                            .clickable(role = Role.Button) {
                                                if (articleNavController != null) {
                                                    articleNavController.popBackStack()
                                                } else {
                                                    navigator.onNavigateBack()
                                                }
                                            },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        ReaderBackChevron(Modifier.size(24.dp))
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 4.dp),
                                        contentAlignment = Alignment.CenterStart,
                                    ) {
                                        if (viewModel.title.isBlank() && viewModel.isLoading) {
                                            ArticleLoadingPlaceholder(
                                                Modifier.width(140.dp).height(20.dp),
                                            )
                                        } else {
                                            Text(
                                                text = viewModel.title,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontSize = 14.5.sp,
                                                    lineHeight = 20.sp,
                                                ),
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = if (article.type == ArticleType.Answer && viewModel.questionId != 0L) {
                                                    Modifier.clickable {
                                                        navigator.onNavigate(Question(viewModel.questionId, viewModel.title))
                                                    }
                                                } else {
                                                    Modifier
                                                },
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { showActionsMenu = true },
                                        modifier = Modifier.width(48.dp),
                                        colors = IconButtonDefaults.iconButtonColors(
                                            contentColor = MaterialTheme.colorScheme.onSurface,
                                        ),
                                    ) {
                                        Icon(Icons.Filled.MoreVert, contentDescription = "更多选项")
                                    }
                                }
                            }
                        }
                        if (articleUiStyle != UiStyle.Mochi || articleMochi == null) ZhihuTwoRowsTopAppBar(
                            navigationIcon = {
                                MochiBackButton(
                                    onClick = {
                                        if (articleNavController != null) {
                                            articleNavController.popBackStack()
                                        } else {
                                            navigator.onNavigateBack()
                                        }
                                    },
                                )
                            },
                            actions = {
                                AppIconButton(onClick = { showActionsMenu = true }) {
                                    Icon(Icons.Filled.MoreVert, contentDescription = "更多选项")
                                }
                            },
                            title = { expanded ->
                                if (viewModel.title.isBlank() && viewModel.isLoading) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(end = 16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        ArticleLoadingPlaceholder(Modifier.fillMaxWidth().height(24.dp))
                                        if (expanded) {
                                            ArticleLoadingPlaceholder(Modifier.fillMaxWidth(0.7f).height(24.dp))
                                        }
                                    }
                                } else {
                                    Text(
                                        text = viewModel.title,
                                        modifier = Modifier
                                            .padding(if (expanded) PaddingValues(end = 16.dp) else PaddingValues())
                                            .let {
                                                if (article.type == ArticleType.Answer && viewModel.questionId != 0L) {
                                                    it.clickable {
                                                        navigator.onNavigate(Question(viewModel.questionId, viewModel.title))
                                                    }
                                                } else {
                                                    it
                                                }
                                            },
                                        maxLines = if (expanded) Int.MAX_VALUE else 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            },
                            subtitle = null,
                            scrollBehavior = if (scrollStateMaxValue > 0) scrollBehavior else null,
                            colors = TopAppBarDefaults.topAppBarColors().copy(
                                scrolledContainerColor = if (MaterialTheme.colorScheme.surfaceContainer != MaterialTheme.colorScheme.background) {
                                    MaterialTheme.colorScheme.surfaceContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                            ),
                        )
                    }
                }
            },
            bottomBar = if (isImmersiveMode || articleBottomBarDocked) {
                {}
            } else {
                @Composable {
                    // 防止在导航动画和预测性返回手势过程中，底部操作栏闪烁。
                    @Composable
                    fun ActionBarContent() {
                        if (LocalUiStyle.current == UiStyle.LiquidGlass) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp)
                                    .padding(bottom = WindowInsets.systemBars.asPaddingValues().calculateBottomPadding() + 8.dp),
                            ) {
                                LiquidToolbar(modifier = Modifier.fillMaxWidth()) {
                                    AppTextButton(
                                        onClick = {
                                            viewModel.toggleVoteUp(
                                                environment,
                                                if (viewModel.voteUpState == VoteUpState.Up) VoteUpState.Neutral else VoteUpState.Up,
                                            )
                                        },
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(horizontal = 4.dp),
                                        colors = ButtonDefaults.textButtonColors(
                                            contentColor = if (viewModel.voteUpState == VoteUpState.Up) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            },
                                        ),
                                    ) {
                                        Icon(painterResource(Res.drawable.ic_vote_up_24dp), "赞同")
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = viewModel.voteUpCount.toString(),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    AppIconButton(
                                        onClick = {
                                            viewModel.toggleVoteUp(
                                                environment,
                                                if (viewModel.voteUpState == VoteUpState.Down) VoteUpState.Neutral else VoteUpState.Down,
                                            )
                                        },
                                    ) {
                                        Icon(
                                            painterResource(Res.drawable.ic_vote_down_24dp),
                                            "反对",
                                            tint = if (viewModel.voteUpState == VoteUpState.Down) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            },
                                        )
                                    }
                                    AppIconButton(onClick = { showCollectionDialog = true }) {
                                        Icon(
                                            if (viewModel.isFavorited) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                            "收藏",
                                            tint = if (viewModel.isFavorited) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            },
                                        )
                                    }
                                    AppTextButton(
                                        onClick = { showComments = true },
                                        modifier = Modifier.weight(1f),
                                        contentPadding = PaddingValues(horizontal = 4.dp),
                                        colors = ButtonDefaults.textButtonColors(
                                            contentColor = MaterialTheme.colorScheme.onSurface,
                                        ),
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Comment, "评论")
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = viewModel.commentCount.toString(),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        } else {
                            // ── 主视觉：按钮式投票与操作区 ────────────────────────
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .padding(bottom = WindowInsets.systemBars.asPaddingValues().calculateBottomPadding() + 8.dp)
                                    .height(36.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            color = if (viewModel.voteUpState == VoteUpState.Neutral) {
                                                neutralActionContainerColor()
                                            } else {
                                                voteUpNeutralContent()
                                            },
                                        ),
                                    horizontalArrangement = Arrangement.Start,
                                ) {
                                    when (viewModel.voteUpState) {
                                        VoteUpState.Neutral -> {
                                            AppButton(
                                                onClick = { viewModel.toggleVoteUp(environment, VoteUpState.Up) },
                                                colors = voteUpNeutralButtonColors(),
                                                shape = RectangleShape,
                                                contentPadding = PaddingValues(horizontal = 0.dp),
                                            ) {
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Icon(painterResource(Res.drawable.ic_vote_up_24dp), "赞同")
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(text = viewModel.voteUpCount.toString())
                                            }
                                            AppButton(
                                                onClick = { viewModel.toggleVoteUp(environment, VoteUpState.Down) },
                                                colors = voteUpNeutralButtonColors(),
                                                shape = RectangleShape,
                                                modifier = Modifier.height(ButtonDefaults.MinHeight).width(ButtonDefaults.MinHeight),
                                                contentPadding = PaddingValues(horizontal = 0.dp),
                                            ) {
                                                Icon(painterResource(Res.drawable.ic_vote_down_24dp), "反对")
                                            }
                                        }

                                        VoteUpState.Up -> {
                                            AppButton(
                                                onClick = { viewModel.toggleVoteUp(environment, VoteUpState.Neutral) },
                                                colors = voteUpActiveButtonColors(),
                                                shape = RectangleShape,
                                                contentPadding = PaddingValues(horizontal = 0.dp),
                                            ) {
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Icon(painterResource(Res.drawable.ic_vote_up_24dp), "赞同")
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(text = viewModel.voteUpCount.toString())
                                                Spacer(modifier = Modifier.width(8.dp))
                                            }
                                        }

                                        VoteUpState.Down -> {
                                            AppButton(
                                                onClick = { viewModel.toggleVoteUp(environment, VoteUpState.Neutral) },
                                                colors = voteUpActiveButtonColors(),
                                                shape = RectangleShape,
                                                modifier = Modifier.height(ButtonDefaults.MinHeight),
                                                contentPadding = PaddingValues(horizontal = 0.dp),
                                            ) {
                                                Icon(painterResource(Res.drawable.ic_vote_down_24dp), "反对")
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("反对")
                                                Spacer(modifier = Modifier.width(8.dp))
                                            }
                                        }
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.End) {
                                    AppIconButton(
                                        onClick = { showCollectionDialog = true },
                                        colors = IconButtonDefaults.iconButtonColors(
                                            containerColor = if (viewModel.isFavorited) MaterialTheme.colorScheme.primary else neutralActionContainerColor(),
                                            contentColor = if (viewModel.isFavorited) MaterialTheme.colorScheme.onPrimary else neutralActionContentColor(),
                                        ),
                                    ) {
                                        Icon(if (viewModel.isFavorited) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder, contentDescription = "收藏")
                                    }
                                    AppButton(
                                        onClick = { showComments = true },
                                        contentPadding = PaddingValues(start = 8.dp, end = 12.dp),
                                        colors = voteUpNeutralButtonColors(),
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.Comment, contentDescription = "评论")
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(text = "${viewModel.commentCount}")
                                    }

                                }
                            }
                        }
                    }

                    Column {
                        if (bottomBarState.showSlot) {
                            Box(
                                modifier = Modifier
                                    .onSizeChanged { bottomBarState.heightPx = it.height.toFloat() }
                                    .graphicsLayer {
                                        translationY = bottomBarState.offsetPx
                                        alpha = if (bottomBarState.heightPx > 0f) {
                                            1f - (bottomBarState.offsetPx / bottomBarState.heightPx)
                                        } else {
                                            1f
                                        }
                                    },
                            ) {
                                ActionBarContent()
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            MaterialTheme(colorScheme = readerColorScheme) {
                CompositionLocalProvider(LocalBringIntoViewSpec provides articleBringIntoViewSpec) {
                    Box {
                        Column(
                            modifier = Modifier
                                .padding(horizontal = 16.dp)
                                .verticalScroll(scrollState)
                                .padding(innerPadding)
                                .padding(top = 6.dp),
                        ) {
                            if (isImmersiveMode && viewModel.authorName.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = viewModel.authorId.isNotBlank() || viewModel.authorUrlToken.isNotBlank()) {
                                            navigator.onNavigate(
                                                com.github.zly2006.zhihu.navigation.Person(
                                                    id = viewModel.authorId,
                                                    urlToken = viewModel.authorUrlToken,
                                                    name = viewModel.authorName,
                                                ),
                                            )
                                        }.padding(vertical = 8.dp),
                                ) {
                                    if (viewModel.authorAvatarSrc.isNotBlank()) {
                                        AsyncImage(
                                            model = viewModel.authorAvatarSrc,
                                            contentDescription = "作者头像",
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape),
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.surfaceVariant),
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = viewModel.authorName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            if (!isImmersiveMode &&
                                (viewModel.authorName.isNotBlank() || viewModel.authorAvatarSrc.isNotBlank())
                            ) {
                                ArticleAuthorHeader(
                                    authorName = viewModel.authorName,
                                    authorBio = viewModel.authorBio,
                                    authorAvatarSrc = viewModel.authorAvatarSrc,
                                    onClick = if (viewModel.authorId.isNotBlank() || viewModel.authorUrlToken.isNotBlank()) {
                                        {
                                            navigator.onNavigate(
                                                com.github.zly2006.zhihu.navigation.Person(
                                                    id = viewModel.authorId,
                                                    urlToken = viewModel.authorUrlToken,
                                                    name = viewModel.authorName,
                                                ),
                                            )
                                        }
                                    } else {
                                        null
                                    },
                                )
                                Spacer(Modifier.height(AppSpacing.Space16))
                            }

                            @Suppress("UnusedReceiverParameter") // 确保竖式布局
                            @Composable
                            fun ColumnScope.DateTexts() {
                                Text(
                                    "发布于 " + formatFullDateTime(viewModel.createdAt),
                                    color = Color.Gray,
                                    fontSize = 11.sp,
                                )
                                if (viewModel.createdAt != viewModel.updatedAt) {
                                    Text(
                                        "编辑于 " + formatFullDateTime(viewModel.updatedAt),
                                        color = Color.Gray,
                                        fontSize = 11.sp,
                                    )
                                }
                            }

                            @Composable
                            fun ColumnScope.ArticleVotersSocialCredit() {
                                val contentLabel = when (article.type) {
                                    ArticleType.Answer -> "回答"
                                    ArticleType.Article -> "文章"
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                // 切换回答时正文先从缓存恢复，赞同信息稍后加载；先预留一行，避免正文跳动。
                                Box(
                                    modifier = Modifier.fillMaxWidth().height(
                                        with(density) {
                                            MaterialTheme.typography.bodySmall.lineHeight
                                                .toDp()
                                        },
                                    ),
                                ) {
                                    val text = viewModel.votersSocialText.ifBlank {
                                        "${formatCompactCount(viewModel.votersTotal)} 人赞同了该$contentLabel"
                                    }
                                    val votersTextModifier = if (article.type == ArticleType.Answer) {
                                        Modifier.clickable {
                                            showVoters = true
                                            if (viewModel.voters.isEmpty()) {
                                                viewModel.loadMoreVoters(environment, reset = true)
                                            }
                                        }
                                    } else {
                                        Modifier
                                    }
                                    Text(
                                        text = text,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = votersTextModifier,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }

                            if (viewModel.content.isEmpty() && viewModel.attachment == null) {
                                if (viewModel.isLoading) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("article_body_skeleton")
                                            .semantics {
                                                contentDescription = "正在加载全文"
                                                progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
                                            },
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        AnswerLoadingSkeleton(Modifier.fillMaxWidth())
                                    }
                                } else if (viewModel.previewContent.isNotBlank()) {
                                    RenderMarkdown(
                                        html = viewModel.previewContent,
                                        modifier = Modifier.testTag("article_preview").articleMarkdownSelectionWorkaround(),
                                        scrollState = scrollState,
                                        selectable = true,
                                        enableScroll = false,
                                        useTiqianRenderer = useTiqianMarkdown,
                                    )
                                    Spacer(Modifier.height(16.dp))
                                } else if (viewModel.previewExcerpt.isNotBlank()) {
                                    Text(
                                        text = parseEmphasizedHtmlTextWithTheme(viewModel.previewExcerpt),
                                        style = MaterialTheme.typography.bodyLarge,
                                        modifier = Modifier.fillMaxWidth().testTag("article_preview"),
                                    )
                                    Spacer(Modifier.height(16.dp))
                                }
                            }

                            if (viewModel.content.isNotEmpty() || viewModel.attachment != null) {
                                if (article.type == ArticleType.Article && viewModel.topics.isNotEmpty()) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        viewModel.topics.forEach { topic ->
                                            com.github.zly2006.zhihu.ui.components.AppFilterChip(
                                                selected = false,
                                                onClick = { navigator.onNavigate(Topic(topic.id, topic.name)) },
                                                label = { Text("# ${topic.name}") },
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(12.dp))
                                }
                                val endorsements = viewModel.endorsements
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                    horizontalAlignment = Alignment.Start,
                                ) {
                                    if (pinAnswerDate) {
                                        DateTexts()
                                    }
                                    ArticleVotersSocialCredit()
                                    if (endorsements.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            endorsements.forEach { endorsement ->
                                                AnswerEndorsementChip(endorsement)
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                    RenderMarkdown(
                                        html = viewModel.content,
                                        modifier = Modifier
                                            .testTag("article_content")
                                            .articleMarkdownSelectionWorkaround(),
                                        scrollState = scrollState,
                                        selectable = true,
                                        enableScroll = false,
                                        useTiqianRenderer = useTiqianMarkdown,
                                        header = {},
                                        footer = {
                                            ArticleVideoAttachmentContent(viewModel.attachment)
                                            Column(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalAlignment = Alignment.End,
                                            ) {
                                                if (!pinAnswerDate) {
                                                    DateTexts()
                                                }
                                                if (viewModel.ipInfo != null) {
                                                    Text(
                                                        "IP属地：${viewModel.ipInfo}",
                                                        color = Color.Gray,
                                                        fontSize = 11.sp,
                                                    )
                                                }
                                            }
                                            ContentEndMarker()
                                            // Material 3 / Apple HIG：正文末到操作栏留足 40dp；
                                            // 沉浸模式或关闭贴底时仍保留原来的底部留白。
                                            val afterContentSpacing = when {
                                                articleBottomBarDocked && !isImmersiveMode -> 0.dp
                                                articleBottomBarDocked -> AppSpacing.Space16
                                                else -> AppSpacing.Space16 + 36.dp
                                            }
                                            Spacer(
                                                modifier = Modifier.height(afterContentSpacing),
                                            )
                                        },
                                    )
                            }
                            if (articleBottomBarDocked && !isImmersiveMode) {
                                // 正文只保留一个等高的测量锚点；真正显示的栏在根 Box 中，
                                // 这样从贴底到随正文滚走可以由同一份 UI 连续完成。
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    // 8dp 网格：正文末到操作栏 40dp（Material 3 / Apple HIG）。
                                    Spacer(Modifier.height(AppSpacing.ArticleContentToActionBar))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(36.dp)
                                            .onGloballyPositioned { coordinates ->
                                                val topInContent =
                                                    coordinates.positionInRoot().y + scrollState.value.toFloat()
                                                val previous = currentAnswerActionBarTopInContentPx
                                                if (previous == null || abs(previous - topInContent) > 2f) {
                                                    currentAnswerActionBarTopInContentPx = topInContent
                                                }
                                            },
                                    )
                                    // 操作栏到分隔线/更多回答留 24dp，而不是原来贴着分隔线的 2dp。
                                    Spacer(Modifier.height(AppSpacing.ActionBarToSection))
                                }
                            }
                            if (continuousAnswersActive) {
                                InlineAnswersSection(
                                    answers = inlineAnswers,
                                    isLoading = inlineAnswersLoading,
                                    canLoadMore = !inlineAnswersExhausted,
                                    onLoadMore = { inlineAnswerLimit += 3 },
                                    onOpenAnswer = { target -> navigator.onNavigate(target) },
                                    onVote = { cached, target -> toggleInlineAnswerVote(cached, target) },
                                    environment = environment,
                                    useTiqianMarkdown = useTiqianMarkdown,
                                )
                            }
                        }
                        Spacer(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .pageTurnViewportWithGuide(pageTurnTarget),
                        )
                        val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
                        val surfaceColor = MaterialTheme.colorScheme.surfaceContainer
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(statusBarHeight + 16.dp)
                                .background(
                                    Brush.verticalGradient(smoothGradient(surfaceColor, 0.8f)),
                                ),
                        ) {}
                    }
                }
            }
        }
    }

    val nav = answerNavigationState.answerNavigator
    val progressBarTopPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 64.dp
    val progressBarBottomPadding = WindowInsets.systemBars.asPaddingValues().calculateBottomPadding() + 96.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(readerBackgroundColor)
            .testTag("article_screen_root")
            .onSizeChanged { rootHeightPx = it.height }
            .then(answerDoubleTapModifier),
    ) {
        // 根据模式渲染
        if (article.type == ArticleType.Answer && answerSwitchMode == "vertical" && !continuousAnswersActive) {
            AnswerVerticalOverscroll(
                previousAnswer = nav?.previousAnswer,
                nextAnswer = nav?.nextAnswer,
                onNavigatePrevious = answerNavigationState::navigateToPrevious,
                onNavigateNext = answerNavigationState::navigateToNext,
                isAtTop = { scrollState.value == 0 },
                isAtBottom = { scrollState.value >= effectiveScrollMaxValue },
                scrollState = scrollState,
                answerSwitchSensitivity = answerSwitchSensitivity,
            ) {
                MainContent()
            }
        } else if (article.type == ArticleType.Answer && answerSwitchMode == "horizontal" && !continuousAnswersActive) {
            AnswerHorizontalOverscroll(
                canGoPrevious = nav?.previousAnswer != null,
                canGoNext = nav?.nextAnswer != null,
                onNavigatePrevious = answerNavigationState::navigateToPrevious,
                onNavigateNext = answerNavigationState::navigateToNext,
                previousContent = nav?.previousAnswer?.let { cached ->
                    { CachedAnswerPreview(cached, useTiqianMarkdown) }
                },
                nextContent = nav?.nextAnswer?.let { cached ->
                    { CachedAnswerPreview(cached, useTiqianMarkdown) }
                },
                answerSwitchSensitivity = answerSwitchSensitivity,
            ) {
                MainContent()
            }
        } else {
            MainContent()
        }

        VerticalReadingProgressBar(
            scrollState = scrollState,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(
                    top = progressBarTopPadding,
                    bottom = progressBarBottomPadding,
                    end = 2.dp,
                ),
        )

        if (articleBottomBarDocked && !isImmersiveMode) {
            DockedAnswerActionBar(
                scrollState = scrollState,
                barTopInContentPx = currentAnswerActionBarTopInContentPx,
                rootHeightPx = rootHeightPx,
                modifier = Modifier.align(Alignment.BottomCenter),
            ) {
                CurrentAnswerActionBar(modifier = Modifier.fillMaxWidth())
            }
        }

    }

    // 全屏菜单
    ArticleActionsMenu(
        article = article,
        viewModel = viewModel,
        showMenu = showActionsMenu,
        onDismissRequest = { showActionsMenu = false },
        onExportRequest = { showExportDialog = true },
        onSetImmersiveDoubleTap = {
            showActionsMenu = false
            // 沉浸式模式下，按返回键优先退出沉浸式，不会直接退出回答
            isImmersiveMode = !isImmersiveMode
            userMessages.showMessage("已进入沉浸式，按返回键即可退出")
        },
    )

    // 沉浸式模式下，返回键优先退出沉浸式
    PlatformBackHandler(enabled = isImmersiveMode) {
        isImmersiveMode = false
    }

    PlatformBackHandler(showActionsMenu) {
        showActionsMenu = false
    }

    // 使用新的收藏夹对话框组件
    CollectionDialogComponent(
        showDialog = showCollectionDialog,
        onDismiss = { showCollectionDialog = false },
        collections = viewModel.collections,
        onLoadCollections = { viewModel.loadCollections(environment) },
        onToggleFavorite = { collection ->
            viewModel.toggleFavorite(collection.id, collection.isFavorited, environment)
        },
        onCreateCollection = { title, description, isPublic ->
            viewModel.createNewCollection(environment, title, description, isPublic)
        },
    )

    CommentScreenComponent(
        showComments = showComments,
        onDismiss = { showComments = false },
        content = article,
        isZhPlusAuthorContent = article.type == ArticleType.Answer &&
            viewModel.authorId == DataHolder.ZH_PLUS_AUTHOR_USER_ID,
    )
    VotersSheet(
        show = showVoters,
        title = "${formatCompactCount(viewModel.votersTotal)} 人赞同了该回答",
        voters = viewModel.voters,
        isLoading = viewModel.votersLoading,
        errorMessage = viewModel.votersError,
        canLoadMore = viewModel.votersNextUrl != null,
        onDismissRequest = { showVoters = false },
        onLoadMore = { viewModel.loadMoreVoters(environment) },
        onRetry = { viewModel.loadMoreVoters(environment, reset = viewModel.voters.isEmpty()) },
        onNavigate = { person ->
            showVoters = false
            navigator.onNavigate(person)
        },
    )
    if (showDoubleTapActionDialog) {
        MyModalBottomSheet(
            onDismissRequest = { showDoubleTapActionDialog = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "设置双击回答动作",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "选择以后双击回答时默认执行的动作。选择后会立即保存到设置，你也可以稍后在设置中修改。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                AppButton(
                    onClick = {
                        showDoubleTapActionDialog = false
                        saveAnswerDoubleTapAction(AnswerDoubleTapAction.None)
                        userMessages.showMessage("已将双击回答动作设为：${AnswerDoubleTapAction.None.label}")
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("设为无操作")
                }
                AppButton(
                    onClick = {
                        showDoubleTapActionDialog = false
                        saveAnswerDoubleTapAction(AnswerDoubleTapAction.VoteUp)
                        upVoteFromDoubleTap()
                        userMessages.showMessage("已将双击回答动作设为：${AnswerDoubleTapAction.VoteUp.label}")
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("设为点赞")
                }
                AppButton(
                    onClick = {
                        showDoubleTapActionDialog = false
                        saveAnswerDoubleTapAction(AnswerDoubleTapAction.OpenComments)
                        showComments = true
                        userMessages.showMessage("已将双击回答动作设为：${AnswerDoubleTapAction.OpenComments.label}")
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("设为打开评论区")
                }
                AppButton(
                    onClick = {
                        showDoubleTapActionDialog = false
                        saveAnswerDoubleTapAction(AnswerDoubleTapAction.ToggleImmersive)
                        isImmersiveMode = !isImmersiveMode
                        userMessages.showMessage("已将双击回答动作设为：${AnswerDoubleTapAction.ToggleImmersive.label}")
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("设为开关沉浸式")
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    listOf(AnswerDoubleTapAction.JumpToTop, AnswerDoubleTapAction.JumpToBottom).forEach { action ->
                        AppButton(
                            onClick = {
                                showDoubleTapActionDialog = false
                                saveAnswerDoubleTapAction(action)
                                performAnswerDoubleTapAction(action)
                                userMessages.showMessage("已将双击回答动作设为：${action.label}")
                            },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(action.label)
                        }
                    }
                }
            }
        }
    }
    // 导出对话框
    ExportDialogComponent(
        showDialog = showExportDialog,
        isHtmlExportSupported = isArticleHtmlExportSupported,
        isImageExportSupported = isArticleImageExportSupported,
        onDismiss = { showExportDialog = false },
        onExportHtml = { includeAppAttribution, onComplete ->
            viewModel.exportToHtml(environment, includeAppAttribution, onComplete)
        },
        onExportImage = { includeAppAttribution, onComplete ->
            viewModel.exportToImage(environment, includeAppAttribution, onComplete)
        },
        onExportMarkdown = {
            viewModel.exportToClipboard(environment)
        },
        onExportImageWithComments = { commentCount, includeAppAttribution, onComplete ->
            viewModel.exportToImageWithComments(environment, commentCount, includeAppAttribution, onComplete)
        },
    )
}

/**
 * 正文顶部的真实作者信息行。头像在加载正文之前就显示真实图片，
 * 正文尚未完成时只在其下方显示正文骨架，不再用假头像占位。
 */
@Composable
private fun ArticleAuthorHeader(
    authorName: String,
    authorBio: String,
    authorAvatarSrc: String,
    onClick: (() -> Unit)?,
) {
    val interactionModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("article_author_header")
            .then(interactionModifier),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            if (authorAvatarSrc.isBlank() && authorName.isNotBlank()) {
                Text(
                    text = authorName.trim().take(1),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (authorAvatarSrc.isNotBlank()) {
                AsyncImage(
                    model = authorAvatarSrc,
                    contentDescription = "作者头像",
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            if (authorName.isNotBlank()) {
                Text(
                    text = authorName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (authorBio.isNotBlank()) {
                Text(
                    text = authorBio,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * 贴底阅读操作栏：未读到头时固定在底部；到达当前回答末尾后与正文一起向上滚动。
 * 正文里只放测量锚点，绘制由这一份操作栏完成，避免遮罩淡出/淡入造成的断裂。
 * 位置直接由锚点坐标和滚动量算出：到达锚点位置后立即锁定在正文位置上，
 * 不再用持续 spring 追随（那会表现为到达后仍然追着滚动/拖尾）。
 */
@Composable
private fun DockedAnswerActionBar(
    scrollState: ScrollState,
    barTopInContentPx: Float?,
    rootHeightPx: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val navigationBarHeight = WindowInsets.navigationBars
        .asPaddingValues()
        .calculateBottomPadding()
    val rowHeightPx = with(density) { 36.dp.toPx() }
    val navigationBarPx = with(density) { navigationBarHeight.toPx() }
    val bottomPaddingPx = with(density) { AppSpacing.ActionBarBottomInset.toPx() }
    val pinnedRowTopPx = rootHeightPx - rowHeightPx - navigationBarPx - bottomPaddingPx
    val barTop = barTopInContentPx

    Box(
        modifier = modifier
            .fillMaxWidth()
            .offset {
                val offsetPx = if (barTop == null || rootHeightPx <= 0) {
                    0
                } else {
                    val barTopOnScreenPx = barTop - scrollState.value
                    (barTopOnScreenPx - pinnedRowTopPx)
                        .coerceIn(-rootHeightPx.toFloat(), 0f)
                        .roundToInt()
                }
                IntOffset(0, offsetPx)
            }
            .background(MaterialTheme.colorScheme.surface)
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = AppSpacing.Space8,
                bottom = navigationBarHeight + AppSpacing.ActionBarBottomInset,
            ),
    ) {
        content()
    }
}
