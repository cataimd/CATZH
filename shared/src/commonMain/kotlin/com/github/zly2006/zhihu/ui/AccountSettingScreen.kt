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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.github.zly2006.zhihu.account.rememberZhihuAccountStore
import com.github.zly2006.zhihu.navigation.Account
import com.github.zly2006.zhihu.navigation.Collections
import com.github.zly2006.zhihu.navigation.LocalNavigator
import com.github.zly2006.zhihu.navigation.NavDestination
import com.github.zly2006.zhihu.navigation.Notification
import com.github.zly2006.zhihu.navigation.OnlineHistory
import com.github.zly2006.zhihu.navigation.Person
import com.github.zly2006.zhihu.navigation.requestLoginNavigation
import com.github.zly2006.zhihu.platform.rememberUserMessageSink
import com.github.zly2006.zhihu.ui.components.AppAlertDialog
import com.github.zly2006.zhihu.ui.components.AppScaffold
import com.github.zly2006.zhihu.ui.components.AppTextButton
import com.github.zly2006.zhihu.ui.components.MochiSettingsRow
import com.github.zly2006.zhihu.ui.components.MochiSettingsSection
import com.github.zly2006.zhihu.ui.mochi.LocalMochiWidgets
import com.github.zly2006.zhihu.util.Log
import kotlinx.coroutines.CancellationException

const val ACCOUNT_SETTINGS_SCROLL_TAG = "accountSettings.scroll"
const val ACCOUNT_SETTINGS_LOGIN_ITEM_TAG = "accountSettings.loginItem"
const val ACCOUNT_SETTINGS_PROFILE_HEADER_TAG = "accountSettings.profileHeader"
const val ACCOUNT_SETTINGS_PROFILE_NAME_TAG = "accountSettings.profileName"
const val ACCOUNT_SETTINGS_SCAN_TAG = "accountSettings.scan"
const val ACCOUNT_SETTINGS_SHORTCUT_COLLECTIONS_TAG = "accountSettings.shortcutCollections"
const val ACCOUNT_SETTINGS_SHORTCUT_SUBSCRIPTIONS_TAG = "accountSettings.shortcutSubscriptions"
const val ACCOUNT_SETTINGS_SHORTCUT_NOTIFICATION_TAG = "accountSettings.shortcutNotification"
const val ACCOUNT_SETTINGS_SHORTCUT_HISTORY_TAG = "accountSettings.shortcutHistory"
const val ACCOUNT_SETTINGS_APPEARANCE_TAG = "accountSettings.appearance"
const val ACCOUNT_SETTINGS_SYSTEM_TAG = "accountSettings.system"
const val ACCOUNT_SETTINGS_LICENSES_TAG = "accountSettings.licenses"
const val ACCOUNT_SETTINGS_NAVIGATION_TAG = "accountSettings.navigation"

/**
 * 账号与设置入口页，作为底部“账号”标签的唯一入口。
 */
@Composable
fun AccountSettingScreen(
    innerPadding: PaddingValues,
    refreshAccountProfileOnEnter: Boolean = true,
    onDismissRequest: () -> Unit = {},
    embeddedInSheet: Boolean = false,
) {
    val navigator = LocalNavigator.current
    val accountStore = rememberZhihuAccountStore()
    val accountState = rememberAccountSettingsAccountState()
    val requestLogin: () -> Unit = {
        onDismissRequest()
        requestLoginNavigation()
    }
    val userMessages = rememberUserMessageSink()
    val versionInfo = rememberAppVersionInfo()
    val launchQrScanner = rememberAccountQrScanAction()
    val scrollState = rememberScrollState()
    var showLogoutDialog by remember { mutableStateOf(false) }
    val data = accountState.value

    LaunchedEffect(data.login, refreshAccountProfileOnEnter) {
        if (refreshAccountProfileOnEnter && data.login) {
            try {
                accountStore.client.refreshAndSaveProfile()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("AccountSettingScreen", "Failed to refresh account profile", e)
                userMessages.showShortMessage("获取用户信息失败")
            }
        }
    }

    fun navigateTo(destination: NavDestination) {
        navigator.onNavigate(destination)
    }

    val sections: @Composable () -> Unit = {
        if (data.login) {
            MochiSettingsSection(header = "账号") {
                MochiSettingsRow(
                    modifier = Modifier.testTag(ACCOUNT_SETTINGS_PROFILE_HEADER_TAG),
                    title = data.username,
                    subtitle = "查看个人主页",
                    leading = {
                        AsyncImage(
                            model = data.avatarUrl,
                            contentDescription = "头像",
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape),
                        )
                    },
                    leadingTile = true,
                    leadingSize = 44.dp,
                    chevron = true,
                    onClick = {
                        navigateTo(
                            Person(
                                id = data.id,
                                urlToken = data.urlToken ?: "",
                                name = data.username,
                            ),
                        )
                    },
                )

                if (launchQrScanner != null) {
                    MochiSettingsRow(
                        modifier = Modifier.testTag(ACCOUNT_SETTINGS_SCAN_TAG),
                        title = "扫码登录",
                        subtitle = "扫描二维码登录或切换账号",
                        chevron = true,
                        onClick = launchQrScanner,
                    )
                }

                MochiSettingsRow(
                    title = "退出登录",
                    destructive = true,
                    onClick = { showLogoutDialog = true },
                )
            }

            MochiSettingsSection(header = "我的内容") {
                MochiSettingsRow(
                    modifier = Modifier.testTag(ACCOUNT_SETTINGS_SHORTCUT_COLLECTIONS_TAG),
                    title = "收藏夹",
                    chevron = true,
                    enabled = data.urlToken != null,
                    onClick = {
                        data.urlToken?.let { token -> navigateTo(Collections(token)) }
                    },
                )
                MochiSettingsRow(
                    modifier = Modifier.testTag(ACCOUNT_SETTINGS_SHORTCUT_SUBSCRIPTIONS_TAG),
                    title = "关注订阅",
                    chevron = true,
                    onClick = {
                        navigateTo(
                            Person(
                                id = data.id,
                                urlToken = data.urlToken ?: "",
                                name = data.username,
                                jumpTo = "关注订阅",
                            ),
                        )
                    },
                )
                MochiSettingsRow(
                    modifier = Modifier.testTag(ACCOUNT_SETTINGS_SHORTCUT_NOTIFICATION_TAG),
                    title = "通知",
                    chevron = true,
                    onClick = { navigateTo(Notification) },
                )
                MochiSettingsRow(
                    modifier = Modifier.testTag(ACCOUNT_SETTINGS_SHORTCUT_HISTORY_TAG),
                    title = "浏览历史",
                    chevron = true,
                    onClick = { navigator.onNavigateTopLevel(OnlineHistory) },
                )
            }
        } else {
            MochiSettingsSection(header = "账号") {
                MochiSettingsRow(
                    modifier = Modifier.testTag(ACCOUNT_SETTINGS_LOGIN_ITEM_TAG),
                    title = "登录知乎",
                    subtitle = "登录后同步收藏、关注、通知和历史",
                    chevron = true,
                    onClick = requestLogin,
                )
            }

        }

        MochiSettingsSection(
            header = "设置",
            footer = "本软件仅供学习交流使用，应用内内容由知乎网站提供，著作权归其对应作者所有。",
        ) {
            MochiSettingsRow(
                modifier = Modifier.testTag(ACCOUNT_SETTINGS_NAVIGATION_TAG),
                title = "首页与导航",
                subtitle = "底部导航栏、启动页、创作与刷新按钮",
                chevron = true,
                onClick = { navigateTo(Account.NavigationSettings) },
            )
            MochiSettingsRow(
                modifier = Modifier.testTag(ACCOUNT_SETTINGS_APPEARANCE_TAG),
                title = "外观",
                subtitle = "配色、背景、列表、顶栏、头像与回答阅读",
                chevron = true,
                onClick = { navigateTo(Account.AppearanceSettings()) },
            )
            MochiSettingsRow(
                modifier = Modifier.testTag(ACCOUNT_SETTINGS_SYSTEM_TAG),
                title = "系统信息",
                subtitle = "catzh 版本和运行环境",
                chevron = true,
                onClick = { navigateTo(Account.SystemInfo) },
            )
            MochiSettingsRow(
                modifier = Modifier.testTag(ACCOUNT_SETTINGS_LICENSES_TAG),
                title = "开源许可",
                subtitle = "第三方组件许可证",
                chevron = true,
                onClick = { navigateTo(Account.OpenSourceLicenses) },
            )
            MochiSettingsRow(
                title = "catzh",
                subtitle = versionInfo,
            )
        }
    }

    if (embeddedInSheet) {
        sections()
    } else {
        val horizontalPadding = if (LocalMochiWidgets.current != null) 16.dp else 0.dp
        AppScaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0),
            settingsAmbientBackground = true,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag(ACCOUNT_SETTINGS_SCROLL_TAG)
                    .verticalScroll(scrollState)
                    .padding(innerPadding)
                    .padding(horizontal = horizontalPadding)
                    .padding(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                sections()
            }
        }
    }

    if (showLogoutDialog) {
        AppAlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("退出登录") },
            text = {
                Text(
                    if (accountStore.accounts.size > 1) {
                        "确定退出并移除当前登录账号吗？退出后会自动切换到另一个已保存账号。"
                    } else {
                        "确定要退出登录吗？"
                    },
                )
            },
            confirmButton = {
                AppTextButton(
                    onClick = {
                        accountStore.clear()
                        showLogoutDialog = false
                    },
                ) {
                    Text("退出")
                }
            },
            dismissButton = {
                AppTextButton(onClick = { showLogoutDialog = false }) {
                    Text("取消")
                }
            },
        )
    }
}
