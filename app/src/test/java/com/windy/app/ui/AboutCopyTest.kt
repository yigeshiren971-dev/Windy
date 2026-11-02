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
    fun aboutTaglinesMatchTheLockedTable() {
        val rows = listOf(
            "values" to "Your personal assistant on your phone",
            "values-zh" to "你手机上的私人助理",
            "values-b+zh+Hant" to "你手機上的私人助理",
            "values-es" to "Tu asistente personal en el teléfono",
            "values-pt" to "Seu assistente pessoal no celular",
            "values-ru" to "Ваш личный помощник в телефоне",
            "values-ko" to "내 휴대전화 속 개인 비서",
            "values-in" to "Asisten pribadi di ponsel Anda",
            "values-ja" to "スマホの中のあなた専用アシスタント",
        )
        val privacy = mapOf(
            "values" to "What you send Windy — messages, screen content and screenshots — goes only to the model provider you set up. Windy has no servers of its own and collects none of your data.",
            "values-zh" to "你发给 Windy 的话、屏幕内容和截图，只发给你自己设置的模型服务商。Windy 没有自己的服务器，不收集你的数据。",
            "values-b+zh+Hant" to "你發給 Windy 的話、螢幕內容和截圖，只發給你自己設定的模型服務商。Windy 沒有自己的伺服器，不收集你的資料。",
            "values-es" to "Lo que envías a Windy (mensajes, contenido de la pantalla y capturas) va solo al proveedor de modelos que configuraste. Windy no tiene servidores propios y no recoge tus datos.",
            "values-pt" to "O que você envia ao Windy — mensagens, conteúdo da tela e capturas — vai apenas para o provedor de modelo que você configurou. O Windy não tem servidores próprios e não coleta seus dados.",
            "values-ru" to "Всё, что вы отправляете Windy (сообщения, содержимое экрана и снимки), уходит только настроенному провайдеру модели. У Windy нет своих серверов, и она не собирает ваши данные.",
            "values-ko" to "Windy에 보내는 내용(메시지, 화면 내용, 스크린샷)은 직접 설정한 모델 제공업체에게만 전달돼요. Windy는 자체 서버가 없고 데이터를 수집하지 않아요.",
            "values-in" to "Apa yang Anda kirim ke Windy — pesan, isi layar, dan tangkapan layar — hanya dikirim ke penyedia model yang Anda atur. Windy tidak punya server sendiri dan tidak mengumpulkan data Anda.",
            "values-ja" to "Windy に送った内容（メッセージ、画面の内容、スクリーンショット）は、設定したモデルプロバイダーにだけ送信されます。Windy 専用のサーバーはなく、データも収集しません。",
        )
        for ((folder, tagline) in rows) {
            val texts = ResFileTexts(folder, java.util.Locale.ENGLISH)
            assertEquals(tagline, texts.strings.getValue("about_tagline"))
            val note = texts.strings.getValue("about_data_note")
            assertEquals(privacy.getValue(folder), note)
            assertFalse(note.contains("Mika"))
            assertFalse(note.contains("检查更新"))
            assertFalse(note.contains("此构建不会"))
            assertFalse(tagline.contains("替你把事办成"))
            assertFalse(tagline.contains("getting things done"))
        }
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
