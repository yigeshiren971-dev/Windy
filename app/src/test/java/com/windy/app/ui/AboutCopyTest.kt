package com.windy.app.ui

import org.junit.Rule
import com.windy.app.i18n.ChineseTexts
import com.windy.app.i18n.ResFileTexts
import com.windy.app.i18n.UiText
import com.windy.app.about.CheckStatus
import com.windy.app.about.ReleaseInfo
import com.windy.app.about.UpdateState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AboutCopyTest {
    @get:Rule val texts = ChineseTexts()

    private val r020 = ReleaseInfo("0.2.0", "Windy 0.2.0", "- 新", "2026-11-05", "https://github.com/YOUR_ORG/Windy/releases/tag/v0.2.0", null)
    private val r010 = r020.copy(version = "0.1.0")

    @Test
    fun aboutCopyDropsSloganAndUpdateDisclaimer() {
        assertEquals("你手机上的私人助理", AboutCopy.TAGLINE)
        assertFalse(AboutCopy.TAGLINE.contains("替你把事办成"))
        assertTrue(AboutCopy.DATA_NOTE.startsWith("你发给 Windy 的话"))
        assertTrue(AboutCopy.DATA_NOTE.contains("不收集你的数据"))
        assertFalse(AboutCopy.DATA_NOTE.contains("检查更新"))
        assertFalse(AboutCopy.DATA_NOTE.contains("此构建不会"))
        assertEquals("你手機上的私人助理", ResFileTexts.traditional.strings.getValue("about_tagline"))
        assertFalse(ResFileTexts.traditional.strings.getValue("about_data_note").contains("檢查更新"))
    }

    @Test
    fun checkRowStates() {
        assertEquals(AboutCopy.CheckValue(null), AboutCopy.checkValue(UpdateState()))
        assertTrue(AboutCopy.checkValue(UpdateState(status = CheckStatus.Checking)).spinner)
        // 连不上但早先查到过新版:照样提示有新版
        assertTrue(AboutCopy.checkValue(UpdateState(latest = r020, update = r020, status = CheckStatus.Failed)).dot)
    }

    /** 联系作者面板:中文界面微信码在前;英文界面 X 群聊在前。 */
    @Test
    fun xGroupFirstOnlyInEnglish() {
        assertFalse(AboutCopy.X_GROUP_FIRST)
        UiText.source = ResFileTexts.traditional
        assertFalse(AboutCopy.X_GROUP_FIRST)
        UiText.source = ResFileTexts.english
        assertTrue(AboutCopy.X_GROUP_FIRST)
    }
}
