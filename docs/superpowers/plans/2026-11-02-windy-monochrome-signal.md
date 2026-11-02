# Windy Monochrome Signal Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Replace Mika’s blue, tailed, glass chrome with the Monochrome Signal palette, airflow mark, and flat controls, while product behavior and the locked Windy 1.0.7 About copy stay as they are.

**Architecture:** One theme object (`MikaColors` / `MikaType` / `MikaShapes`) feeds every screen. `accent` becomes primary text, so leftover accent call sites turn monochrome instead of staying blue. Shared controls (`MikaButton`, `MikaCard`, `MikaSwitch`, `IconTile`, `GlassBar`) change once. Chat, the capsule, welcome, and About then adjust layout that tokens cannot express (outline bubbles, the dark-identity capsule, the wordmark, the splash). Kotlin names that start with `Mika` stay.

**Tech Stack:** Kotlin, Jetpack Compose, existing Windy Android app theme/components. JDK 17. Commands run from the repo root with `./gradlew`.

## Global Constraints

Every task includes this section. Do not rename `MikaTheme`, `MikaColors`, `MikaButton`, `MikaLogo`, `MikaIcons`, `MikaType`, `MikaShapes`, `MikaMotion`, packages, or resource ids. `ThemeMode` (`System` / `Light` / `Dark` in `app/src/main/java/com/windy/app/ui/theme/Theme.kt`) stays. Light is the inverse palette, not Mika blue. No screen hard-codes a brand hex except the single `CapsuleChrome` object and the vector/XML resources named in this plan. No brush is a gradient.

Dark tokens: background `#0A0B0D`, surface `#12141A`, divider `#2A2E36`, primary text `#F4F5F7`, secondary text `#9AA0A8`, tertiary text `#7D838C`, mark `#C5CAD1`, user bubble stroke `#E8EAED`. Pressed/focused wash is white at 8% opacity. `MikaColors.accent` is `#F4F5F7`. `accentSoft` is that white 8% wash. `onAccent` is `#0A0B0D`.

Light tokens: background `#F4F5F7`, surface `#FFFFFF`, assistant panel `#E6E8EC`, divider `#D5D8DE`, primary text `#0A0B0D`, secondary text `#5C616A`, tertiary text `#6E747C`, mark `#3A3F48`, user bubble stroke `#0A0B0D`. Pressed wash is black at 6% opacity. `accent` is `#0A0B0D`. `onAccent` is `#F4F5F7`.

Status only (text, dots, icon tints). Never on the logo, wordmark, bubbles, primary buttons, or the capsule’s idle ring. Dark text / dark soft ground / light text: success `#8FA892` / `#2F3A32` / `#2F6B45`; needs-you `#C4A574` / `#3A3428` / `#8A5A12`; error `#C98A86` / `#3A2C2C` / `#8E3A36`. Light status grounds: success `#E5EFE8`, needs-you `#F3EBD9`, error `#F6E6E4`.

Chart series, dark: `#F4F5F7`, `#9AA0A8`, `#7D838C`, `#5C6168`. Light: `#0A0B0D`, `#5C616A`, `#6E747C`, `#D5D8DE`. A series that encodes status uses the status text color.

No token keeps `#0A7CFF` or `#3D97FF`.

Airflow mark, viewBox `0 0 24 24`, fill none, stroke width `1.5`, round caps and joins:

- Upper, shorter arc: `M 6.5 9.2 C 9.2 6.6, 14.2 6.4, 17.8 8.6`
- Lower, longer arc: `M 4.2 14.6 C 8.4 11.2, 14.6 11.6, 19.6 15.4`

Mark sizes: 20dp chat bar, 48dp splash, 72dp About. Dark mark `#C5CAD1`. Light mark `#3A3F48`. Launcher: `#C5CAD1` on `#0A0B0D`. Notification icon is the same two arcs, white, system-tinted. Delete `windy_launcher_art` and stop referencing it from `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`. Pre-adaptive fallback is the same square with a corner radius of 22% of the side.

Wordmark is the Latin capitals `WINDY`, platform sans, `FontWeight.Light`, letter-spacing `0.18.em`. Do not bundle a font file. `MikaType.LargeTitle`, `Title`, and `BodyStrong` are `FontWeight.Medium`. UI labels are Regular or Medium. Light is only the wordmark.

Spacing stays 8 / 16 / 24, page inset 16dp. Corners are 12dp on bubbles (all four corners), assistant panels, inputs, buttons, and the top of sheets. The 20dp bubble with a 6dp tail goes away.

About content, every locale, and nothing else on that screen:

| Locale | Tagline | Privacy paragraph |
| --- | --- | --- |
| zh | 你手机上的私人助理 | 你发给 Windy 的话、屏幕内容和截图，只发给你自己设置的模型服务商。Windy 没有自己的服务器，不收集你的数据。 |
| zh-Hant | 你手機上的私人助理 | 你發給 Windy 的話、螢幕內容和截圖，只發給你自己設定的模型服務商。Windy 沒有自己的伺服器，不收集你的資料。 |
| default (en) | Your personal assistant on your phone | What you send Windy — messages, screen content and screenshots — goes only to the model provider you set up. Windy has no servers of its own and collects none of your data. |
| es | Tu asistente personal en el teléfono | Lo que envías a Windy (mensajes, contenido de la pantalla y capturas) va solo al proveedor de modelos que configuraste. Windy no tiene servidores propios y no recoge tus datos. |
| pt | Seu assistente pessoal no celular | O que você envia ao Windy — mensagens, conteúdo da tela e capturas — vai apenas para o provedor de modelo que você configurou. O Windy não tem servidores próprios e não coleta seus dados. |
| ru | Ваш личный помощник в телефоне | Всё, что вы отправляете Windy (сообщения, содержимое экрана и снимки), уходит только настроенному провайдеру модели. У Windy нет своих серверов, и она не собирает ваши данные. |
| ko | 내 휴대전화 속 개인 비서 | Windy에 보내는 내용(메시지, 화면 내용, 스크린샷)은 직접 설정한 모델 제공업체에게만 전달돼요. Windy는 자체 서버가 없고 데이터를 수집하지 않아요. |
| in | Asisten pribadi di ponsel Anda | Apa yang Anda kirim ke Windy — pesan, isi layar, dan tangkapan layar — hanya dikirim ke penyedia model yang Anda atur. Windy tidak punya server sendiri dan tidak mengumpulkan data Anda. |
| ja | スマホの中のあなた専用アシスタント | Windy に送った内容（メッセージ、画面の内容、スクリーンショット）は、設定したモデルプロバイダーにだけ送信されます。Windy 専用のサーバーはなく、データも収集しません。 |

About shows one version line from `about_version` and `versionName` only. It does not show a Beta chip, a build hash, 检查更新, 更新记录, 联系作者, 反馈问题, 关注作者, 开源仓库, 使用说明, the license link, or the author line. No privacy string contains a Mika update disclaimer. Do not delete the update/feedback string resources; `AppUpdatePrompt` still uses them. Those sheets are not opened from `AboutScreen`.

Forbidden: the Mika launcher illustration and any use of `windy_launcher_art`; a letter W, Mika letterforms, or a cartoon as the mark; color gradients, including the composer fade; blue accent chrome (`#0A7CFF`, `#3D97FF`) on buttons, bubbles, switches, links, or the capsule; accent-colored buttons, circular glass icon buttons, and chunky elevated card stacks; Bold or Black display titles.

Out of scope: feature, navigation, and copy changes outside About; renaming `Mika*` symbols; `docs/media/`; editing `updates/latest.json` (it stays the published 1.0.7 feed until a release is uploaded).

Version for the release task: `versionName` `1.0.8`, `versionCode` `36` (current values on this branch are `1.0.7` and `35`).

## File structure

- `app/src/main/java/com/windy/app/ui/theme/Colors.kt` — palette, plus `CapsuleChrome` for the overlay that stays dark in both app themes.
- `app/src/main/java/com/windy/app/ui/theme/Tokens.kt` — type weights, `Wordmark`, 12dp shapes, `WINDY_WORDMARK`.
- `app/src/main/java/com/windy/app/ui/theme/Theme.kt` — unchanged API (`MikaTheme`, `appearanceDark`, `MikaMotion`, `animationsOff`). Material `primary` already copies `accent`.
- `app/src/main/res/drawable/ic_airflow.xml` — the one in-app mark.
- `app/src/main/res/drawable/ic_launcher_foreground.xml`, `app/src/main/res/values/colors.xml` (`launcher_background`), `app/src/main/res/drawable/ic_launcher_legacy.xml`, `app/src/main/res/drawable/ic_notification.xml`, `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`.
- `app/src/main/java/com/windy/app/ui/components/Logo.kt` — `AirflowMark`, `MikaLogo`.
- `app/src/main/java/com/windy/app/ui/components/Controls.kt` — switch, buttons, top bar.
- `app/src/main/java/com/windy/app/ui/components/Surfaces.kt` — flat groups, panel surface, no shadow, flat `GlassBar`.
- `app/src/main/java/com/windy/app/ui/components/Rows.kt` — bare icons, 1dp hairlines.
- `app/src/main/java/com/windy/app/ui/ChatScreen.kt` — bubbles, composer, spinner arc.
- `app/src/main/java/com/windy/app/capsule/CapsuleContent.kt` and `CapsuleVoice.kt` — dark-identity capsule.
- `app/src/main/java/com/windy/app/ui/WelcomeScreen.kt`, sheet call sites, `ChatDrawer.kt`.
- `app/src/main/java/com/windy/app/ui/AboutScreen.kt` and `strings_about.xml` taglines.
- `app/src/main/java/com/windy/app/ui/MainActivity.kt` and both `themes.xml` files — black splash.
- `app/build.gradle.kts` — version bump only in the last task.
- `app/src/test/java/com/windy/app/ui/theme/MonochromeSignalTest.kt` — JVM contract. `AboutCopyTest` and `AboutScreenTest` lock About copy.

`SettingsScreen.kt` already builds groups with `GroupCard` and `ListRow`. It picks up the flat list from Task 3. Do not restyle it separately.

---

### Task 1: Theme tokens

**Files:**
- Modify: `app/src/main/java/com/windy/app/ui/theme/Colors.kt`
- Modify: `app/src/main/java/com/windy/app/ui/theme/Tokens.kt`
- Create: `app/src/test/java/com/windy/app/ui/theme/MonochromeSignalTest.kt`
- Test: `app/src/test/java/com/windy/app/ui/theme/MonochromeSignalTest.kt`

**Interfaces:**
- Consumes: existing `MikaColors` field names (`bg`, `surface`, `fill`, `ink`, `ink2`, `ink3`, `hair`, `edge`, `accent`, `accentSoft`, `onAccent`, `ok`, `okSoft`, `warn`, `warnSolid`, `warnSoft`, `bad`, `badSoft`, `neutralSoft`, `answer`, `greySoft`, `glass`, `glassEdge`, `cardShadow`, `floatShadow`, `thumb`, `series`, `seriesOther`, `grid`, `isDark`).
- Produces: three new fields on `MikaColors`, in this order, immediately after `thumb`: `mark: Color`, `bubbleStroke: Color`, `thumbOff: Color`. `DarkColors` and `LightColors` use the hex in Global Constraints. `object CapsuleChrome` in the same file, with `val fill`, `ring`, `mark`, `label`, `secondary`, `holdRing`, `needs`, `ok`, `bad`, all `Color`. `const val WINDY_WORDMARK = "WINDY"` in `Tokens.kt`. `MikaType.Wordmark` is `TextStyle(fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.Light, letterSpacing = 0.18.em)`. `LargeTitle`, `Title`, and `BodyStrong` use `FontWeight.Medium`. `MikaRadius.Card`, `Bubble`, and `Button` are `12.dp`. `MikaShapes.UserBubble` and `AnswerBubble` are `RoundedCornerShape(12.dp)`. `MikaShapes.Sheet` is `RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)`.

- [ ] **Step 1: Write the failing test**

Create `app/src/test/java/com/windy/app/ui/theme/MonochromeSignalTest.kt`:

```kotlin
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
    fun themeSourceKeepsNoMikaBlue() {
        val colors = File("src/main/java/com/windy/app/ui/theme/Colors.kt").readText()
        assertFalse(colors.contains("0A7CFF"))
        assertFalse(colors.contains("3D97FF"))
    }
}
```

- [ ] **Step 2: Run the test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.theme.MonochromeSignalTest`

Expected: FAIL. `mark`, `bubbleStroke`, `thumbOff`, `CapsuleChrome`, `WINDY_WORDMARK`, or `MikaType.Wordmark` is unresolved, or an assertion on the old blue hex fails.

- [ ] **Step 3: Write the tokens**

In `Colors.kt`, add the three fields after `thumb` and pass them from both palettes. Opaque colors use the eight-digit `Color(0xFF......)` values asserted above. `accentSoft` and `fill` must be the same expression the test uses: `Color.White.copy(alpha = 0.08f)` on dark and `Color.Black.copy(alpha = 0.06f)` on light. Do not substitute `0x14FFFFFF` or `0x0F000000`; those bytes are not equal to the float alphas. Also set `edge` equal to `hair`, `glass` equal to `bg`, `glassEdge` equal to `hair`, `neutralSoft` to `Color.Transparent`, and `grid` equal to `hair`. `seriesOther` is the last chart color (`#5C6168` dark, `#D5D8DE` light). `isDark` stays `true` / `false`.

Append in the same file:

```kotlin
/** Overlay chrome. The capsule uses this in both app themes, so Light mode cannot bring back a light card or a blue ring. */
object CapsuleChrome {
    val fill = Color(0xFF0A0B0D)
    val ring = Color(0xFFC5CAD1)
    val mark = Color(0xFFC5CAD1)
    val label = Color(0xFFF4F5F7)
    val secondary = Color(0xFF9AA0A8)
    val holdRing = Color(0xFFF4F5F7)
    val needs = Color(0xFFC4A574)
    val ok = Color(0xFF8FA892)
    val bad = Color(0xFFC98A86)
}
```

In `Tokens.kt`, add `import androidx.compose.ui.unit.em` and:

```kotlin
const val WINDY_WORDMARK = "WINDY"
```

Set `LargeTitle`, `Title`, and `BodyStrong` to `FontWeight.Medium`. Add:

```kotlin
val Wordmark = TextStyle(fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.Light, letterSpacing = 0.18.em)
```

Set `MikaRadius.Card`, `Bubble`, and `Button` to `12.dp`. Replace the tailed shapes:

```kotlin
val UserBubble = RoundedCornerShape(MikaRadius.Bubble)
val AnswerBubble = RoundedCornerShape(MikaRadius.Bubble)
val Sheet = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
```

Leave `MikaRadius.BubbleTail` declared so existing mentions still compile, and set it to `12.dp`. Do not use it in `UserBubble` or `AnswerBubble`.

`Theme.kt` already maps `primary = c.accent` and `onPrimary = c.onAccent`. Do not edit that function.

- [ ] **Step 4: Run the test to verify it passes**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.theme.MonochromeSignalTest`

Expected: BUILD SUCCESSFUL. Every test in `MonochromeSignalTest` passes.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/windy/app/ui/theme/Colors.kt app/src/main/java/com/windy/app/ui/theme/Tokens.kt app/src/test/java/com/windy/app/ui/theme/MonochromeSignalTest.kt
git commit -m "feat: monochrome signal theme tokens"
```

---

### Task 2: Airflow mark and launcher icons

**Files:**
- Create: `app/src/main/res/drawable/ic_airflow.xml`
- Create: `app/src/main/res/drawable/ic_launcher_foreground.xml`
- Create: `app/src/main/res/drawable/ic_launcher_legacy.xml`
- Create: `app/src/main/res/values/colors.xml` if that file does not exist; otherwise add the color to the existing file
- Modify: `app/src/main/res/drawable/ic_notification.xml`
- Modify: `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`
- Modify: `app/src/main/res/values/themes.xml` (add `xmlns:tools` and `tools:keep` only)
- Modify: `app/src/main/java/com/windy/app/ui/components/Logo.kt`
- Delete: `app/src/main/res/drawable-nodpi/windy_launcher_art.png`
- Test: `app/src/test/java/com/windy/app/ui/theme/MonochromeSignalTest.kt`

**Interfaces:**
- Consumes: `MikaTheme.colors.mark` and `R.drawable.ic_airflow`.
- Produces: `@Composable fun AirflowMark(size: Dp, modifier: Modifier = Modifier, tint: Color = MikaTheme.colors.mark)`. `MikaLogo(size, modifier, corner)` keeps its signature and draws `AirflowMark(size, modifier)` with no bitmap clip. `corner` stays in the signature so `ChatDrawer`, `CapsuleContent`, and `CapsuleCardContent` still compile; the mark is not cropped. `R.drawable.ic_notification` is the white two-arc silhouette. `R.color.launcher_background` is `#0A0B0D`.

- [ ] **Step 1: Write the failing test**

Add this test to `MonochromeSignalTest`:

```kotlin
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
```

- [ ] **Step 2: Run the test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.theme.MonochromeSignalTest.airflowVectorsUseTheLockedPathsAndDropTheLauncherBitmap`

Expected: FAIL because `ic_airflow.xml` does not exist or `windy_launcher_art` is still referenced.

- [ ] **Step 3: Add the vectors and point the logo at them**

`app/src/main/res/drawable/ic_airflow.xml` (black stroke so Compose `tint` can recolor it):

```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#00000000"
        android:pathData="M 6.5 9.2 C 9.2 6.6, 14.2 6.4, 17.8 8.6"
        android:strokeWidth="1.5"
        android:strokeColor="#FF000000"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
    <path
        android:fillColor="#00000000"
        android:pathData="M 4.2 14.6 C 8.4 11.2, 14.6 11.6, 19.6 15.4"
        android:strokeWidth="1.5"
        android:strokeColor="#FF000000"
        android:strokeLineCap="round"
        android:strokeLineJoin="round" />
</vector>
```

`ic_launcher_foreground.xml` is the same vector with both `strokeColor` values `#FFC5CAD1`.

`app/src/main/res/values/colors.xml` contains `<color name="launcher_background">#0A0B0D</color>`.

`ic_launcher_legacy.xml` is viewport `108` by `108`: a filled `#FF0A0B0D` round-rect with corner radius `23.76` (22% of 108), then a `<group android:translateX="21" android:translateY="21" android:scaleX="2.75" android:scaleY="2.75">` holding the same two path strings, stroke `#FFC5CAD1`, stroke width `1.5`, round caps and joins, fill `#00000000`.

Replace `ic_notification.xml` with the two arcs, viewport 24, `strokeColor="#FFFFFFFF"`, `strokeWidth="1.5"`, fill `#00000000`. Delete the two-block bridge path.

Replace `mipmap-anydpi-v26/ic_launcher.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@color/launcher_background" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
    <monochrome android:drawable="@drawable/ic_airflow" />
</adaptive-icon>
```

On the `<resources>` tag of `app/src/main/res/values/themes.xml`, add `xmlns:tools="http://schemas.android.com/tools"` and `tools:keep="@drawable/ic_launcher_legacy"` so the pre-adaptive fallback is not stripped. Do not change `mika_bg` in this task.

Delete `app/src/main/res/drawable-nodpi/windy_launcher_art.png`.

Replace `Logo.kt`:

```kotlin
package com.windy.app.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import com.windy.app.R
import com.windy.app.ui.theme.MikaTheme

/** Airflow mark. Tint defaults to the theme mark (silver on dark, ink-gray on light). */
@Composable
fun AirflowMark(size: Dp, modifier: Modifier = Modifier, tint: Color = MikaTheme.colors.mark) {
    Icon(painterResource(R.drawable.ic_airflow), contentDescription = null, modifier.size(size), tint = tint)
}

/**
 * Windy mark. [corner] remains so existing call sites compile.
 * The stroke is not clipped; About and the launcher draw the rounded square themselves.
 */
@Composable
fun MikaLogo(size: Dp, modifier: Modifier = Modifier, corner: Dp = size * 0.22f) {
    corner.hashCode()
    AirflowMark(size, modifier)
}
```

`AboutScreen.kt` and `WelcomeScreen.kt` still call `painterResource(R.drawable.windy_launcher_art)` until Tasks 6 and 7. The source walk in this test will fail until those two call sites are gone. Change them in this task only enough to compile and drop the bitmap: `WelcomeScreen` uses `AirflowMark(48.dp)` in place of the `Image` of `windy_launcher_art` (shadow and crop move in Task 6), and `AboutScreen` uses `AirflowMark(72.dp)` in place of its `Image`. Leave the rest of those screens for Tasks 6 and 7.

- [ ] **Step 4: Run the test to verify it passes**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.theme.MonochromeSignalTest`

Expected: BUILD SUCCESSFUL.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/res app/src/main/java/com/windy/app/ui/components/Logo.kt app/src/main/java/com/windy/app/ui/AboutScreen.kt app/src/main/java/com/windy/app/ui/WelcomeScreen.kt app/src/test/java/com/windy/app/ui/theme/MonochromeSignalTest.kt
git commit -m "feat: airflow mark replaces the launcher bitmap"
```

---

### Task 3: Shared buttons, lists, switches, and icons

**Files:**
- Modify: `app/src/main/java/com/windy/app/ui/components/Controls.kt`
- Modify: `app/src/main/java/com/windy/app/ui/components/Surfaces.kt`
- Modify: `app/src/main/java/com/windy/app/ui/components/Rows.kt`
- Modify: `app/src/main/java/com/windy/app/ui/components/StepLine.kt` (comments only if the words still say “blue”; colors already come from `c.accent` / status tokens)
- Test: `app/src/test/java/com/windy/app/ui/theme/MonochromeSignalTest.kt`

**Interfaces:**
- Consumes: `c.accent`, `c.onAccent`, `c.bg`, `c.ink`, `c.ink2`, `c.hair`, `c.greySoft`, `c.thumb` is no longer read by `MikaSwitch`. `MikaShapes.Button` is 12dp. `MikaShapes.Sheet` exists but is applied in Task 6.
- Produces: `MikaSwitch` checked track `c.accent`, checked thumb `c.bg`, unchecked track `c.greySoft`, unchecked thumb `c.ink2`, no thumb shadow. `MikaButton` primary fill `c.accent` with label `c.onAccent`; secondary and tonal are a 1dp `c.hair` border and an `c.ink` label with no fill; text is an `c.ink` label with no fill. All three `ButtonSize` text styles use `FontWeight.Medium`. `ButtonSize.Small` shape is `RoundedCornerShape(12.dp)`. `MikaCard` / `GroupCard` are page background, no fill, no shadow, no border. `Modifier.cardSurface` is `background(colors.surface, shape).border(1.dp, colors.hair, shape)` and does not call `shadow`. `Modifier.floatShadow` returns `this`. `GlassBar` ignores blur and draws `c.bg` with a 1dp `c.hair` border and no shadow. `IconTile` draws `MikaSize.Icon` with no 30dp block; `TileTone.Neutral` and `TileTone.Accent` tint `c.ink`; status tones tint `ok` / `warn` / `bad`. `TextStartWithIcon` is `52.dp`. Hairlines are 1dp.

- [ ] **Step 1: Write the failing test**

Add to `MonochromeSignalTest`:

```kotlin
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
```

- [ ] **Step 2: Run the test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.theme.MonochromeSignalTest.sharedChromeSourceDropsGlassShadowAndBlueCopy`

Expected: FAIL. The assertions above do not match the current glass, shadow, and 30dp tile code.

- [ ] **Step 3: Restyle the shared components**

`MikaSwitch`: delete the `ring` circle. Track color stays `if (checked) c.accent else c.greySoft`. Thumb is `val thumbColor = if (checked) c.bg else c.ink2`. Draw that circle only.

`MikaButton`:

```kotlin
val bordered = kind == ButtonKind.Secondary || kind == ButtonKind.Tonal
val bg = if (kind == ButtonKind.Primary) c.accent else Color.Transparent
val fg = if (kind == ButtonKind.Primary) c.onAccent else c.ink
Box(
    modifier
        .background(bg, shape)
        .then(if (bordered) Modifier.border(1.dp, c.hair, shape) else Modifier)
        .clip(shape)
        .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
        .alpha(if (enabled) 1f else 0.45f)
        .height(size.height)
        .padding(horizontal = size.padding),
    contentAlignment = Alignment.Center,
) {
    Text(text, style = size.text, color = fg, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
}
```

Change every `FontWeight.SemiBold` in `Controls.kt` (`PillText`, all three `ButtonSize` styles, `TagText`) to `FontWeight.Medium`. `ButtonSize.Small` shape becomes `RoundedCornerShape(12.dp)`. `SegmentedControl` drops the `shadow(1.dp, ...)` call; the selected segment is `background(c.surface, SegmentInner)` only. `BarIconButton` does not call `floatShadow`. Its badge is an 8dp disk of `c.ink` with no accent color. `StatusPill` `PillTone.Accent` uses `c.accentSoft` to `c.ink` (primary text, not a second hue). `ProgressDots` current dash uses `c.ink`. `CapabilityTag` accent tone uses `c.accentSoft` to `c.ink`.

`cardSurface`:

```kotlin
fun Modifier.cardSurface(colors: MikaColors, shape: Shape = MikaShapes.Card): Modifier =
    background(colors.surface, shape).border(1.dp, colors.hair, shape)
```

```kotlin
@Suppress("UNUSED_PARAMETER")
fun Modifier.floatShadow(colors: MikaColors, shape: Shape): Modifier = this
```

`MikaCard` is `Column(modifier.fillMaxWidth().background(MikaTheme.colors.bg), content = content)` with no `cardSurface` and no `clip` of a filled card. `GroupCard` still adds `padding(bottom = 12.dp)` and calls `MikaCard`.

`StateCard` does not use `MikaCard`. It uses `Modifier.cardSurface(c, MikaShapes.UserBubble)` (12dp) and `padding(bottom = 12.dp)`. Replace the 36dp circle with `Icon(icon, null, Modifier.size(MikaSize.Icon), tint = fg)` where `fg` is `c.ink` for `TileTone.Neutral` and `TileTone.Accent`, and the status color otherwise. No filled circle behind the icon.

`GlassBar`: delete the graphics-layer blur, the `floatShadow`, and the translucent `c.glass` fill. The row is `modifier.fillMaxWidth().border(1.dp, c.hair, shape).background(c.bg, shape).heightIn(min = MikaSize.Composer).padding(6.dp)`. Keep the `backdrop` parameter so `VoiceHold` still compiles; do not read it. `rememberGlassBackdrop` may keep returning a backdrop; chat stops passing it in Task 4.

`IconTile`:

```kotlin
@Composable
fun IconTile(icon: ImageVector, tone: TileTone = TileTone.Neutral) {
    val c = MikaTheme.colors
    val fg = when (tone) {
        TileTone.Neutral, TileTone.Accent -> c.ink
        TileTone.Ok -> c.ok
        TileTone.Warn -> c.warn
        TileTone.Bad -> c.bad
    }
    Icon(icon, null, Modifier.size(MikaSize.Icon), tint = fg)
}
```

`TextStartWithIcon = 52.dp`. `topHairline` stroke width is `1.dp.toPx()`. `Hairline` uses `.height(1.dp)`.

`TopBar` gains an optional brand slot, used by chat in Task 4. Add the parameter and this layout. When `brand` is null, keep the centered title column exactly as it is today so settings pages stay centered.

```kotlin
brand: (@Composable RowScope.() -> Unit)? = null,
```

When `brand != null`, the row is: optional left `BarIconButton`, then `brand()`, then `Spacer(Modifier.weight(1f))`, then the subtitle text (color rule unchanged), then `right`. Do not center `WINDY`. The existing centered branch stays for every other caller.

- [ ] **Step 4: Run the test to verify it passes**

Run: `./gradlew :app:compileDebugKotlin :app:testDebugUnitTest --tests com.windy.app.ui.theme.MonochromeSignalTest`

Expected: BUILD SUCCESSFUL. `compileDebugKotlin` succeeds, so `VoiceHold`, `AgentPip`, and `ChatScreen` still call `floatShadow` / `GlassBar` / `MikaLogo`.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/windy/app/ui/components/Controls.kt app/src/main/java/com/windy/app/ui/components/Surfaces.kt app/src/main/java/com/windy/app/ui/components/Rows.kt app/src/main/java/com/windy/app/ui/components/StepLine.kt app/src/test/java/com/windy/app/ui/theme/MonochromeSignalTest.kt
git commit -m "feat: flat monochrome buttons, lists, and switches"
```

---

### Task 4: Main chat chrome

**Files:**
- Modify: `app/src/main/java/com/windy/app/ui/ChatScreen.kt`
- Modify: `app/src/main/java/com/windy/app/ui/ChatDrawer.kt` (mark only; the drawer word stays the product name “Windy”)
- Test: `app/src/test/java/com/windy/app/ui/theme/MonochromeSignalTest.kt`

**Interfaces:**
- Consumes: `AirflowMark`, `WINDY_WORDMARK`, `MikaType.Wordmark`, `MikaShapes.UserBubble`, `MikaShapes.AnswerBubble`, `c.bubbleStroke`, `c.answer`, `c.hair`, `c.ink`, `c.ink2`, `TopBar.brand`.
- Produces: chat top bar order menu, 20dp mark, `WINDY`, then spacer, subtitle, new-conversation icon. User bubble is an unfilled 1dp `bubbleStroke` outline, 12dp, max width still 80%, text `c.ink`. Assistant panel is `c.answer` plus a 1dp `c.hair` border. Composer horizontal inset is 16dp, fill `c.bg`, 1dp `c.hair`, 12dp corners, no `Brush`, no `GlassBar`. Send is `MikaIcons.Up` with no circle: `c.ink` when it can send, `c.ink2` when it cannot. Stop is the line icon with no filled circle. `Spinner` draws arcs on a `Canvas` and does not use `Brush`.

- [ ] **Step 1: Write the failing test**

```kotlin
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
```

- [ ] **Step 2: Run the test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.theme.MonochromeSignalTest.chatChromeIsOutlineBubbleAndPlainComposer`

Expected: FAIL on the current filled accent bubble and `GlassBar`.

- [ ] **Step 3: Restyle the chat bar, bubbles, and composer**

`ChatScreen` top bar:

```kotlin
TopBar(
    title = "",
    left = MikaIcons.Menu,
    leftLabel = stringResource(R.string.chat_menu),
    onLeft = onOpenDrawer,
    leftBadge = others.isNotEmpty(),
    brand = {
        AirflowMark(20.dp)
        Text(
            WINDY_WORDMARK,
            Modifier.padding(start = 8.dp),
            style = MikaType.Wordmark,
            color = c.ink,
            maxLines = 1,
        )
    },
    right = { BarIconButton(MikaIcons.New, stringResource(R.string.chat_new), { vm.newConversation() }, enabled = vm.canSwitch()) },
    subtitle = sub?.first,
    subtitleColor = when (sub?.second) {
        ChatCopy.Tone.Accent -> c.ink
        ChatCopy.Tone.Warn -> c.warn
        ChatCopy.Tone.Ok -> c.ok
        null -> Color.Unspecified
    },
)
```

`ChatCopy.APP_TITLE` stays `"Windy"` and is no longer passed to this bar.

User message container:

```kotlin
Modifier.widthIn(max = max).border(1.dp, colors.bubbleStroke, MikaShapes.UserBubble)
```

`UserBubbleText` uses `color = MikaTheme.colors.ink`. `LiftedMessage` does not call `floatShadow`. For a user lift, background is `Color.Transparent` and the same 1dp `bubbleStroke` border is applied by the caller. Selection colors are `TextSelectionColors(colors.ink, colors.ink.copy(alpha = 0.2f))`.

`answerSurface`:

```kotlin
background(MikaTheme.colors.answer, MikaShapes.AnswerBubble)
    .border(1.dp, MikaTheme.colors.hair, MikaShapes.AnswerBubble)
    .padding(horizontal = 14.dp, vertical = 12.dp)
```

Interrupted replies keep `c.ink2` on that same panel. Quotes, attachments, page chips, and the steer note stay in the same order.

`EmptyState` example hairline uses stroke `1.dp` and starts at `52.dp` (16dp padding + 22dp icon + 14dp gap). `NeedTitle` and the SemiBold caption in this file become `FontWeight.Medium`.

`Spinner` replacement:

```kotlin
Canvas(modifier.graphicsLayer { rotationZ = turn }) {
    val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
    val inset = stroke.width / 2
    val topLeft = Offset(inset, inset)
    val arc = Size(size.width - stroke.width, size.height - stroke.width)
    drawArc(track, 0f, 360f, useCenter = false, topLeft = topLeft, size = arc, style = stroke)
    drawArc(head, -90f, 100f, useCenter = false, topLeft = topLeft, size = arc, style = stroke)
}
```

Delete the `Brush.sweepGradient` border. Add the `Canvas`, `Stroke`, and `StrokeCap` imports. Remove the unused `Brush` import if nothing else in the file uses it.

Composer: delete `val fade` and the `.background(fade)`. Outer padding is `start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp`. Replace the `GlassBar(...) { ... }` block with a `Row` of the same children:

```kotlin
Row(
    Modifier.fillMaxWidth().keepsKeyboard()
        .border(1.dp, c.hair, RoundedCornerShape(12.dp))
        .background(c.bg, RoundedCornerShape(12.dp))
        .heightIn(min = MikaSize.Composer)
        .padding(horizontal = 4.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
) {
    // existing plus, field, mic, stop, and send children, unchanged except the two boxes below
}
```

Stop box: remove `.background(c.ink, CircleShape)`. Icon tint is `c.ink`. Send box: remove both `.background(...)` and the circle clip. Icon tint is `if (canSend) c.ink else c.ink2`. Cursor brush is `SolidColor(c.ink)`. `Composer` no longer takes a `backdrop` argument; delete the parameter and the `rememberGlassBackdrop()` call in `ChatScreen`. `VoiceFloat` still receives a backdrop only if `VoiceHold` requires one; pass `null`.

`ChatDrawer` header: replace `MikaLogo(36.dp, corner = 10.dp)` with `AirflowMark(20.dp)`. Leave the `"Windy"` label and the readiness dot.

- [ ] **Step 4: Run the test to verify it passes**

Run: `./gradlew :app:compileDebugKotlin :app:testDebugUnitTest --tests com.windy.app.ui.theme.MonochromeSignalTest`

Expected: BUILD SUCCESSFUL.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/windy/app/ui/ChatScreen.kt app/src/main/java/com/windy/app/ui/ChatDrawer.kt app/src/test/java/com/windy/app/ui/theme/MonochromeSignalTest.kt
git commit -m "feat: monochrome chat bar, bubbles, and composer"
```

---

### Task 5: Floating capsule

**Files:**
- Modify: `app/src/main/java/com/windy/app/capsule/CapsuleContent.kt`
- Modify: `app/src/main/java/com/windy/app/capsule/CapsuleVoice.kt`
- Modify: `app/src/main/java/com/windy/app/capsule/CapsuleCardContent.kt` (logo calls and the scroll fade only)
- Test: `app/src/test/java/com/windy/app/ui/theme/MonochromeSignalTest.kt`

**Interfaces:**
- Consumes: `CapsuleChrome` and `AirflowMark`.
- Produces: capsule fill `CapsuleChrome.fill`, 1dp ring `CapsuleChrome.ring`, mark `CapsuleChrome.mark`, label `CapsuleChrome.label`, secondary label `CapsuleChrome.secondary`. Hold ring `CapsuleChrome.holdRing`. Needs-you ring `CapsuleChrome.needs` with no wash on the body. No `shadow`, no `shadowElevation`, no `Brush`. `CapsuleLogo` is `AirflowMark(LogoSize, tint = CapsuleChrome.mark)`. `Modifier.glass` is the flat capsule surface (same fill and 1dp ring, no shadow) so the takeover bar and the voice panel share it.

- [ ] **Step 1: Write the failing test**

```kotlin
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
```

- [ ] **Step 2: Run the test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.theme.MonochromeSignalTest.capsuleUsesDarkIdentityAndNoShadow`

Expected: FAIL. The capsule still draws `c.accent`, a shadow, and `MikaLogo`.

- [ ] **Step 3: Restyle the overlay**

`CapsuleLogo`:

```kotlin
@Composable
private fun CapsuleLogo() {
    AirflowMark(LogoSize, tint = CapsuleChrome.mark)
}
```

Hold ring in `Capsule` `drawBehind` uses `CapsuleChrome.holdRing` instead of `c.accent`. `morphGlass` sets `shadowElevation = 0.dp.toPx()` and does not set `ambientShadowColor` or `spotShadowColor`. Fill outline uses `CapsuleChrome.fill`. Delete the `if (need) drawOutline(o, c.warnSoft)` wash. Stroke is always `1.dp`. Stroke color is `CapsuleChrome.needs` when `need` is true, otherwise `CapsuleChrome.ring`.

`Ring`: needs-you uses `CapsuleChrome.needs`; running uses `CapsuleChrome.ring` (track is `CapsuleChrome.ring.copy(alpha = 0.35f)`); held uses `CapsuleChrome.secondary`. Do not read `c.accent`.

`PillRow` label color is `CapsuleChrome.label`. Detail text on the takeover bar is `CapsuleChrome.secondary`. `CountText` weight is `FontWeight.Medium`. Count badge fill is `CapsuleChrome.needs` when `need`, otherwise `CapsuleChrome.ring`, with label `CapsuleChrome.fill`. Single-item done badge tint is `CapsuleChrome.ok`. Failed and cancelled stay `CapsuleChrome.secondary`. The existing badge dot remains.

`Modifier.glass`:

```kotlin
internal fun Modifier.glass(c: MikaColors, shape: Shape, need: Boolean): Modifier {
    c.hashCode()
    val stroke = if (need) CapsuleChrome.needs else CapsuleChrome.ring
    return this.clip(shape).background(CapsuleChrome.fill).border(1.dp, stroke, shape)
}
```

Keep the `c` parameter so current call sites compile. Dock, morph, and the same actions stay. Do not change `CapsuleController` behavior.

`CapsuleVoice.kt`: replace `c.accent` targets with `CapsuleChrome.holdRing`, the listening dot with `CapsuleChrome.ring`, and the spinner `track` / `head` with `CapsuleChrome.secondary` / `CapsuleChrome.label`. Panel text that used `c.ink` / `c.ink2` / `c.ink3` uses `CapsuleChrome.label` / `CapsuleChrome.secondary`. Hot destructive fill uses `CapsuleChrome.bad`. The panel already calls `glass`, so it picks up the flat dark field in both app themes.

`CapsuleCardContent.kt`: replace both `MikaLogo(28.dp, corner = 14.dp)` calls with `AirflowMark(28.dp, tint = CapsuleChrome.mark)`. Delete the `Brush.verticalGradient` scroll fade (`drawRect` mask). The list clips without a fade. Title and `Strong` styles in that file use `FontWeight.Medium`.

- [ ] **Step 4: Run the test to verify it passes**

Run: `./gradlew :app:compileDebugKotlin :app:testDebugUnitTest --tests com.windy.app.ui.theme.MonochromeSignalTest --tests com.windy.app.capsule.CapsuleModelTest --tests com.windy.app.capsule.CapsuleDockTest`

Expected: BUILD SUCCESSFUL. Model and dock tests still pass because docking behavior did not change.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/windy/app/capsule/CapsuleContent.kt app/src/main/java/com/windy/app/capsule/CapsuleVoice.kt app/src/main/java/com/windy/app/capsule/CapsuleCardContent.kt app/src/test/java/com/windy/app/ui/theme/MonochromeSignalTest.kt
git commit -m "feat: flat silver capsule on the dark identity"
```

---

### Task 6: Welcome and sheet chrome

**Files:**
- Modify: `app/src/main/java/com/windy/app/ui/WelcomeScreen.kt`
- Modify: `app/src/main/java/com/windy/app/ui/components/ActionSheet.kt`
- Modify: `app/src/main/java/com/windy/app/ui/AboutScreen.kt` (sheet corner only in this task; hero layout is Task 7)
- Modify: `app/src/main/java/com/windy/app/ui/VoiceHold.kt`
- Modify: `app/src/main/java/com/windy/app/ui/AccountSignIn.kt`
- Modify: `app/src/main/java/com/windy/app/ui/BrowserPageAsk.kt`
- Modify: `app/src/main/java/com/windy/app/ui/BrowserPageParts.kt`
- Modify: `app/src/main/java/com/windy/app/ui/DiagnosticsSheet.kt`
- Modify: `app/src/main/java/com/windy/app/ui/ModelsScreen.kt`
- Modify: `app/src/main/java/com/windy/app/ui/ChatDrawer.kt` (`DrawerShape` corners)
- Modify: `app/src/main/java/com/windy/app/ui/UsageScreen.kt`, `app/src/main/java/com/windy/app/ui/BrowserStart.kt`, `app/src/main/java/com/windy/app/ui/ChatAttachments.kt`, `app/src/main/java/com/windy/app/ui/PhoneSetupScreen.kt`, `app/src/main/java/com/windy/app/ui/KeptPageRow.kt`, `app/src/main/java/com/windy/app/ui/RunTimelineScreen.kt` (font weight only)
- Test: `app/src/test/java/com/windy/app/ui/theme/MonochromeSignalTest.kt`

**Interfaces:**
- Consumes: `MikaShapes.Sheet`, `AirflowMark`, `MikaButton`, `GroupCard`.
- Produces: welcome hero is `AirflowMark(48.dp)` with no shadow and no bitmap. Welcome title uses `MikaType.LargeTitle` (already Medium). Feature titles are `FontWeight.Medium`. Start button stays `MikaButton` primary. Every `ModalBottomSheet` `shape` in the files above is `MikaShapes.Sheet`. `DrawerShape` end corners are `12.dp`. `Color(0xFF111111)` in `BrowserPageAsk.kt` becomes `c.ink`.

- [ ] **Step 1: Write the failing test**

```kotlin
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
```

- [ ] **Step 2: Run the test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.theme.MonochromeSignalTest.sheetsUseTwelveDpAndWelcomeHasNoBitmapShadow`

Expected: FAIL on 20dp sheet corners and the welcome shadow.

- [ ] **Step 3: Apply the chrome**

`WelcomeScreen` hero is `AirflowMark(48.dp)` inside the existing centered column. Delete `Image`, `shadow`, `clip`, and `LogoShape`. Title stays `WelcomeCopy.TITLE` with `MikaType.LargeTitle`. Feature row title uses `FontWeight.Medium`. `GroupCard` and `MikaButton(WelcomeCopy.START, ...)` stay. Onboarding callbacks stay.

Replace each sheet `shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)` (and the 22dp and 28dp variants) with `shape = MikaShapes.Sheet`. Add the `MikaShapes` import in each file that lacks it. `BrowserPageAsk` `PanelShape` becomes `MikaShapes.Sheet`. `BrowserPageAsk` line that uses `Color(0xFF111111)` uses `c.ink`.

`ChatDrawer` `DrawerShape` is `RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp)`.

In the font-weight files listed above, replace `FontWeight.Bold` and `FontWeight.SemiBold` with `FontWeight.Medium`. Do not edit `MarkdownModel.kt` or `MarkdownText.kt` (those weights are markdown emphasis, not chrome). Do not change `SettingsScreen.kt`.

`FileViewerScreen` already tints its spinner with `MikaTheme.colors.accent`, which is now primary text. Do not give it a private color.

- [ ] **Step 4: Run the test to verify it passes**

Run: `./gradlew :app:compileDebugKotlin :app:testDebugUnitTest --tests com.windy.app.ui.theme.MonochromeSignalTest`

Expected: BUILD SUCCESSFUL.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/windy/app/ui app/src/test/java/com/windy/app/ui/theme/MonochromeSignalTest.kt
git commit -m "feat: 12dp sheets and a mark-only welcome screen"
```

---

### Task 7: About visual restyle, locked copy

**Files:**
- Modify: `app/src/main/java/com/windy/app/ui/AboutScreen.kt`
- Modify: `app/src/main/res/values/strings_about.xml`
- Modify: `app/src/main/res/values-zh/strings_about.xml`
- Modify: `app/src/main/res/values-b+zh+Hant/strings_about.xml`
- Modify: `app/src/main/res/values-es/strings_about.xml`
- Modify: `app/src/main/res/values-pt/strings_about.xml`
- Modify: `app/src/main/res/values-ru/strings_about.xml`
- Modify: `app/src/main/res/values-ko/strings_about.xml`
- Modify: `app/src/main/res/values-in/strings_about.xml`
- Modify: `app/src/main/res/values-ja/strings_about.xml`
- Modify: `app/src/test/java/com/windy/app/ui/AboutCopyTest.kt`
- Modify: `app/src/androidTest/java/com/windy/app/ui/AboutScreenTest.kt`
- Test: `app/src/test/java/com/windy/app/ui/AboutCopyTest.kt`

**Interfaces:**
- Consumes: `AirflowMark`, `WINDY_WORDMARK`, `MikaType.Wordmark`, `AboutCopy.TAGLINE`, `AboutCopy.version`, `AboutCopy.DATA_NOTE`.
- Produces: `AboutScreen` column is mark-in-square, wordmark, tagline, version, privacy. Square is 72dp, corner `72.dp * 0.22f`, fill `CapsuleChrome.fill` (the launcher field `#0A0B0D`, in both app themes). Mark is `AirflowMark(72.dp, tint = CapsuleChrome.mark)`. Wordmark uses `MikaType.Wordmark` and `WINDY_WORDMARK`, color `c.ink`. Tagline is `MikaType.Caption` (Regular), `c.ink2`, centered. Version is `MikaType.Hint`, `c.ink3`, centered, `testTag = "about-version"`. Privacy is `MikaType.Caption`, `c.ink2`, `padding(horizontal = 16.dp)`, on the page background. No `MikaIcons.Shield`, no `c.okSoft` ground, no `ListRow`. Do not write a raw brand hex in `AboutScreen.kt`.

- [ ] **Step 1: Extend the failing copy test**

Replace `aboutCopyDropsSloganAndUpdateDisclaimer` expectations so every locale is locked. Add:

```kotlin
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
```

`ResFileTexts` already loads `src/main/res/<folder>/strings*.xml`. Its constructor is public.

In `AboutScreenTest.showsVersionAndPrivacyWithoutRows`, change `compose.onNodeWithText("Windy")` to `compose.onNodeWithText("WINDY")`. Leave the row-absence assertions (检查更新, 更新记录, 联系作者, 反馈问题, 开源仓库, 使用说明与参与方式, `AboutCopy.AUTHOR`, `about-license`, Beta, 构建, 替你把事办成).

- [ ] **Step 2: Run the test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.AboutCopyTest.aboutTaglinesMatchTheLockedTable`

Expected: FAIL. English and the other non-zh taglines still contain the “get things done” clause.

- [ ] **Step 3: Lock the strings and restyle the hero**

Set `about_tagline` in each listed `strings_about.xml` to the tagline in the test. Set `about_data_note` to the privacy sentence in the test even where it already matches, so the file and the table are the same text. Do not add or remove other string names. Do not change `about_version`.

Import `CapsuleChrome`, `AirflowMark`, `WINDY_WORDMARK`, and `MikaType` in `AboutScreen.kt`. Replace `Hero` and the privacy block:

```kotlin
@Composable
fun AboutScreen(versionName: String, onBack: () -> Unit) {
    PageScaffold(AboutCopy.TITLE, onBack) {
        Hero(versionName)
        Text(
            AboutCopy.DATA_NOTE,
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            style = MikaType.Caption,
            color = MikaTheme.colors.ink2,
        )
    }
}

@Composable
private fun Hero(versionName: String) {
    val c = MikaTheme.colors
    Column(
        Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(72.dp).clip(RoundedCornerShape(72.dp * 0.22f)).background(CapsuleChrome.fill),
            contentAlignment = Alignment.Center,
        ) {
            AirflowMark(72.dp, tint = CapsuleChrome.mark)
        }
        Text(WINDY_WORDMARK, Modifier.padding(top = 16.dp), style = MikaType.Wordmark, color = c.ink)
        Text(AboutCopy.TAGLINE, Modifier.padding(top = 8.dp), style = MikaType.Caption, color = c.ink2, textAlign = TextAlign.Center)
        Text(
            AboutCopy.version(versionName),
            Modifier.padding(top = 8.dp).testTag("about-version"),
            style = MikaType.Hint,
            color = c.ink3,
            textAlign = TextAlign.Center,
        )
    }
}
```

Delete the shield `Row`. Do not call `UpdateSheet`, `GroupSheet`, or a license row from `AboutScreen`. Leave `AppUpdatePrompt`, `UpdateSheet`, and `GroupSheet` in the file; the prompt still opens on launch, not from this screen. Do not show `BuildConfig.BETA` or `AboutCopy.buildLabel`.

- [ ] **Step 4: Run the test to verify it passes**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.AboutCopyTest`

Expected: BUILD SUCCESSFUL. `aboutCopyDropsSloganAndUpdateDisclaimer` and `aboutTaglinesMatchTheLockedTable` pass.

The instrumented `AboutScreenTest` needs a device. Compile it here; Task 9 runs it when a device is attached.

Run: `./gradlew :app:compileDebugAndroidTestKotlin`

Expected: BUILD SUCCESSFUL.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/windy/app/ui/AboutScreen.kt app/src/main/res/values/strings_about.xml app/src/main/res/values-zh/strings_about.xml app/src/main/res/values-b+zh+Hant/strings_about.xml app/src/main/res/values-es/strings_about.xml app/src/main/res/values-pt/strings_about.xml app/src/main/res/values-ru/strings_about.xml app/src/main/res/values-ko/strings_about.xml app/src/main/res/values-in/strings_about.xml app/src/main/res/values-ja/strings_about.xml app/src/test/java/com/windy/app/ui/AboutCopyTest.kt app/src/androidTest/java/com/windy/app/ui/AboutScreenTest.kt
git commit -m "feat: About shows the locked monochrome hero"
```

---

### Task 8: Black splash and mark fade

**Files:**
- Modify: `app/src/main/res/values/themes.xml`
- Modify: `app/src/main/res/values-night/themes.xml`
- Modify: `app/src/main/java/com/windy/app/ui/MainActivity.kt`
- Test: `app/src/test/java/com/windy/app/ui/theme/MonochromeSignalTest.kt`

**Interfaces:**
- Consumes: `AirflowMark`, `DarkColors.mark`, `animationsOff`, `MikaMotion` is not required for the clock (the durations below are linear).
- Produces: both `themes.xml` files set `mika_bg` to `#000000` so the window is black before the first Compose frame. `LaunchSplash(reduceMotion: Boolean, content: @Composable () -> Unit)` paints a full-screen `Color.Black` layer with `AirflowMark(48.dp, tint = DarkColors.mark)` centered. Mark alpha animates 0 to 1 in 400ms, holds 200ms, then the black layer alpha animates 1 to 0 in 240ms. When `reduceMotion` is true, `LaunchSplash` does not compose the overlay. No new activity, route, or intent extra.

- [ ] **Step 1: Write the failing test**

```kotlin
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
```

- [ ] **Step 2: Run the test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.theme.MonochromeSignalTest.splashWindowIsBlackAndReducedMotionSkipsTheOverlay`

Expected: FAIL. `mika_bg` is `#F7F7F8` / `#0E0E10`, and `LaunchSplash` does not exist.

- [ ] **Step 3: Paint the splash**

Set both `mika_bg` colors to `#000000`. Leave `tools:keep` from Task 2 on the day file.

In `MainActivity.setContent`, the theme block becomes:

```kotlin
val reduce = animationsOff(this)
MikaTheme(dark = dark, reduceMotion = reduce) {
    LaunchSplash(reduceMotion = reduce) {
        KeyboardDismissArea(Modifier.fillMaxSize()) {
            MikaRoot(store, monitor, ::perform, requestedConversation) { requestedConversation = null }
        }
    }
}
```

Add this private composable in `MainActivity.kt`:

```kotlin
private const val SPLASH_IN_MS = 400
private const val SPLASH_HOLD_MS = 200
private const val SPLASH_OUT_MS = 240

@Composable
private fun LaunchSplash(reduceMotion: Boolean, content: @Composable () -> Unit) {
    if (reduceMotion) return@LaunchSplash content()
    var cover by remember { mutableStateOf(true) }
    var markAlpha by remember { mutableFloatStateOf(0f) }
    var coverAlpha by remember { mutableFloatStateOf(1f) }
    LaunchedEffect(Unit) {
        val inSpec = tween<Float>(SPLASH_IN_MS, easing = LinearEasing)
        val outSpec = tween<Float>(SPLASH_OUT_MS, easing = LinearEasing)
        animate(0f, 1f, animationSpec = inSpec) { v, _ -> markAlpha = v }
        delay(SPLASH_HOLD_MS.toLong())
        animate(1f, 0f, animationSpec = outSpec) { v, _ -> coverAlpha = v }
        cover = false
    }
    Box(Modifier.fillMaxSize()) {
        content()
        if (cover) {
            Box(
                Modifier.fillMaxSize().graphicsLayer { alpha = coverAlpha }.background(Color.Black),
                contentAlignment = Alignment.Center,
            ) {
                AirflowMark(48.dp, tint = DarkColors.mark, modifier = Modifier.graphicsLayer { alpha = markAlpha })
            }
        }
    }
}
```

Put the three `private const val` lines in `MainActivity`'s `companion object`, next to `EXTRA_OPEN_CONVERSATION`. `const` is illegal in a function or as a bare class member. `LaunchSplash` is a private function in the same file, outside the class. Imports to add: `animate`, `tween`, `LinearEasing`, `delay`, `graphicsLayer`, `background`, `Box`, `Alignment`, `Color`, `mutableFloatStateOf`, `mutableStateOf`, `AirflowMark`, `DarkColors`. `content()` is the existing destination (`MikaRoot`): welcome on first run, chat otherwise. Do not add a route.

- [ ] **Step 4: Run the test to verify it passes**

Run: `./gradlew :app:compileDebugKotlin :app:testDebugUnitTest --tests com.windy.app.ui.theme.MonochromeSignalTest`

Expected: BUILD SUCCESSFUL.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/res/values/themes.xml app/src/main/res/values-night/themes.xml app/src/main/java/com/windy/app/ui/MainActivity.kt app/src/test/java/com/windy/app/ui/theme/MonochromeSignalTest.kt
git commit -m "feat: black splash with a fading airflow mark"
```

---

### Task 9: Version bump, smoke checks, and the arm64 APK

**Files:**
- Modify: `app/build.gradle.kts` (`versionCode` and `versionName` only)
- Test: `app/src/test/java/com/windy/app/ui/theme/MonochromeSignalTest.kt`
- Artifact (gitignored, not committed): `dist/Windy-v1.0.8-arm64.apk`

**Interfaces:**
- Consumes: the release signing config already on `release` (`keystore/windy-release.jks`, alias `windy`). ABI split is already enabled when the task name contains `release`, and it writes `app-arm64-v8a-release.apk` plus `app-universal-release.apk`.
- Produces: `versionCode = 36`, `versionName = "1.0.8"`. `updates/latest.json` stays at 1.0.7 / 35. `BuildConfig.BETA` stays `true`; About still does not render it.

- [ ] **Step 1: Write the failing test**

```kotlin
@Test
fun appVersionIsOneZeroEight() {
    val gradle = File("build.gradle.kts").readText()
    assert(gradle.contains("versionCode = 36"))
    assert(gradle.contains("versionName = \"1.0.8\""))
    val feed = File("../updates/latest.json").readText()
    assert(feed.contains("\"version\": \"1.0.7\""))
    assert(feed.contains("\"versionCode\": 35"))
}
```

`testDebugUnitTest` runs with working directory `app/`, so `build.gradle.kts` is `app/build.gradle.kts` and the feed is one level up.

- [ ] **Step 2: Run the test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.theme.MonochromeSignalTest.appVersionIsOneZeroEight`

Expected: FAIL because `versionCode` is 35 and `versionName` is `1.0.7`.

- [ ] **Step 3: Bump the version**

In `app/build.gradle.kts` `defaultConfig`, set `versionCode = 36` and `versionName = "1.0.8"`. Do not edit `updates/latest.json`, `BuildConfig.BETA`, or the signing block.

- [ ] **Step 4: Run unit tests, compile the UI tests, and build the APK**

Run:

```bash
./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.theme.MonochromeSignalTest --tests com.windy.app.ui.AboutCopyTest
./gradlew :app:compileDebugAndroidTestKotlin
./gradlew :app:assembleRelease
```

Expected: each command ends with `BUILD SUCCESSFUL`.

Copy the arm64 artifact to the name phones already look for. `*.apk` is gitignored; do not `git add` it.

```bash
mkdir -p dist
cp app/build/outputs/apk/release/app-arm64-v8a-release.apk dist/Windy-v1.0.8-arm64.apk
```

Expected: `dist/Windy-v1.0.8-arm64.apk` exists. Confirm the manifest version with the Android SDK `aapt` if it is on `PATH`:

```bash
aapt dump badging dist/Windy-v1.0.8-arm64.apk | head -n 1
```

Expected: the line contains `versionCode='36'` and `versionName='1.0.8'`. If `aapt` is absent, the Gradle version fields plus the copy are the check; do not invent a second version source.

When a device or emulator is connected, run the About UI smoke:

```bash
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.windy.app.ui.AboutScreenTest
```

Expected: `BUILD SUCCESSFUL`, including `showsVersionAndPrivacyWithoutRows` (text `WINDY`, the locked tagline, `版本 0.1.0` for the test’s version argument, no Beta, no 构建, no 检查更新, no 更新记录, no 联系作者, no 反馈问题, no 开源仓库, no 使用说明, no license tag, no author line). If no device is connected, that command cannot run. Say so in the commit message body and do not skip the unit tests or `assembleRelease`.

- [ ] **Step 5: Commit**

```bash
git add app/build.gradle.kts app/src/test/java/com/windy/app/ui/theme/MonochromeSignalTest.kt
git commit -m "chore: Windy 1.0.8 version for the monochrome release"
```

Do not commit `dist/` or any APK.

---

## Self-review

Spec coverage: dark and light tokens are Task 1. The airflow paths, launcher, notification, and deletion of `windy_launcher_art` are Task 2. Buttons, lists, switches, and icons are Task 3. Chat bar, bubbles, and composer are Task 4. Capsule dark identity is Task 5. Welcome, sheets, and the settings inheritance check are Task 6. About hero plus the locked locale table, with update rows left off the screen, is Task 7. Splash timing and reduced motion are Task 8. `1.0.8` / `36` and `dist/Windy-v1.0.8-arm64.apk` are Task 9. `ThemeMode` and `Mika*` names are untouched. `docs/media/` and `updates/latest.json` are untouched.

Placeholder scan: no task says TBD, TODO, or “similar to Task N”. Each test is written out. Each Gradle command has an expected result.

Type consistency: `AirflowMark(size, modifier, tint)`, `CapsuleChrome.fill/ring/mark/label/secondary/holdRing/needs/ok/bad`, `MikaColors.mark`, `bubbleStroke`, `thumbOff`, `WINDY_WORDMARK`, `MikaType.Wordmark`, and `MikaShapes.Sheet` use the same names in later tasks as in the task that defines them.

## Execution handoff

Plan complete and saved to `docs/superpowers/plans/2026-11-02-windy-monochrome-signal.md`. Two execution options:

1. Subagent-Driven (recommended) — a fresh subagent per task, with review between tasks.
2. Inline Execution — this session, using executing-plans, in batches with checkpoints.

UI code is not part of the commit that adds this plan.
