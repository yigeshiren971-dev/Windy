package com.windy.app.ui

import com.windy.app.ChineseUi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.windy.app.about.ReleaseInfo
import com.windy.app.core.shell.BuiltinShellStatus
import com.windy.app.settings.AccessibilityState
import com.windy.app.settings.Prerequisites
import com.windy.app.settings.SystemStatus
import com.windy.app.ui.theme.MikaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AboutScreenTest {
    @get:Rule(order = Int.MIN_VALUE) val chinese = ChineseUi()

    @get:Rule val compose = createComposeRule()

    private val r020 = ReleaseInfo(
        "0.2.0", "Windy 0.2.0", "### 新增\n- 附件面板", "2026-11-05",
        "https://github.com/YOUR_ORG/Windy/releases/tag/v0.2.0", "https://github.com/x/mika-0.2.0.apk",
    )

    private fun about() {
        compose.setContent {
            MikaTheme { AboutScreen(versionName = "0.1.0", onBack = {}) }
        }
    }

    private fun scrollTo(text: String) {
        compose.awaitOne(text).performScrollTo()
        compose.waitForIdle()
    }

    @Test
    fun showsVersionAndPrivacyWithoutRows() {
        about()
        compose.onNodeWithText("WINDY").assertIsDisplayed()
        compose.onNodeWithText("你手机上的私人助理").assertIsDisplayed()
        compose.onNodeWithText("版本 0.1.0").assertIsDisplayed()
        compose.onNodeWithText(AboutCopy.DATA_NOTE).assertIsDisplayed()
        compose.onAllNodesWithText("Beta").assertCountEquals(0)
        compose.onAllNodesWithText("构建", substring = true).assertCountEquals(0)
        compose.onAllNodesWithText("替你把事办成", substring = true).assertCountEquals(0)
        compose.onAllNodesWithText("检查更新", substring = true).assertCountEquals(0)
        for (t in listOf("更新记录", "联系作者", "反馈问题", "开源仓库", "使用说明与参与方式", AboutCopy.AUTHOR)) {
            compose.onAllNodesWithText(t).assertCountEquals(0)
        }
        compose.onAllNodesWithTag("about-license").assertCountEquals(0)
    }

    @Test
    fun updatePromptOffersInstallOnOpen() {
        val calls = mutableListOf<String>()
        compose.setContent {
            MikaTheme {
                AppUpdatePrompt(
                    release = r020.copy(apkUrl = "https://github.com/yigeshiren971-dev/Windy/releases/download/v0.2.0/Windy-v0.2.0-arm64.apk"),
                    currentVersion = "0.1.0",
                    onOpenUrl = { calls += it },
                )
            }
        }
        compose.awaitOne("发现新版本 0.2.0")
        compose.onNodeWithText("下载更新").assertIsDisplayed()
        compose.onNodeWithText("以后再说").assertIsDisplayed()
        assertTrue(calls.isEmpty())
    }

    @Test
    fun groupSheetHasNoContactQr() {
        compose.setContent { MikaTheme { GroupSheet(onDismiss = {}) } }
        compose.awaitOne(AboutCopy.GROUP_SHEET_SUB)
        compose.onAllNodesWithTag("wechat-qr").assertCountEquals(0)
    }

    @Test
    fun updateWithoutApkStillOpensReleasePage() {
        val calls = mutableListOf<String>()
        val r = r020.copy(apkUrl = null)
        compose.setContent {
            MikaTheme { AppUpdatePrompt(release = r, currentVersion = "0.1.0", onOpenUrl = { calls += it }) }
        }
        compose.awaitOne("从 GitHub 下载").performClick()
        assertEquals(listOf(r.pageUrl), calls)
    }

    @Test
    fun downloadedUpdateOffersInstallAndDelete() {
        var installs = 0
        var deletes = 0
        compose.setContent {
            MikaTheme {
                androidx.compose.foundation.layout.Column {
                    UpdateDownloadActions(com.windy.app.about.ApkDownloadState(com.windy.app.about.DownloadPhase.Ready),
                        false, null, {}, { installs++ }, { deletes++ })
                }
            }
        }
        compose.onNodeWithText("安装更新").performClick()
        compose.onNodeWithText("删除下载").performClick()
        assertEquals(1, installs)
        assertEquals(1, deletes)
    }

    @Test
    fun downloadingShowsProgressAndCanBeCancelled() {
        var deletes = 0
        compose.setContent {
            MikaTheme {
                androidx.compose.foundation.layout.Column {
                    UpdateDownloadActions(com.windy.app.about.ApkDownloadState(com.windy.app.about.DownloadPhase.Downloading, 50, 100),
                        false, null, {}, {}, { deletes++ })
                }
            }
        }
        compose.onNodeWithText("正在下载 50%").assertIsNotEnabled()
        compose.onNodeWithText("删除下载").performClick()
        assertEquals(1, deletes)
    }

    @Test
    fun failedDownloadCanBeRetried() {
        var retries = 0
        compose.setContent {
            MikaTheme {
                androidx.compose.foundation.layout.Column {
                    UpdateDownloadActions(com.windy.app.about.ApkDownloadState(com.windy.app.about.DownloadPhase.Failed),
                        false, null, { retries++ }, {}, {})
                }
            }
        }
        compose.onNodeWithText("重新下载").performClick()
        assertEquals(1, retries)
    }

    /** 侧栏最底下一行两个:设置靠左、关于 Windy 靠右(红点在最右边);有新版时关于带红点。 */
    @Test
    fun drawerFooterHasSettingsAndAbout() {
        val calls = mutableListOf<String>()
        compose.setContent {
            MikaTheme {
                ChatDrawer(
                    Prerequisites.Check(emptyList()), DrawerSections(emptyList(), emptyList()), canSwitch = true,
                    onNew = {}, onPlans = {}, onMemory = {}, onBrowser = {},
                    onSettings = { calls += "settings" }, onOpen = {},
                    onAbout = { calls += "about" }, aboutDot = true,
                )
            }
        }
        compose.onNodeWithText("设置").assertIsDisplayed()
        compose.onNodeWithText("关于 Windy").assertIsDisplayed()
        compose.onNodeWithTag("update-dot", useUnmergedTree = true).assertExists()
        val footer = compose.onNodeWithTag("drawer-footer").getUnclippedBoundsInRoot()
        // 量文字本身(未合并的树):合并后的可点行节点比文字宽,量它判断不了左右半边
        val settings = compose.onNodeWithText("设置", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val about = compose.onNodeWithText("关于 Windy", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val dot = compose.onNodeWithTag("update-dot", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val mid = (footer.left + footer.right) / 2
        assertTrue(settings.right < mid)
        assertTrue(about.left > mid)
        // 关于那一项贴着右边:红点离行的右边只隔两层内边距(行 12dp + 项 12dp)
        assertTrue(footer.right - dot.right <= 25.dp)
        compose.onNodeWithText("设置").performClick()
        compose.onNodeWithText("关于 Windy").performClick()
        assertEquals(listOf("settings", "about"), calls)
    }

    @Test
    fun drawerFooterNoDotWithoutUpdate() {
        compose.setContent {
            MikaTheme {
                ChatDrawer(
                    Prerequisites.Check(emptyList()), DrawerSections(emptyList(), emptyList()), canSwitch = true,
                    onNew = {}, onPlans = {}, onMemory = {}, onBrowser = {}, onSettings = {}, onOpen = {},
                )
            }
        }
        compose.onNodeWithText("关于 Windy").assertIsDisplayed()
        compose.onAllNodesWithTag("update-dot", useUnmergedTree = true).assertCountEquals(0)
    }

    /** 设置首页「关于 Windy」一行:有新版写「x 可更新」带红点。 */
    @Test
    fun settingsAboutRowShowsUpdate() {
        compose.setContent {
            MikaTheme {
                SettingsContent(
                    status = SystemStatus(34, BuiltinShellStatus.Running, AccessibilityState.On, notificationsAllowed = true),
                    androidRelease = "14", mainModel = "DeepSeek", onBack = {}, onProblem = {}, onOpenModels = {},
                    versionName = "0.1.0", updateVersion = "0.2.0",
                )
            }
        }
        scrollTo("0.2.0 可更新")
        compose.onNodeWithText("0.2.0 可更新").assertIsDisplayed()
        compose.onNodeWithTag("update-dot", useUnmergedTree = true).assertExists()
    }
}
