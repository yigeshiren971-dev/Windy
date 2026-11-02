package com.windy.app.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.io.File

class MonochromeSignalTest {
    @Test
    fun darkPaletteMatchesTheApprovedHex() {
        assertEquals(Color(0xFF0A0B0D), DarkColors.bg)
        assertEquals(Color(0xFF12141A), DarkColors.surface)
        assertEquals(Color(0xFF2A2E36), DarkColors.hair)
        assertEquals(Color(0xFFF4F5F7), DarkColors.ink)
        assertEquals(Color(0xFF9AA0A8), DarkColors.ink2)
        assertEquals(Color(0xFF7D838C), DarkColors.ink3)
        assertEquals(Color(0xFFC5CAD1), DarkColors.mark)
        assertEquals(Color(0xFFE8EAED), DarkColors.bubbleStroke)
        assertEquals(Color(0xFFF4F5F7), DarkColors.accent)
        assertEquals(Color.White.copy(alpha = 0.08f), DarkColors.accentSoft)
        assertEquals(Color(0xFF0A0B0D), DarkColors.onAccent)
        assertEquals(Color(0xFF8FA892), DarkColors.ok)
        assertEquals(Color(0xFF2F3A32), DarkColors.okSoft)
        assertEquals(Color(0xFFC4A574), DarkColors.warn)
        assertEquals(Color(0xFFC4A574), DarkColors.warnSolid)
        assertEquals(Color(0xFF3A3428), DarkColors.warnSoft)
        assertEquals(Color(0xFFC98A86), DarkColors.bad)
        assertEquals(Color(0xFF3A2C2C), DarkColors.badSoft)
        assertEquals(Color(0xFF12141A), DarkColors.answer)
        assertEquals(Color(0xFF2A2E36), DarkColors.greySoft)
        assertEquals(Color(0xFF0A0B0D), DarkColors.thumb)
        assertEquals(Color(0xFF9AA0A8), DarkColors.thumbOff)
        assertEquals(Color.Transparent, DarkColors.cardShadow)
        assertEquals(Color.Transparent, DarkColors.floatShadow)
        assertEquals(
            listOf(Color(0xFFF4F5F7), Color(0xFF9AA0A8), Color(0xFF7D838C), Color(0xFF5C6168)),
            DarkColors.series,
        )
    }

    @Test
    fun lightPaletteIsTheInverseAndHasNoBlue() {
        assertEquals(Color(0xFFF4F5F7), LightColors.bg)
        assertEquals(Color(0xFFFFFFFF), LightColors.surface)
        assertEquals(Color(0xFFE6E8EC), LightColors.answer)
        assertEquals(Color(0xFFD5D8DE), LightColors.hair)
        assertEquals(Color(0xFF0A0B0D), LightColors.ink)
        assertEquals(Color(0xFF5C616A), LightColors.ink2)
        assertEquals(Color(0xFF6E747C), LightColors.ink3)
        assertEquals(Color(0xFF3A3F48), LightColors.mark)
        assertEquals(Color(0xFF0A0B0D), LightColors.bubbleStroke)
        assertEquals(Color(0xFF0A0B0D), LightColors.accent)
        assertEquals(Color.Black.copy(alpha = 0.06f), LightColors.accentSoft)
        assertEquals(Color(0xFFF4F5F7), LightColors.onAccent)
        assertEquals(Color(0xFF2F6B45), LightColors.ok)
        assertEquals(Color(0xFFE5EFE8), LightColors.okSoft)
        assertEquals(Color(0xFF8A5A12), LightColors.warn)
        assertEquals(Color(0xFFF3EBD9), LightColors.warnSoft)
        assertEquals(Color(0xFF8E3A36), LightColors.bad)
        assertEquals(Color(0xFFF6E6E4), LightColors.badSoft)
        assertEquals(Color(0xFFD5D8DE), LightColors.greySoft)
        assertEquals(Color(0xFFF4F5F7), LightColors.thumb)
        assertEquals(Color(0xFF5C616A), LightColors.thumbOff)
        assertEquals(
            listOf(Color(0xFF0A0B0D), Color(0xFF5C616A), Color(0xFF6E747C), Color(0xFFD5D8DE)),
            LightColors.series,
        )
        val banned = setOf(Color(0xFF0A7CFF), Color(0xFF3D97FF))
        assertFalse(banned.contains(LightColors.accent))
        assertFalse(banned.contains(DarkColors.accent))
    }

    @Test
    fun capsuleChromeStaysOnTheDarkIdentity() {
        assertEquals(Color(0xFF0A0B0D), CapsuleChrome.fill)
        assertEquals(Color(0xFFC5CAD1), CapsuleChrome.ring)
        assertEquals(Color(0xFFC5CAD1), CapsuleChrome.mark)
        assertEquals(Color(0xFFF4F5F7), CapsuleChrome.label)
        assertEquals(Color(0xFF9AA0A8), CapsuleChrome.secondary)
        assertEquals(Color(0xFFF4F5F7), CapsuleChrome.holdRing)
        assertEquals(Color(0xFFC4A574), CapsuleChrome.needs)
        assertEquals(Color(0xFF8FA892), CapsuleChrome.ok)
        assertEquals(Color(0xFFC98A86), CapsuleChrome.bad)
    }

    @Test
    fun typeDropsDisplayWeightAndShapesLoseTheTail() {
        assertEquals("WINDY", WINDY_WORDMARK)
        assertEquals(FontWeight.Light, MikaType.Wordmark.fontWeight)
        assertEquals(0.18.em, MikaType.Wordmark.letterSpacing)
        assertEquals(FontWeight.Medium, MikaType.LargeTitle.fontWeight)
        assertEquals(FontWeight.Medium, MikaType.Title.fontWeight)
        assertEquals(FontWeight.Medium, MikaType.BodyStrong.fontWeight)
        assertEquals(12.dp, MikaRadius.Card)
        assertEquals(12.dp, MikaRadius.Bubble)
        assertEquals(12.dp, MikaRadius.Button)
        assertEquals(12.dp, MikaRadius.BubbleTail)
    }

    @Test
    fun airflowVectorsUseTheLockedPathsAndDropTheLauncherBitmap() {
        val upper = "M 6.5 9.2 C 9.2 6.6, 14.2 6.4, 17.8 8.6"
        val lower = "M 4.2 14.6 C 8.4 11.2, 14.6 11.6, 19.6 15.4"
        val airflow = File("src/main/res/drawable/ic_airflow.xml").readText()
        val foreground = File("src/main/res/drawable/ic_launcher_foreground.xml").readText()
        val legacy = File("src/main/res/drawable/ic_launcher_legacy.xml").readText()
        val notification = File("src/main/res/drawable/ic_notification.xml").readText()
        val launcher = File("src/main/res/mipmap-anydpi-v26/ic_launcher.xml").readText()
        for (xml in listOf(airflow, foreground, legacy, notification)) {
            assert(xml.contains(upper)) { xml }
            assert(xml.contains(lower)) { xml }
        }
        assert(airflow.contains("android:strokeWidth=\"1.5\""))
        assert(foreground.contains("#FFC5CAD1"))
        assert(notification.contains("#FFFFFFFF"))
        assertFalse(notification.contains("M5.07"))
        assert(launcher.contains("@color/launcher_background"))
        assert(launcher.contains("@drawable/ic_launcher_foreground"))
        assertFalse(launcher.contains("windy_launcher_art"))
        assertFalse(File("src/main/res/drawable-nodpi/windy_launcher_art.png").exists())
        val textExt = setOf("kt", "xml", "kts")
        val src = File("src/main").walkTopDown().filter { it.isFile && it.extension in textExt }
        val hit = src.firstOrNull { it.readText().contains("windy_launcher_art") }
        assertEquals(null, hit?.path)
    }

    @Test
    fun sharedChromeSourceDropsGlassShadowAndBlueCopy() {
        val controls = File("src/main/java/com/windy/app/ui/components/Controls.kt").readText()
        val surfaces = File("src/main/java/com/windy/app/ui/components/Surfaces.kt").readText()
        val rows = File("src/main/java/com/windy/app/ui/components/Rows.kt").readText()
        assert(controls.contains("val thumbColor = if (checked) c.bg else c.ink2"))
        assertFalse(controls.contains("drawCircle(ring"))
        assertFalse(controls.contains("FontWeight.SemiBold"))
        assert(controls.contains("RoundedCornerShape(12.dp)"))
        assertFalse(surfaces.contains("shadow("))
        assertFalse(surfaces.contains("BlurEffect"))
        assert(surfaces.contains(".border(1.dp, colors.hair, shape)"))
        assert(rows.contains("private val TextStartWithIcon = 52.dp"))
        assert(rows.contains("strokeWidth = 1.dp.toPx()"))
        assert(rows.contains(".height(1.dp)"))
        assertFalse(rows.contains("MikaSize.Tile"))
    }

    @Test
    fun chatChromeIsOutlineBubbleAndPlainComposer() {
        val chat = File("src/main/java/com/windy/app/ui/ChatScreen.kt").readText()
        assert(chat.contains("AirflowMark(20.dp)"))
        assert(chat.contains("WINDY_WORDMARK"))
        assert(chat.contains("MikaType.Wordmark"))
        assert(chat.contains(".border(1.dp, colors.bubbleStroke, MikaShapes.UserBubble)"))
        assertFalse(chat.contains("background(colors.accent, MikaShapes.UserBubble)"))
        assertFalse(chat.contains("Brush."))
        assertFalse(chat.contains("GlassBar("))
        assert(chat.contains("padding(start = 16.dp, end = 16.dp"))
        assertFalse(chat.contains("background(if (canSend) c.accent"))
        val drawer = File("src/main/java/com/windy/app/ui/ChatDrawer.kt").readText()
        assert(drawer.contains("AirflowMark("))
        assertFalse(drawer.contains("MikaLogo("))
    }

    @Test
    fun capsuleUsesDarkIdentityAndNoShadow() {
        val body = File("src/main/java/com/windy/app/capsule/CapsuleContent.kt").readText()
        val voice = File("src/main/java/com/windy/app/capsule/CapsuleVoice.kt").readText()
        val card = File("src/main/java/com/windy/app/capsule/CapsuleCardContent.kt").readText()
        assert(body.contains("CapsuleChrome.fill"))
        assert(body.contains("CapsuleChrome.ring"))
        assert(body.contains("CapsuleChrome.holdRing"))
        assert(body.contains("CapsuleChrome.needs"))
        assert(body.contains("AirflowMark(LogoSize, tint = CapsuleChrome.mark)"))
        assertFalse(body.contains("shadowElevation"))
        assertFalse(body.contains("shadow("))
        assertFalse(body.contains("c.accent"))
        assertFalse(voice.contains("c.accent"))
        assertFalse(card.contains("MikaLogo("))
        assertFalse(card.contains("Brush."))
    }

    @Test
    fun sheetsUseTwelveDpAndWelcomeHasNoBitmapShadow() {
        val welcome = File("src/main/java/com/windy/app/ui/WelcomeScreen.kt").readText()
        assert(welcome.contains("AirflowMark(48.dp)"))
        assertFalse(welcome.contains("shadow("))
        assertFalse(welcome.contains("FontWeight.SemiBold"))
        val sheets = listOf(
            "src/main/java/com/windy/app/ui/components/ActionSheet.kt",
            "src/main/java/com/windy/app/ui/AboutScreen.kt",
            "src/main/java/com/windy/app/ui/VoiceHold.kt",
            "src/main/java/com/windy/app/ui/AccountSignIn.kt",
            "src/main/java/com/windy/app/ui/BrowserPageAsk.kt",
            "src/main/java/com/windy/app/ui/BrowserPageParts.kt",
            "src/main/java/com/windy/app/ui/DiagnosticsSheet.kt",
            "src/main/java/com/windy/app/ui/ModelsScreen.kt",
        ).joinToString("\n") { File(it).readText() }
        assertFalse(sheets.contains("topStart = 20.dp"))
        assertFalse(sheets.contains("topStart = 22.dp"))
        assertFalse(sheets.contains("topStart = 28.dp"))
        assert(sheets.contains("MikaShapes.Sheet"))
        assertFalse(File("src/main/java/com/windy/app/ui/BrowserPageAsk.kt").readText().contains("0xFF111111"))
        val settings = File("src/main/java/com/windy/app/ui/SettingsScreen.kt").readText()
        assertFalse(settings.contains("Color(0x"))
        assert(settings.contains("GroupCard"))
    }

    @Test
    fun splashWindowIsBlackAndReducedMotionSkipsTheOverlay() {
        val day = File("src/main/res/values/themes.xml").readText()
        val night = File("src/main/res/values-night/themes.xml").readText()
        assert(day.contains("<color name=\"mika_bg\">#000000</color>"))
        assert(night.contains("<color name=\"mika_bg\">#000000</color>"))
        val main = File("src/main/java/com/windy/app/ui/MainActivity.kt").readText()
        assert(main.contains("private const val SPLASH_IN_MS = 400"))
        assert(main.contains("private const val SPLASH_HOLD_MS = 200"))
        assert(main.contains("private const val SPLASH_OUT_MS = 240"))
        assert(main.contains("AirflowMark(48.dp, tint = DarkColors.mark)"))
        assert(main.contains("if (reduceMotion) return@LaunchSplash content()"))
        assert(main.contains("LaunchSplash(reduceMotion = reduce)"))
        assertFalse(main.contains("class SplashActivity"))
    }

    @Test
    fun appVersionIsOneZeroEight() {
        val gradle = File("build.gradle.kts").readText()
        assert(gradle.contains("versionCode = 36"))
        assert(gradle.contains("versionName = \"1.0.8\""))
        val feed = File("../updates/latest.json").readText()
        assert(feed.contains("\"version\": \"1.0.7\""))
        assert(feed.contains("\"versionCode\": 35"))
    }

    @Test
    fun themeSourceKeepsNoMikaBlue() {
        val colors = File("src/main/java/com/windy/app/ui/theme/Colors.kt").readText()
        assertFalse(colors.contains("0A7CFF"))
        assertFalse(colors.contains("3D97FF"))
    }
}
