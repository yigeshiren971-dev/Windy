# Paper Wind Dial Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Replace the 1.0.8 Monochrome Signal chrome with the Paper Wind Dial light-paper identity, filled airflow mark, settings tile grid, and left/right chat cards, without changing features, routes, or settings callbacks.

**Architecture:** `PaperColors` / `PaperType` / `PaperShapes` in the existing theme files feed every screen. `accent` becomes ink, so leftover accent call sites turn paper-and-ink instead of blue. Shared controls keep their function names only until the file that declares them is edited, then that symbol moves to the `Paper` prefix and call sites follow. Chat alignment, the settings grid, the capsule’s light identity, and the wordmark removal are layout edits tokens cannot express. String values lose `mika`; log tags, keystore aliases, thread names, asset paths, and the on-disk client argv stay.

**Tech Stack:** Kotlin, Jetpack Compose, existing Windy Android app. JDK 17. Commands run from the repo root with `./gradlew`. Unit tests run with the working directory `app/` (source reads use `src/main/...` and `build.gradle.kts`).

**Spec:** `docs/superpowers/specs/2026-11-02-windy-paper-wind-dial-design.md`. Do not implement `docs/superpowers/specs/2026-11-02-windy-monochrome-signal-design.md`.

## Global Constraints

- Light paper + ink flat identity; solid filled airflow mark; no wordmark
- Settings home: new names + new groups + 2-col tile grid
- Chat: left ink user blocks, right assistant cards, 16dp, composer 2dp ink top rule
- Zero user-visible Mika/mika
- Features/routes/callbacks unchanged
- About: locked 1.0.7-compatible content, no update/feedback/repo rows
- Bump to versionName 1.0.9 / next versionCode when shipping APK (note in final task)
- Prefer subagent-driven-development for execution

`ThemeMode` (`System` / `Light` / `Dark` in `app/src/main/java/com/windy/app/ui/theme/Theme.kt`) stays. Light is the canonical identity. Dark inverts the same shapes. The capsule and the pre-Compose splash stay on the light hexes in every theme. No brush is a gradient. No token keeps `#0A7CFF` or `#3D97FF`. Package and `applicationId` stay `com.windy.app`. Do not rename `MikaApp`, `MikaAccessibilityService`, or other backend classes. Do not edit `updates/latest.json`. `BuildConfig.BETA` stays `true`.

Light tokens: background `#F7F6F2`, surface `#FFFFFF`, ink `#1A1A1A`, secondary `#5C5A56`, tertiary `#6F6C66`, divider `#E4E1DA`, mark `#1A1A1A`, user bubble fill `#1A1A1A`, user bubble text `#FFFFFF`, assistant panel `#FFFFFF`. Pressed wash is black at 6%. `accent` is `#1A1A1A`. `onAccent` is `#F7F6F2`. Checked switch track is `accent`, checked thumb is `bg`. Unchecked track is `greySoft` `#E4E1DA`, unchecked thumb is `ink2`.

Dark tokens: background `#1A1A1A`, surface `#2A2926`, ink `#F7F6F2`, secondary `#B7B4AC`, tertiary `#9C998F`, divider `#3A3834`, mark `#F7F6F2`, user bubble fill `#F7F6F2`, user bubble text `#1A1A1A`, assistant panel `#2A2926`. Pressed wash is white at 8%. `accent` is `#F7F6F2`. `onAccent` is `#1A1A1A`. Unchecked track `#3A3834`, unchecked thumb `#B7B4AC`.

Status only (text, dots, icon tints). Never on the logo, bubbles, primary buttons, or the capsule’s idle ring. Light text / light soft ground / dark text / dark soft ground: success `#2F6B45` / `#E5EFE8` / `#8FA892` / `#243028`; needs-attention `#8A5A12` / `#F3EBD9` / `#C4A574` / `#3A3428`; error `#8E3A36` / `#F6E6E4` / `#C98A86` / `#3A2C2C`.

Chart series, light: `#1A1A1A`, `#5C5A56`, `#8A877F`, `#C8C4BA`. Dark: `#F7F6F2`, `#B7B4AC`, `#8A877F`, `#5C5A56`. A series that encodes status uses the status text color.

Airflow mark, viewBox `0 0 24 24`, fill only, no stroke, `fillType` `nonZero`:

- Upper, shorter slice: `M 7.6 10.4 C 10.4 7.0, 14.6 6.8, 18.2 9.2 L 16.9 11.3 C 14.2 9.4, 10.8 9.6, 8.7 12.2 Z`
- Lower, longer slice: `M 4.4 15.2 C 8.6 11.2, 15.0 11.4, 20.2 15.8 L 18.6 17.9 C 14.4 14.4, 9.0 14.2, 5.8 17.4 Z`

Mark sizes: 20dp chat bar and drawer, 48dp splash and welcome, 72dp About. In-app mark is the theme `mark` token. Launcher foreground `#F7F6F2` on background `#1A1A1A`. Notification icon is the same two slices, fill `#FFFFFFFF`. Legacy icon corner radius stays 22% of the side (23.76 on a 108 viewport). No wordmark. Delete `WINDY_WORDMARK` once nothing draws it.

Corners are 16dp on bubbles (all four corners, no tail), assistant cards, buttons, tiles, the status strip, and the top of sheets. Spacing stays 8 / 16 / 24. Page inset stays 16dp. Weights are Regular and Medium only.

Capsule, every theme: fill `#F7F6F2`, ring `#1A1A1A`, mark `#1A1A1A`, label `#1A1A1A`, secondary `#5C5A56`, hold ring same ink at 2dp, needs-attention ring `#8A5A12`. Status icons on the capsule use the light status text colors.

About tagline and privacy paragraph stay the sentences already locked in `AboutCopyTest`. Do not add update, changelog, contact, feedback, follow, repository, guide, license, or author rows. `AppUpdatePrompt` stays.

Version for the release task: `versionName` `1.0.9`, `versionCode` `37` (current values are `1.0.8` and `36`). `updates/latest.json` stays `1.0.7` / `35`.

## File structure

- `app/src/main/java/com/windy/app/ui/theme/Colors.kt` — `PaperColors`, `LightColors`, `DarkColors`, `CapsuleChrome`, `userBubble`, `userBubbleText`.
- `app/src/main/java/com/windy/app/ui/theme/Tokens.kt` — 16dp radii, Medium titles, no wordmark once Task 5 deletes it.
- `app/src/main/java/com/windy/app/ui/theme/Theme.kt` — `PaperTheme`, `PaperMotion`. Same `appearanceDark` API.
- `app/src/main/java/com/windy/app/ui/theme/Icons.kt` — `PaperIcons` filled glyphs. Composer mic, stop, and plus stay strokes at 1.5.
- `app/src/main/res/drawable/ic_airflow.xml`, `ic_launcher_foreground.xml`, `ic_launcher_legacy.xml`, `ic_notification.xml`.
- `app/src/main/res/values/colors.xml` — `launcher_background` `#1A1A1A`.
- `app/src/main/res/values/themes.xml` and `values-night/themes.xml` — `paper_bg` `#F7F6F2`.
- `app/src/main/java/com/windy/app/ui/components/Controls.kt` — `PaperButton`, `PaperSwitch`, centered brand slot.
- `app/src/main/java/com/windy/app/ui/components/Surfaces.kt` — `PaperCard`, `StateCard` at 16dp, `GlassBar` unused by the composer.
- `app/src/main/java/com/windy/app/ui/SettingsScreen.kt` — status strip and tile grid. Callbacks unchanged.
- `app/src/main/java/com/windy/app/ui/ChatScreen.kt` — left user blocks, right assistant cards, edge-to-edge composer.
- `app/src/main/java/com/windy/app/ui/ChatDrawer.kt` — mark and status, no `Windy` title.
- `app/src/main/java/com/windy/app/ui/AboutScreen.kt` — mark, tagline, version, privacy. No wordmark.
- `app/src/main/java/com/windy/app/ui/MainActivity.kt` — paper splash.
- `app/src/main/java/com/windy/app/capsule/CapsuleContent.kt` and `CapsuleCardContent.kt` — light capsule, 2dp hold ring, card alignment.
- `app/src/main/res/values*/strings*.xml` — new section titles, renamed tile titles, `mika` purge.
- `app/src/test/java/com/windy/app/ui/theme/PaperWindDialTest.kt` — JVM contract. Delete `MonochromeSignalTest.kt` in Task 1.
- `app/src/androidTest/java/com/windy/app/ui/SettingsScreenTest.kt` and `AboutScreenTest.kt` — label and wordmark assertions.
- `app/build.gradle.kts` — version bump only in Task 9.

---

### Task 1: Theme tokens and Paper* theme renames

**Files:**
- Modify: `app/src/main/java/com/windy/app/ui/theme/Colors.kt`
- Modify: `app/src/main/java/com/windy/app/ui/theme/Tokens.kt`
- Modify: `app/src/main/java/com/windy/app/ui/theme/Theme.kt`
- Create: `app/src/test/java/com/windy/app/ui/theme/PaperWindDialTest.kt`
- Delete: `app/src/test/java/com/windy/app/ui/theme/MonochromeSignalTest.kt`
- Test: `app/src/test/java/com/windy/app/ui/theme/PaperWindDialTest.kt`

**Interfaces:**
- Consumes: existing `MikaColors` fields (`bg`, `surface`, `fill`, `ink`, `ink2`, `ink3`, `hair`, `edge`, `accent`, `accentSoft`, `onAccent`, `ok`, `okSoft`, `warn`, `warnSolid`, `warnSoft`, `bad`, `badSoft`, `neutralSoft`, `answer`, `greySoft`, `glass`, `glassEdge`, `cardShadow`, `floatShadow`, `thumb`, `mark`, `bubbleStroke`, `thumbOff`, `series`, `seriesOther`, `grid`, `isDark`).
- Produces: class name `PaperColors`. Two new fields immediately after `bubbleStroke`: `userBubble: Color`, `userBubbleText: Color`. `object CapsuleChrome` with `fill`, `ring`, `mark`, `label`, `secondary`, `holdRing`, `needs`, `ok`, `bad`, all `Color`, using the light hexes in Global Constraints. `PaperRadius.Card`, `Bubble`, `BubbleTail`, and `Button` are `16.dp`. `PaperShapes.Sheet` is `RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)`. `PaperTheme`, `PaperMotion`, `PaperType`, `PaperSize`, `PaperSpace`, `LocalPaperColors`. `MikaIcons`, `MikaButton`, `MikaSwitch`, and `MikaCard` are not renamed in this task. `WINDY_WORDMARK` still exists until Task 7.

- [ ] **Step 1: Write the failing test**

Create `app/src/test/java/com/windy/app/ui/theme/PaperWindDialTest.kt`:

```kotlin
package com.windy.app.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.io.File

class PaperWindDialTest {
    @Test
    fun lightPaletteIsPaperAndInk() {
        assertEquals(Color(0xFFF7F6F2), LightColors.bg)
        assertEquals(Color(0xFFFFFFFF), LightColors.surface)
        assertEquals(Color(0xFF1A1A1A), LightColors.ink)
        assertEquals(Color(0xFF5C5A56), LightColors.ink2)
        assertEquals(Color(0xFF6F6C66), LightColors.ink3)
        assertEquals(Color(0xFFE4E1DA), LightColors.hair)
        assertEquals(Color(0xFFE4E1DA), LightColors.edge)
        assertEquals(Color(0xFF1A1A1A), LightColors.mark)
        assertEquals(Color(0xFF1A1A1A), LightColors.accent)
        assertEquals(Color.Black.copy(alpha = 0.06f), LightColors.accentSoft)
        assertEquals(Color(0xFFF7F6F2), LightColors.onAccent)
        assertEquals(Color(0xFFFFFFFF), LightColors.answer)
        assertEquals(Color(0xFF1A1A1A), LightColors.userBubble)
        assertEquals(Color(0xFFFFFFFF), LightColors.userBubbleText)
        assertEquals(Color(0xFF2F6B45), LightColors.ok)
        assertEquals(Color(0xFFE5EFE8), LightColors.okSoft)
        assertEquals(Color(0xFF8A5A12), LightColors.warn)
        assertEquals(Color(0xFF8A5A12), LightColors.warnSolid)
        assertEquals(Color(0xFFF3EBD9), LightColors.warnSoft)
        assertEquals(Color(0xFF8E3A36), LightColors.bad)
        assertEquals(Color(0xFFF6E6E4), LightColors.badSoft)
        assertEquals(Color(0xFFE4E1DA), LightColors.greySoft)
        assertEquals(Color(0xFFF7F6F2), LightColors.thumb)
        assertEquals(Color(0xFF5C5A56), LightColors.thumbOff)
        assertEquals(Color.Transparent, LightColors.cardShadow)
        assertEquals(Color.Transparent, LightColors.floatShadow)
        assertEquals(
            listOf(Color(0xFF1A1A1A), Color(0xFF5C5A56), Color(0xFF8A877F), Color(0xFFC8C4BA)),
            LightColors.series,
        )
        assertFalse(LightColors.isDark)
    }

    @Test
    fun darkPaletteInvertsOntoInk() {
        assertEquals(Color(0xFF1A1A1A), DarkColors.bg)
        assertEquals(Color(0xFF2A2926), DarkColors.surface)
        assertEquals(Color(0xFFF7F6F2), DarkColors.ink)
        assertEquals(Color(0xFFB7B4AC), DarkColors.ink2)
        assertEquals(Color(0xFF9C998F), DarkColors.ink3)
        assertEquals(Color(0xFF3A3834), DarkColors.hair)
        assertEquals(Color(0xFFF7F6F2), DarkColors.mark)
        assertEquals(Color(0xFFF7F6F2), DarkColors.accent)
        assertEquals(Color.White.copy(alpha = 0.08f), DarkColors.accentSoft)
        assertEquals(Color(0xFF1A1A1A), DarkColors.onAccent)
        assertEquals(Color(0xFF2A2926), DarkColors.answer)
        assertEquals(Color(0xFFF7F6F2), DarkColors.userBubble)
        assertEquals(Color(0xFF1A1A1A), DarkColors.userBubbleText)
        assertEquals(Color(0xFF8FA892), DarkColors.ok)
        assertEquals(Color(0xFF243028), DarkColors.okSoft)
        assertEquals(Color(0xFFC4A574), DarkColors.warn)
        assertEquals(Color(0xFF3A3428), DarkColors.warnSoft)
        assertEquals(Color(0xFFC98A86), DarkColors.bad)
        assertEquals(Color(0xFF3A2C2C), DarkColors.badSoft)
        assertEquals(Color(0xFF3A3834), DarkColors.greySoft)
        assertEquals(
            listOf(Color(0xFFF7F6F2), Color(0xFFB7B4AC), Color(0xFF8A877F), Color(0xFF5C5A56)),
            DarkColors.series,
        )
        val banned = setOf(Color(0xFF0A7CFF), Color(0xFF3D97FF))
        assertFalse(banned.contains(LightColors.accent))
        assertFalse(banned.contains(DarkColors.accent))
    }

    @Test
    fun capsuleChromeStaysOnPaper() {
        assertEquals(Color(0xFFF7F6F2), CapsuleChrome.fill)
        assertEquals(Color(0xFF1A1A1A), CapsuleChrome.ring)
        assertEquals(Color(0xFF1A1A1A), CapsuleChrome.mark)
        assertEquals(Color(0xFF1A1A1A), CapsuleChrome.label)
        assertEquals(Color(0xFF5C5A56), CapsuleChrome.secondary)
        assertEquals(Color(0xFF1A1A1A), CapsuleChrome.holdRing)
        assertEquals(Color(0xFF8A5A12), CapsuleChrome.needs)
        assertEquals(Color(0xFF2F6B45), CapsuleChrome.ok)
        assertEquals(Color(0xFF8E3A36), CapsuleChrome.bad)
    }

    @Test
    fun cornersAreSixteenAndTitlesAreMedium() {
        assertEquals(FontWeight.Medium, PaperType.LargeTitle.fontWeight)
        assertEquals(FontWeight.Medium, PaperType.Title.fontWeight)
        assertEquals(FontWeight.Medium, PaperType.BodyStrong.fontWeight)
        assertEquals(16.dp, PaperRadius.Card)
        assertEquals(16.dp, PaperRadius.Bubble)
        assertEquals(16.dp, PaperRadius.BubbleTail)
        assertEquals(16.dp, PaperRadius.Button)
    }

    @Test
    fun themeSourceKeepsNoMikaBlue() {
        val colors = File("src/main/java/com/windy/app/ui/theme/Colors.kt").readText()
        assertFalse(colors.contains("0A7CFF"))
        assertFalse(colors.contains("3D97FF"))
        assertFalse(colors.contains("class MikaColors"))
        assertFalse(colors.contains("object MikaTheme"))
    }
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.theme.PaperWindDialTest`

Expected: FAIL. `PaperType` and `userBubble` are unresolved.

- [ ] **Step 3: Write minimal implementation**

In `Colors.kt`, rename `class MikaColors` to `class PaperColors` and `LocalMikaColors` to `LocalPaperColors`. Add the two fields after `bubbleStroke`:

```kotlin
val userBubble: Color,
val userBubbleText: Color,
```

Set `LightColors` and `DarkColors` to the hexes in Global Constraints. `fill` and `accentSoft` are the press wash (`Color.Black.copy(alpha = 0.06f)` on light, `Color.White.copy(alpha = 0.08f)` on dark). `glass` equals `bg`. `glassEdge` and `edge` equal `hair`. `neutralSoft`, `cardShadow`, and `floatShadow` stay `Color.Transparent`. `seriesOther` is the last ramp color. `grid` equals `hair`. `bubbleStroke` equals `userBubble` so a leftover stroke is not a second chrome. Replace `CapsuleChrome` with the light values in the test. Do not edit the switch composable. Its checked track is `accent`, its checked thumb is `bg`, its unchecked track is `greySoft`, and its unchecked thumb is `ink2`. Those four tokens are what make the existing 44×26 switch match the spec.

In `Tokens.kt`, set `PaperRadius.Card`, `Bubble`, `BubbleTail`, and `Button` to `16.dp`. Set `PaperShapes.Sheet` to `RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)`. Keep `WINDY_WORDMARK` for now.

Rename symbols across `app/src` with this script, longest names first. Do not rename `MikaIcons`, `MikaButton`, `MikaSwitch`, `MikaCard`, `MikaLogo`, `MikaApp`, or `MikaAccessibilityService`.

```bash
python3 - << 'PY'
from pathlib import Path
repls = [
    ("LocalMikaColors", "LocalPaperColors"),
    ("MikaColors", "PaperColors"),
    ("MikaMotion", "PaperMotion"),
    ("MikaTheme", "PaperTheme"),
    ("MikaShapes", "PaperShapes"),
    ("MikaRadius", "PaperRadius"),
    ("MikaSpace", "PaperSpace"),
    ("MikaSize", "PaperSize"),
    ("MikaType", "PaperType"),
]
for p in Path("app/src").rglob("*"):
    if p.suffix not in {".kt", ".kts"}:
        continue
    text = p.read_text()
    new = text
    for a, b in repls:
        new = new.replace(a, b)
    if new != text:
        p.write_text(new)
PY
```

Delete `app/src/test/java/com/windy/app/ui/theme/MonochromeSignalTest.kt`. It asserts the 1.0.8 palette and will not compile against `PaperType`.

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.theme.PaperWindDialTest --tests com.windy.app.ui.AboutCopyTest`

Expected: PASS. `AboutCopyTest` still matches the 1.0.7 tagline and privacy paragraph.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/windy/app/ui/theme app/src/test/java/com/windy/app/ui/theme app/src
git commit -m "feat: Paper Wind Dial theme tokens"
```

The `git add app/src` is required because the rename script edits call sites outside `theme/`.

---

### Task 2: Solid airflow vector assets

**Files:**
- Modify: `app/src/main/res/drawable/ic_airflow.xml`
- Modify: `app/src/main/res/drawable/ic_launcher_foreground.xml`
- Modify: `app/src/main/res/drawable/ic_launcher_legacy.xml`
- Modify: `app/src/main/res/drawable/ic_notification.xml`
- Modify: `app/src/main/res/values/colors.xml`
- Modify: `app/src/test/java/com/windy/app/ui/theme/PaperWindDialTest.kt`
- Test: `app/src/test/java/com/windy/app/ui/theme/PaperWindDialTest.kt`

**Interfaces:**
- Consumes: the two path strings in Global Constraints. `AirflowMark` in `Logo.kt` already loads `R.drawable.ic_airflow` and tints it. Do not add a wordmark.
- Produces: filled vectors. `launcher_background` is `#1A1A1A`. Adaptive monochrome stays `@drawable/ic_airflow`.

- [ ] **Step 1: Write the failing test**

Add this test to `PaperWindDialTest`:

```kotlin
@Test
fun airflowMarkIsTwoFilledSlices() {
    val upper = "M 7.6 10.4 C 10.4 7.0, 14.6 6.8, 18.2 9.2 L 16.9 11.3 C 14.2 9.4, 10.8 9.6, 8.7 12.2 Z"
    val lower = "M 4.4 15.2 C 8.6 11.2, 15.0 11.4, 20.2 15.8 L 18.6 17.9 C 14.4 14.4, 9.0 14.2, 5.8 17.4 Z"
    for (name in listOf("ic_airflow.xml", "ic_launcher_foreground.xml", "ic_notification.xml", "ic_launcher_legacy.xml")) {
        val xml = File("src/main/res/drawable/$name").readText()
        assert(xml.contains(upper)) { name }
        assert(xml.contains(lower)) { name }
        assertFalse(xml.contains("strokeWidth"))
        assertFalse(name != "ic_launcher_legacy.xml" && xml.contains("WINDY"))
    }
    assert(File("src/main/res/values/colors.xml").readText().contains("#1A1A1A"))
    assertFalse(File("src/main/res/drawable/ic_airflow.xml").readText().contains("#FFC5CAD1"))
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.theme.PaperWindDialTest.airflowMarkIsTwoFilledSlices`

Expected: FAIL because the drawables still use stroke paths.

- [ ] **Step 3: Write minimal implementation**

Replace `ic_airflow.xml` with a 24dp vector, viewport `24`, two paths, `android:fillColor="#FF1A1A1A"`, no stroke. Use the same path data in `ic_launcher_foreground.xml` with `android:fillColor="#FFF7F6F2"`. Use the same path data in `ic_notification.xml` with `android:fillColor="#FFFFFFFF"`.

In `ic_launcher_legacy.xml`, keep the 108 viewport and the rounded-square path. Change that square’s fill to `#FF1A1A1A`. Replace the two stroked paths inside the existing `group` (`translateX/Y` 21, `scaleX/Y` 2.75) with the two filled paths, `android:fillColor="#FFF7F6F2"`, and delete `strokeWidth`, `strokeColor`, `strokeLineCap`, and `strokeLineJoin`.

Set `launcher_background` in `app/src/main/res/values/colors.xml` to `#1A1A1A`. Leave `mipmap-anydpi-v26/ic_launcher.xml` pointing at `@color/launcher_background`, `@drawable/ic_launcher_foreground`, and `@drawable/ic_airflow`.

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.theme.PaperWindDialTest`

Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/res/drawable/ic_airflow.xml app/src/main/res/drawable/ic_launcher_foreground.xml app/src/main/res/drawable/ic_launcher_legacy.xml app/src/main/res/drawable/ic_notification.xml app/src/main/res/values/colors.xml app/src/test/java/com/windy/app/ui/theme/PaperWindDialTest.kt
git commit -m "feat: filled Paper Wind Dial mark"
```

---

### Task 3: Solid icon set

**Files:**
- Modify: `app/src/main/java/com/windy/app/ui/theme/Icons.kt`
- Modify: `app/src/test/java/com/windy/app/ui/theme/PaperWindDialTest.kt`
- Test: `app/src/test/java/com/windy/app/ui/theme/PaperWindDialTest.kt`

**Interfaces:**
- Consumes: `filled` already exists next to `stroke` in `Icons.kt`. `PathFillType` is `androidx.compose.ui.graphics.PathFillType`.
- Produces: `object PaperIcons`. Property names below stay so call sites keep compiling after a mechanical rename of `MikaIcons` to `PaperIcons`. New properties: `Apps`, `Pages`, `Key`. `Mic`, `Stop`, and `Plus` stay strokes with width `1.5f`. `PaperSize.IconStroke` becomes `1.5f`.

- [ ] **Step 1: Write the failing test**

Add:

```kotlin
@Test
fun settingsGlyphsAreFilled() {
    val icons = File("src/main/java/com/windy/app/ui/theme/Icons.kt").readText()
    assert(icons.contains("object PaperIcons"))
    assert(icons.contains("M12 2.5 L14.4 9.6 L21.5 12 L14.4 14.4 L12 21.5 L9.6 14.4 L2.5 12 L9.6 9.6 Z"))
    assert(icons.contains("val Apps"))
    assert(icons.contains("val Pages"))
    assert(icons.contains("val Key"))
    assertFalse(icons.contains("object MikaIcons"))
    val tokens = File("src/main/java/com/windy/app/ui/theme/Tokens.kt").readText()
    assert(tokens.contains("IconStroke = 1.5f"))
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.theme.PaperWindDialTest.settingsGlyphsAreFilled`

Expected: FAIL. The object is still `MikaIcons` and `Apps` does not exist.

- [ ] **Step 3: Write minimal implementation**

Change `filled` so an `evenOdd` flag sets `pathFillType`:

```kotlin
private fun filled(name: String, vararg paths: String, evenOdd: Boolean = false): ImageVector =
    ImageVector.Builder(name, PaperSize.Icon, PaperSize.Icon, 24f, 24f).apply {
        paths.forEach {
            addPath(
                addPathNodes(it),
                fill = SolidColor(Color.Black),
                pathFillType = if (evenOdd) PathFillType.EvenOdd else PathFillType.NonZero,
            )
        }
    }.build()
```

Replace these properties. Keep every other property. Set `Mic`, `Stop`, and `Plus` to `stroke(..., width = 1.5f)`.

```kotlin
val Menu = filled("menu", "M4 6 H20 V8.2 H4 Z M4 11 H20 V13.2 H4 Z M4 16 H20 V18.2 H4 Z")
val New = filled("new", "M5 3.5 H19 A1.5 1.5 0 0 1 20.5 5 V19 A1.5 1.5 0 0 1 19 20.5 H5 A1.5 1.5 0 0 1 3.5 19 V5 A1.5 1.5 0 0 1 5 3.5 Z M11 7 H13 V11 H17 V13 H13 V17 H11 V13 H7 V11 H11 Z", evenOdd = true)
val Check = filled("check", "M4.5 12.2 L9.2 17 L19.5 6.2 L17.8 4.6 L9.2 13.6 L6.2 10.6 Z")
val Spark = filled("spark", "M12 2.5 L14.4 9.6 L21.5 12 L14.4 14.4 L12 21.5 L9.6 14.4 L2.5 12 L9.6 9.6 Z")
val Link = filled("link", "M5.5 8.5 m-2.2 0 a2.2 2.2 0 1 0 4.4 0 a2.2 2.2 0 1 0 -4.4 0 M18.5 15.5 m-2.2 0 a2.2 2.2 0 1 0 4.4 0 a2.2 2.2 0 1 0 -4.4 0 M7.2 9.6 L16.6 14.4 L15.8 16 L6.4 11.2 Z")
val Chart = filled("chart", "M4 18 V11 H8.5 V18 Z M10 18 V6 H14.5 V18 Z M16 18 V9 H20.5 V18 Z")
val Phone = filled("phone", "M8 2.5 H16 A2 2 0 0 1 18 4.5 V19.5 A2 2 0 0 1 16 21.5 H8 A2 2 0 0 1 6 19.5 V4.5 A2 2 0 0 1 8 2.5 Z M9 6 H15 V15.5 H9 Z", evenOdd = true)
val Apps = filled("apps", "M4 4 H10 V10 H4 Z M14 4 H20 V10 H14 Z M4 14 H10 V20 H4 Z M14 14 H20 V20 H14 Z")
val Moon = filled("moon", "M15.5 3.2 A8 8 0 1 0 20.2 14.2 A6 6 0 1 1 15.5 3.2 Z")
val Message = filled("message", "M12 3.5 A8.5 8.5 0 1 0 12 20.5 A8.5 8.5 0 1 0 12 3.5 Z")
val Bell = filled("bell", "M12 3 A1.1 1.1 0 0 1 13.1 4.1 V5.1 A6 6 0 0 1 18.2 11 V15.2 L20.2 17.2 H3.8 L5.8 15.2 V11 A6 6 0 0 1 10.9 5.1 V4.1 A1.1 1.1 0 0 1 12 3 Z M10.2 18.2 a1.8 1.8 0 1 0 3.6 0 Z")
val Heart = filled("heart", "M12 20 C12 20 3.8 14.2 3.8 9.2 A4.2 4.2 0 0 1 12 7.6 A4.2 4.2 0 0 1 20.2 9.2 C20.2 14.2 12 20 12 20 Z")
val Key = filled("key", "M8 5.2 a3.3 3.3 0 0 1 2.6 5.3 L10.2 12.2 H13.4 V14.4 H15.6 V12.2 H17 V10.2 H11.2 A3.3 3.3 0 1 1 8 5.2 Z")
val Pages = filled("pages", "M5.5 4.5 H15.5 A1 1 0 0 1 16.5 5.5 V16.5 H6.5 A1 1 0 0 1 5.5 15.5 Z M8 7 H18 A1 1 0 0 1 19 8 V19 H9 A1 1 0 0 1 8 18 Z")
val Globe = filled("globe", "M12 3 A9 9 0 1 0 12 21 A9 9 0 1 0 12 3 Z M4 11 H20 V13 H4 Z", evenOdd = true)
val Terminal = filled("terminal", "M5 4 H19 A1 1 0 0 1 20 5 V19 A1 1 0 0 1 19 20 H5 A1 1 0 0 1 4 19 V5 A1 1 0 0 1 5 4 Z M8 8 H16 V16 H8 Z", evenOdd = true)
val Route = filled("route", "M12 2.2 A6.2 6.2 0 0 1 18.2 8.4 C18.2 13.2 12 21.5 12 21.5 S5.8 13.2 5.8 8.4 A6.2 6.2 0 0 1 12 2.2 Z M12 6 A2.3 2.3 0 1 0 12 10.6 A2.3 2.3 0 1 0 12 6 Z", evenOdd = true)
val Wrench = filled("wrench", "M14.8 3.4 a2.6 2.6 0 0 1 3.4 3.6 L16.6 8.6 L19.4 11.4 L17.2 13.6 L14.4 10.8 L11.2 14 L8.2 17.2 A2.4 2.4 0 0 1 4.8 17.2 L4.2 16.6 A2.4 2.4 0 0 1 4.2 13.2 L10.6 6.8 L13.2 4.6 A2.6 2.6 0 0 1 14.8 3.4 Z")
val Desktop = filled("desktop", "M3.5 5 H20.5 A1 1 0 0 1 21.5 6 V15 A1 1 0 0 1 20.5 16 H3.5 A1 1 0 0 1 2.5 15 V6 A1 1 0 0 1 3.5 5 Z M6 7.2 H18 V13.2 H6 Z M9 17.2 H15 V19.2 H9 Z M11 16 H13 V17.2 H11 Z", evenOdd = true)
val Code = filled("code", "M12 2.8 L20 7.2 V16.8 L12 21.2 L4 16.8 V7.2 Z M12 8 L16.2 10.4 V13.6 L12 16 L7.8 13.6 V10.4 Z", evenOdd = true)
val Info = filled("info", "M12 2.5 A9.5 9.5 0 1 0 12 21.5 A9.5 9.5 0 1 0 12 2.5 Z M11 10.2 H13 V16.2 H11 Z M11 7 H13 V9 H11 Z", evenOdd = true)
val Gear = filled("gear", "M12 2.2 L13.6 4.4 L16.4 4.2 L17.2 6.8 L19.6 8.2 L18.6 10.8 L19.6 13.4 L17.2 14.8 L16.4 17.4 L13.6 17.2 L12 19.4 L10.4 17.2 L7.6 17.4 L6.8 14.8 L4.4 13.4 L5.4 10.8 L4.4 8.2 L6.8 6.8 L7.6 4.2 L10.4 4.4 Z M12 8.2 A3.8 3.8 0 1 0 12 15.8 A3.8 3.8 0 1 0 12 8.2 Z", evenOdd = true)
val Clock = filled("clock", "M12 2.8 A9.2 9.2 0 1 0 12 21.2 A9.2 9.2 0 1 0 12 2.8 Z M12 6.2 A5.8 5.8 0 1 1 12 17.8 A5.8 5.8 0 1 1 12 6.2 Z", evenOdd = true)
```

`Gear` and `Clock` already exist as strokes. Replace those declarations. Do not declare either name twice. `Apps`, `Pages`, and `Key` are new. Rename `object MikaIcons` to `object PaperIcons` and replace every `MikaIcons` reference under `app/src` with `PaperIcons`.

Set `PaperSize.IconStroke` in `Tokens.kt` to `1.5f`.

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.theme.PaperWindDialTest`

Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/windy/app/ui/theme/Icons.kt app/src/main/java/com/windy/app/ui/theme/Tokens.kt app/src app/src/test/java/com/windy/app/ui/theme/PaperWindDialTest.kt
git commit -m "feat: filled Paper Wind Dial icons"
```

---

### Task 4: Settings home tile grid

**Files:**
- Modify: `app/src/main/java/com/windy/app/ui/SettingsScreen.kt`
- Modify: `app/src/main/java/com/windy/app/ui/components/Surfaces.kt` (`StateCard`, `MikaCard` → `PaperCard`)
- Modify: `app/src/main/res/values/strings_settings.xml` and the same keys in `values-zh`, `values-b+zh+Hant`, `values-es`, `values-pt`, `values-ru`, `values-ko`, `values-in`, `values-ja`
- Modify: `app/src/main/res/values*/strings_usage.xml` (`usage_title`), `strings_appaccess.xml` (`appaccess_title`), `strings_mcp.xml` (`mcp_title`)
- Modify: `app/src/androidTest/java/com/windy/app/ui/SettingsScreenTest.kt`
- Modify: `app/src/test/java/com/windy/app/ui/theme/PaperWindDialTest.kt`
- Test: `PaperWindDialTest`, `SettingsScreenTest`

**Interfaces:**
- Consumes: `SettingsContent` parameters and visibility rules already in that function. `PaperIcons` from Task 3. `cardSurface` already draws surface fill plus a 1dp hairline and no shadow.
- Produces: `SettingsContent` still has the same parameters and the same callbacks. New composable `HomeTile` is private to `SettingsScreen.kt`. Section strings: `settings_section_models`, `settings_section_device`, `settings_section_system`. `settings_privacy` is unchanged.

- [ ] **Step 1: Write the failing test**

Add to `PaperWindDialTest`:

```kotlin
@Test
fun settingsHomeIsATileGridWithTheNewGroups() {
    val zh = File("src/main/res/values-zh/strings_settings.xml").readText()
    assert(zh.contains(">模型与连接<"))
    assert(zh.contains(">本机能力<"))
    assert(zh.contains(">系统<"))
    assert(zh.contains("name=\"settings_model\">模型服务<"))
    assert(zh.contains("name=\"settings_during_work\">工作时<"))
    assert(zh.contains("name=\"capsule_settings_title\">悬浮球<"))
    assert(zh.contains("name=\"settings_sandbox\">沙箱<"))
    assert(zh.contains("name=\"settings_routes\">路线<"))
    assert(zh.contains("name=\"settings_recovery\">修复<"))
    assert(zh.contains("name=\"settings_developer\">开发者<"))
    assert(zh.contains("name=\"settings_about\">关于<"))
    assert(File("src/main/res/values-zh/strings_usage.xml").readText().contains("name=\"usage_title\">用量<"))
    assert(File("src/main/res/values-zh/strings_appaccess.xml").readText().contains("name=\"appaccess_title\">应用权限<"))
    assert(File("src/main/res/values-zh/strings_mcp.xml").readText().contains("name=\"mcp_title\">电脑连接<"))
    val home = File("src/main/java/com/windy/app/ui/SettingsScreen.kt").readText()
    assert(home.contains("settings_section_models"))
    assert(home.contains("HomeTile"))
    assert(home.contains("onOpenModels"))
    assert(home.contains("onOpenProxy"))
    assert(home.contains("onOpenUsage"))
    assert(home.contains("onOpenPhoneOps"))
    assert(home.contains("onOpenAppAccess"))
    assert(home.contains("onOpenDuringWork"))
    assert(home.contains("onOpenCapsule"))
    assert(home.contains("onOpenNotifications"))
    assert(home.contains("onOpenLanguage"))
    assert(home.contains("onOpenMemory"))
    assert(home.contains("onOpenWebSites"))
    assert(home.contains("onOpenSandbox"))
    assert(home.contains("onOpenRoutes"))
    assert(home.contains("onOpenRecovery"))
    assert(home.contains("onOpenComputerAccess"))
    assert(home.contains("onOpenDeveloper"))
    assert(home.contains("onOpenAbout"))
    assert(home.contains("settings-status"))
    assertFalse(home.contains("settings_basic"))
    assertFalse(home.contains("StateCard("))
}
```

In `SettingsScreenTest`, change `homeShowsGroupsStatusAndValues` so it asserts `模型与连接`, `本机能力`, `隐私与数据`, and `系统`, and does not assert `基本`. Change `homeRowsOpenTheirPages` labels to `模型服务`, `用量`, `手机操作`, `应用权限`, `工作时`, `悬浮球`, `通知`, `记忆与技能`, `网站登录`, `语言`, `沙箱`, `路线`, `修复`, `开发者`, `关于`. Extend `home()` so `onOpenAppAccess` appends `"access"` and `onOpenLanguage` appends `"language"`. Expected callback list:

```kotlin
listOf("models", "usage", "phone", "access", "work", "capsule", "notifications", "memory", "web", "language", "sandbox", "routes", "recovery", "dev", "about")
```

Change `usageRowShowsWeekTotal` so the hidden-row assertion looks for `用量`, not `Token 用量`. Change `developerRowHiddenInRelease` to `开发者`. Change `noModelAndOldSystem` so the absent recovery row is `修复`. Leave the value assertions `DeepSeek`, `可用`, `正常`, `3 个`, `8 条`, `已就绪`, `0.1.0`, and the fix-prompt strings `无线调试关着` and `去打开`.

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.theme.PaperWindDialTest.settingsHomeIsATileGridWithTheNewGroups`

Expected: FAIL. The Chinese strings and `HomeTile` are absent.

Instrumented `SettingsScreenTest` needs a device. Do not block this task on it. Task 8 runs it when a device is present.

- [ ] **Step 3: Write minimal implementation**

Add `settings_section_models`, `settings_section_device`, and `settings_section_system` to every `strings_settings.xml`:

| Folder | 模型与连接 | 本机能力 | 系统 |
| --- | --- | --- | --- |
| values | Models & connection | On this phone | System |
| values-zh | 模型与连接 | 本机能力 | 系统 |
| values-b+zh+Hant | 模型與連線 | 本機能力 | 系統 |
| values-es | Modelos y conexión | En este teléfono | Sistema |
| values-pt | Modelos e conexão | Neste celular | Sistema |
| values-ru | Модели и подключение | На этом телефоне | Система |
| values-ko | 모델과 연결 | 이 휴대전화 | 시스템 |
| values-in | Model & koneksi | Di ponsel ini | Sistem |
| values-ja | モデルと接続 | この端末 | システム |

Set these keys in every locale. `settings_phone_ops`, `notifications_title`, `language_title`, `memory_and_skills`, and `settings_web_logins` stay as they are.

| Key | en | zh | zh-Hant | es | pt | ru | ko | in | ja |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| settings_model | Model service | 模型服务 | 模型服務 | Servicio de modelo | Serviço de modelo | Сервис модели | 모델 서비스 | Layanan model | モデルサービス |
| usage_title | Usage | 用量 | 用量 | Uso | Uso | Расход | 사용량 | Penggunaan | 使用量 |
| appaccess_title | App permissions | 应用权限 | 應用權限 | Permisos de apps | Permissões de apps | Разрешения приложений | 앱 권한 | Izin aplikasi | アプリの権限 |
| settings_during_work | While working | 工作时 | 工作時 | Mientras trabaja | Enquanto trabalha | Во время работы | 작업 중 | Saat bekerja | 作業中 |
| capsule_settings_title | Floating ball | 悬浮球 | 懸浮球 | Bola flotante | Bola flutuante | Плавающий шар | 플로팅 볼 | Bola mengambang | フローティングボール |
| settings_sandbox | Sandbox | 沙箱 | 沙箱 | Entorno | Ambiente | Песочница | 샌드박스 | Sandbox | サンドボックス |
| settings_routes | Routes | 路线 | 路線 | Rutas | Rotas | Маршруты | 경로 | Rute | ルート |
| settings_recovery | Repair | 修复 | 修復 | Reparar | Reparar | Починка | 복구 | Perbaikan | 修復 |
| mcp_title | Computer link | 电脑连接 | 電腦連線 | Conexión al ordenador | Conexão com o computador | Подключение компьютера | 컴퓨터 연결 | Koneksi komputer | パソコン接続 |
| settings_developer | Developer | 开发者 | 開發者 | Desarrollador | Desenvolvedor | Разработчик | 개발자 | Pengembang | 開発者 |
| settings_about | About | 关于 | 關於 | Acerca de | Sobre | О приложении | 정보 | Tentang | 情報 |

In `values-zh/strings_settings.xml` only, also replace the product noun inside the capsule copy: `悬浮胶囊` and then leftover `胶囊` become `悬浮球` in `capsule_settings_foot`, `capsule_settings_background`, and `settings_self_config_sub`. In `values-b+zh+Hant`, `浮動膠囊` and leftover `膠囊` in those same keys become `懸浮球`. In `values/strings_settings.xml`, `capsule_settings_foot` becomes `The floating ball is drawn using Windy’s accessibility service that’s already on, so no extra permission is needed. If that service is off or can’t draw, you’ll still get notifications.` and `capsule_settings_background` replaces `If the capsule disappears` with `If the floating ball disappears`. Do not change `appearance_title` (语言与外观) or `routes_saved`.

Replace the body of `SettingsContent` after `PageScaffold` with a `StatusStrip` and four sections. `StatusStrip` is a surface panel, 16dp corners, 1dp `hair` border, min height 72dp, padding 16dp, test tag `settings-status`. An 8dp dot, then title and detail. Ready: dot `ok`, title `all_ready`, detail `settings_all_ready_detail`, no button. Otherwise the first problem other than `Problem.FocusMayLeak`, dot `bad` for a blocker and `warn` otherwise, copy from `StatusCopy.banner`, and a text button labeled `banner.link` that calls `onProblem`. Do not call `StateCard`.

`HomeTile` is a surface panel, 16dp corners, 1dp border, min height 88dp, padding 12dp, start-aligned: 22dp icon, title `PaperType.BodyStrong`, optional secondary line `PaperType.Caption` in `ink2` or the status color, max two lines. The whole tile is clickable. No chevron.

Lay tiles out two per row with 8dp gaps. A last odd tile uses `Modifier.fillMaxWidth()`. Section labels are `PaperType.Label` in `ink2`, bottom padding 8dp. The first label has top padding 16dp. Later labels have top padding 24dp. Omit a section whose tile list is empty.

Tile order and visibility, matching today’s predicates:

1. `settings_section_models`: `PaperIcons.Spark` / `settings_model` / `mainModel ?: settings_not_set` / `onOpenModels` (always). `PaperIcons.Link` / `NetProxyCopy.TITLE` / `NetProxyCopy.value` / `onOpenProxy` when `proxy != null`. `PaperIcons.Chart` / `UsageCopy.TITLE` / `UsageCopy.settingsValue` / `onOpenUsage` when `usageTokens != null`.
2. `settings_section_device`: Phone / `settings_phone_ops` / the same pill text `PhoneOpsPill` uses today (`pill_unsupported`, `pill_available`, `pill_needs_attention`) in `ink`, `ok`, or `warn` / `onOpenPhoneOps`. `Apps` / `appaccess_title` / `appaccess_row_sub` / `onOpenAppAccess`. `Moon` / `settings_during_work` / `settings_during_work_sub` / `onOpenDuringWork`. `Message` / `CapsuleSettingsCopy.TITLE` / `CapsuleSettingsCopy.label(capsuleMode)` / `onOpenCapsule`. `Bell` / `StatusCopy.NOTIFICATIONS` / the notification summary text in its existing tone / `onOpenNotifications`.
3. `settings_privacy`, only if `onOpenMemory != null || webSitesCount != null`: `Heart` / `memory_and_skills` / `settings_memory_sub` when memory is non-null. `Key` / `settings_web_logins` / the site-count plural when `webSitesCount != null`.
4. `settings_section_system`: `Pages` / `language_title` / `languageLabel(language)` / `onOpenLanguage` (always). `Terminal` / `settings_sandbox` / `sandboxValue` when sandbox is non-null and not `Unsupported`. `Route` / `settings_routes` / route-count plural when `routes != null`. `Wrench` / `settings_recovery` / no secondary when `sdkInt >= Prerequisites.MIN_SDK`. `Desktop` / `mcp_title` / `state_on` or `state_off` when `computerAccess != null`. `Code` / `settings_developer` when `showDeveloper`. `Info` / `settings_about` / `AboutCopy.settingsValue` text, error color when `dot` is true, always.

When a row had both a subtitle and a trailing value, the tile shows the trailing value only. Subtitles that are the only secondary line (`appaccess_row_sub`, `settings_during_work_sub`, `settings_memory_sub`) stay on the tile.

In `Surfaces.kt`, rename `MikaCard` to `PaperCard` and update call sites. Point `StateCard` at `PaperShapes.Card`, icon size `18.dp`, and `cardSurface`. `PlansScreen` keeps calling `StateCard`.

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.theme.PaperWindDialTest --tests com.windy.app.ui.AboutCopyTest`

Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/windy/app/ui/SettingsScreen.kt app/src/main/java/com/windy/app/ui/components/Surfaces.kt app/src/main/res app/src/androidTest/java/com/windy/app/ui/SettingsScreenTest.kt app/src/test/java/com/windy/app/ui/theme/PaperWindDialTest.kt
git commit -m "feat: Paper Wind Dial settings home"
```

---

### Task 5: Chat chrome

**Files:**
- Modify: `app/src/main/java/com/windy/app/ui/ChatScreen.kt`
- Modify: `app/src/main/java/com/windy/app/ui/components/Controls.kt`
- Modify: `app/src/main/java/com/windy/app/ui/theme/Tokens.kt`
- Modify: `app/src/test/java/com/windy/app/ui/theme/PaperWindDialTest.kt`
- Test: `app/src/test/java/com/windy/app/ui/theme/PaperWindDialTest.kt`

**Interfaces:**
- Consumes: `userBubble`, `userBubbleText`, `surface`, `hair`, `ink` from Task 1. `PaperIcons.Menu` and `PaperIcons.New` from Task 3. `PaperIcons.Up` path is not the send control.
- Produces: `PaperButton` and `PaperSwitch` (renames of the composables declared in `Controls.kt`). `AssistantSlot` is private in `ChatScreen.kt`. `WINDY_WORDMARK` stays until Task 7.

- [ ] **Step 1: Write the failing test**

Add:

```kotlin
@Test
fun chatHasNoWordmarkAndUsesPaperBubbles() {
    val chat = File("src/main/java/com/windy/app/ui/ChatScreen.kt").readText()
    assertFalse(chat.contains("WINDY_WORDMARK"))
    assert(chat.contains("Alignment.CenterStart"))
    assert(chat.contains("Alignment.CenterEnd"))
    assert(chat.contains("userBubble"))
    assert(chat.contains("2.dp"))
    assertFalse(chat.contains("RoundedCornerShape(12.dp)"))
    val controls = File("src/main/java/com/windy/app/ui/components/Controls.kt").readText()
    assert(controls.contains("fun PaperButton"))
    assert(controls.contains("fun PaperSwitch"))
    assertFalse(controls.contains("fun MikaButton"))
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.theme.PaperWindDialTest.chatHasNoWordmarkAndUsesPaperBubbles`

Expected: FAIL. `ChatScreen.kt` still references `WINDY_WORDMARK` and `Alignment.CenterEnd` is the user bubble.

- [ ] **Step 3: Write minimal implementation**

In `TopBar`, when `brand` is non-null, lay the row out as left button, `Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { brand() }`, right slot. Use `heightIn(min = PaperSize.TopBar)` instead of a fixed height so the subtitle can sit under the mark. Do not also draw `subtitle` on the right when `brand` is set.

In `ChatScreen`’s `TopBar` call, remove the `WINDY` `Text`. The brand column is the 20dp `AirflowMark` and, under it, the existing status subtitle at 12sp, one line, ellipsis, centered. Pass `subtitle = null` into `TopBar`. Subtitle color stays: success `ok`, needs-attention `warn`, the old accent tone `ink`.

`UserBubble`: `contentAlignment = Alignment.CenterStart` and `horizontalAlignment = Alignment.Start`. The text container is `background(colors.userBubble, PaperShapes.UserBubble)` with no border. Text color is `colors.userBubbleText`. Selection is `TextSelectionColors(colors.userBubbleText, colors.userBubbleText.copy(alpha = 0.35f))`. Max width stays `maxWidth * 0.8f`. Quote, attachment, page chip, and steer note stay in the same order.

Add:

```kotlin
@Composable
private fun AssistantSlot(content: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
        Box(Modifier.widthIn(max = maxWidth * 0.8f)) { content() }
    }
}
```

`answerSurface` fills `surface`, 1dp `hair` border, `PaperShapes.AnswerBubble`, padding 14dp horizontal and 12dp vertical. Wrap `DraftText`, `FinishedReply`, `InterruptedReply`, and the final `AnswerArea` call sites in `AssistantSlot`. Do not wrap `WorkBlock`. Interrupted text stays `ink2`.

`WorkBlock`’s `Spinner` uses track `hair` and head `ink`. When paused, track is `warnSoft` and head is `warn`.

Composer outer `Box` drops the horizontal 16dp inset. Draw a 2dp `ink` rect across the top of the input row with `drawBehind`, background `bg`, no rounded border and no shadow. Put 16dp horizontal padding on the inner row. Attach, mic, and stop stay `PaperIcons.Plus`, `Mic`, and `Stop`. Send is a 36dp circle. Enabled: circle fill `ink`, arrow fill `userBubbleText`. That is a black circle and a white arrow on light, and a paper circle and an ink arrow on dark. Disabled: circle fill `hair`, arrow fill `ink2`. Arrow path: `M12 6 L18 16 H13.2 V19 H10.8 V16 H6 Z`, drawn as a filled `ImageVector` local to the send control, 16dp, inside the circle.

Rename `fun MikaButton` to `fun PaperButton` and `fun MikaSwitch` to `fun PaperSwitch`. Replace call sites under `app/src`. Remove the chat-bar use of `WINDY_WORDMARK`. Leave the constant and `PaperType.Wordmark` in `Tokens.kt`. `AboutScreen` still reads them until Task 7.

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.theme.PaperWindDialTest`

Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/windy/app/ui/ChatScreen.kt app/src/main/java/com/windy/app/ui/components/Controls.kt app/src/main/java/com/windy/app/ui/theme/Tokens.kt app/src app/src/test/java/com/windy/app/ui/theme/PaperWindDialTest.kt
git commit -m "feat: Paper Wind Dial chat chrome"
```

---

### Task 6: Capsule light identity

**Files:**
- Modify: `app/src/main/java/com/windy/app/capsule/CapsuleContent.kt`
- Modify: `app/src/main/java/com/windy/app/capsule/CapsuleCardContent.kt`
- Modify: `app/src/test/java/com/windy/app/ui/theme/PaperWindDialTest.kt`
- Test: `app/src/test/java/com/windy/app/ui/theme/PaperWindDialTest.kt`

**Interfaces:**
- Consumes: `CapsuleChrome` from Task 1. `morphGlass` already fills `CapsuleChrome.fill` and strokes 1dp with `ring` or `needs`.
- Produces: `HoldRing` is `2.dp`. Collapsed mark stays `AirflowMark` tinted `CapsuleChrome.mark`. No wordmark in the capsule.

- [ ] **Step 1: Write the failing test**

Add:

```kotlin
@Test
fun capsuleHoldRingIsTwoDpOnPaper() {
    val capsule = File("src/main/java/com/windy/app/capsule/CapsuleContent.kt").readText()
    assert(capsule.contains("private val HoldRing = 2.dp"))
    assert(capsule.contains("CapsuleChrome"))
    assertFalse(capsule.contains("WINDY"))
    val card = File("src/main/java/com/windy/app/capsule/CapsuleCardContent.kt").readText()
    assert(card.contains("Alignment.CenterStart"))
    assert(card.contains("userBubble") || card.contains("CapsuleChrome"))
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.theme.PaperWindDialTest.capsuleHoldRingIsTwoDpOnPaper`

Expected: FAIL. `HoldRing` is `3.dp`.

- [ ] **Step 3: Write minimal implementation**

Set `private val HoldRing = 2.dp`. Leave the press alpha on `CapsuleChrome.holdRing`. Do not add a second hue.

In `CapsuleCardContent.kt`, the user message `BoxWithConstraints` that uses `Alignment.CenterEnd` becomes `Alignment.CenterStart`, with `horizontalAlignment = Alignment.Start`. Its bubble fill is `#1A1A1A` (`CapsuleChrome.label` is that ink) and its text is `#FFFFFF`. The assistant text in that file is a right-aligned card: `Alignment.CenterEnd`, max width 80%, fill `#FFFFFF`, 1dp border `#E4E1DA`, text `#1A1A1A`, 16dp corners. Use those hexes, not `PaperTheme.colors`, so a dark app theme cannot invert the capsule.

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.theme.PaperWindDialTest`

Expected: PASS.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/windy/app/capsule/CapsuleContent.kt app/src/main/java/com/windy/app/capsule/CapsuleCardContent.kt app/src/test/java/com/windy/app/ui/theme/PaperWindDialTest.kt
git commit -m "feat: paper identity for the floating capsule"
```

---

### Task 7: About, splash, welcome, drawer, and the Mika purge

**Files:**
- Modify: `app/src/main/java/com/windy/app/ui/AboutScreen.kt`
- Modify: `app/src/main/java/com/windy/app/ui/MainActivity.kt`
- Modify: `app/src/main/java/com/windy/app/ui/ChatDrawer.kt`
- Modify: `app/src/main/java/com/windy/app/ui/WelcomeScreen.kt`
- Modify: `app/src/main/java/com/windy/app/ui/theme/Tokens.kt`
- Modify: `app/src/main/res/values/themes.xml`
- Modify: `app/src/main/res/values-night/themes.xml`
- Modify: `app/src/main/java/com/windy/app/ui/LicensesScreen.kt` (the three user-visible sentences only)
- Modify: every `app/src/main/res/values*/strings*.xml` value that still contains `mika`
- Modify: `app/src/test/java/com/windy/app/ui/theme/PaperWindDialTest.kt`
- Test: `PaperWindDialTest`, `AboutCopyTest`

**Interfaces:**
- Consumes: `LightColors.bg` and `LightColors.mark` for the splash so dark theme cannot hide the mark. `AboutCopy.TAGLINE`, `AboutCopy.version`, `AboutCopy.DATA_NOTE`.
- Produces: splash timings unchanged (`400`, `200`, `240`). Color resource name `paper_bg`. About test tag `about-mark`. Drawer gear icon is `PaperIcons.Gear`.

- [ ] **Step 1: Write the failing test**

Add:

```kotlin
@Test
fun splashIsPaperAndAboutHasNoWordmark() {
    val day = File("src/main/res/values/themes.xml").readText()
    val night = File("src/main/res/values-night/themes.xml").readText()
    assert(day.contains("<color name=\"paper_bg\">#F7F6F2</color>"))
    assert(night.contains("<color name=\"paper_bg\">#F7F6F2</color>"))
    assertFalse(day.contains("mika_bg"))
    val main = File("src/main/java/com/windy/app/ui/MainActivity.kt").readText()
    assert(main.contains("LightColors.bg"))
    assert(main.contains("LightColors.mark"))
    assert(main.contains("SPLASH_IN_MS = 400"))
    assert(main.contains("if (reduceMotion) return@LaunchSplash content()"))
    val about = File("src/main/java/com/windy/app/ui/AboutScreen.kt").readText()
    assert(about.contains("about-mark"))
    assertFalse(about.contains("WINDY_WORDMARK"))
    assertFalse(about.contains("about_check"))
    val drawer = File("src/main/java/com/windy/app/ui/ChatDrawer.kt").readText()
    assertFalse(drawer.contains("Text(\"Windy\""))
    assert(drawer.contains("16.dp"))
    assertFalse(File("src/main/java/com/windy/app/ui/theme/Tokens.kt").readText().contains("WINDY_WORDMARK"))
}

@Test
fun stringValuesDoNotContainMika() {
    val value = Regex(">([^<]*[Mm]ika[^<]*)<")
    val hits = mutableListOf<String>()
    File("src/main/res").walk().filter { it.extension == "xml" && "/values" in it.path }.forEach { file ->
        value.findAll(file.readText()).forEach { hits += "${file.path}: ${it.groupValues[1].trim()}" }
    }
    org.junit.Assert.assertEquals(emptyList<String>(), hits)
    val zh = File("src/main/res/values-zh/strings_chat.xml").readText()
    assert(zh.contains("产品体验群今天都聊了些啥"))
    val en = File("src/main/res/values/strings_sandbox.xml").readText()
    assert(en.contains("The built-in command is missing (incomplete package)"))
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.theme.PaperWindDialTest.splashIsPaperAndAboutHasNoWordmark --tests com.windy.app.ui.theme.PaperWindDialTest.stringValuesDoNotContainMika`

Expected: FAIL. `mika_bg` is still `#000000`, and string values still contain `mika`.

- [ ] **Step 3: Write minimal implementation**

`AboutScreen` hero: delete the rounded plate and the wordmark `Text`. Center `AirflowMark(72.dp, Modifier.testTag("about-mark"))`. Keep the tagline, `about-version`, and `DATA_NOTE`. Do not add rows. `PageScaffold` already uses `AboutCopy.TITLE`, which is `settings_about` (`关于` after Task 4).

`LaunchSplash`: `background(LightColors.bg)` and `AirflowMark(48.dp, tint = LightColors.mark)`. Keep the 400 / 200 / 240 timings and the reduced-motion early return. In both `themes.xml` files, rename `mika_bg` to `paper_bg` and set the color to `#F7F6F2`. Point `android:windowBackground` at `@color/paper_bg`.

`ChatDrawer` header: delete `Text("Windy", ...)`. Keep the mark, the readiness dot, and the status text. `DrawerShape` outer corners are `16.dp`. The footer settings icon is `PaperIcons.Gear`. Nav icons stay the filled set from Task 3.

`WelcomeScreen`: keep `AirflowMark(48.dp)` on the page background. No wordmark. Title stays `PaperType.LargeTitle` (Medium).

Delete `WINDY_WORDMARK` and `PaperType.Wordmark` from `Tokens.kt`. Task 5 left both in place. `AboutScreen` is the last reader, and this task removes that reader before the delete.

Purge string values with this script. It applies the locked sentences first, then replaces a remaining product-name `Mika` / `mika` inside text nodes. It does not edit attributes, so resource ids such as `browser_login_for_mika` stay.

```bash
python3 - << 'PY'
import re
from pathlib import Path
locked = {
    ("values-zh/strings_chat.xml", "chat_example_group_summary"): "帮我总结微信群聊，产品体验群今天都聊了些啥",
    ("values-b+zh+Hant/strings_chat.xml", "chat_example_group_summary"): "幫我總結微信群聊，產品體驗群今天都聊了些啥",
    ("values-zh/strings_sandbox.xml", "install_no_client"): "缺少内置命令（安装包不完整）",
    ("values-b+zh+Hant/strings_sandbox.xml", "install_no_client"): "缺少內建指令（安裝包不完整）",
    ("values/strings_sandbox.xml", "install_no_client"): "The built-in command is missing (incomplete package)",
    ("values-es/strings_sandbox.xml", "install_no_client"): "Falta el comando integrado (paquete incompleto)",
    ("values-pt/strings_sandbox.xml", "install_no_client"): "O comando integrado não foi encontrado (pacote incompleto)",
    ("values-ru/strings_sandbox.xml", "install_no_client"): "Отсутствует встроенная команда (пакет неполный)",
    ("values-ko/strings_sandbox.xml", "install_no_client"): "내장 명령이 없어요 (패키지가 불완전해요)",
    ("values-ja/strings_sandbox.xml", "install_no_client"): "組み込みコマンドがありません（パッケージが不完全です）",
    ("values-in/strings_sandbox.xml", "install_no_client"): "Perintah bawaan tidak ada (paket tidak lengkap)",
    ("values-zh/strings_phone.xml", "fail_key_unreadable_body"): "Windy 读不出配对时用的那把密钥了，需要重新配对一次。重新配对会换一把新的，系统「已配对的设备」里旧的那条可以删掉。",
    ("values-b+zh+Hant/strings_phone.xml", "fail_key_unreadable_body"): "Windy 讀不出配對時用的那把金鑰了，需要重新配對一次。重新配對會換一把新的，系統「已配對的裝置」裡舊的那條可以刪掉。",
    ("values/strings_phone.xml", "fail_key_unreadable_body"): "Windy can no longer read the key it used for pairing. Pair again once; Windy will make a new key, and the old entry in Paired devices can be removed.",
    ("values-es/strings_phone.xml", "fail_key_unreadable_body"): "Windy ya no puede leer la clave que usó para vincular. Vincula de nuevo una vez; Windy creará una clave nueva y podrás quitar la entrada antigua de Dispositivos vinculados.",
    ("values-pt/strings_phone.xml", "fail_key_unreadable_body"): "O Windy não consegue mais ler a chave usada no pareamento. Pareie de novo uma vez; o Windy criará uma chave nova e a entrada antiga em Dispositivos pareados poderá ser removida.",
    ("values-ru/strings_phone.xml", "fail_key_unreadable_body"): "Windy больше не может прочитать ключ, использованный при сопряжении. Выполните сопряжение ещё раз: Windy создаст новый ключ, а старую запись в списке сопряжённых устройств можно удалить.",
    ("values-ko/strings_phone.xml", "fail_key_unreadable_body"): "Windy가 페어링에 쓴 키를 더 이상 읽을 수 없어요. 한 번 다시 페어링하면 Windy가 새 키를 만들고, 페어링된 기기 목록의 이전 항목은 삭제해도 돼요.",
    ("values-ja/strings_phone.xml", "fail_key_unreadable_body"): "Windy がペア設定に使ったキーを読み取れなくなりました。もう一度ペア設定してください。Windy が新しいキーを作ります。「ペア設定したデバイス」にある古い項目は削除してかまいません。",
    ("values-in/strings_phone.xml", "fail_key_unreadable_body"): "Windy tidak bisa lagi membaca kunci yang dipakai untuk memasangkan. Pasangkan sekali lagi; Windy akan membuat kunci baru dan entri lama di Perangkat terpasang bisa dihapus.",
}
pat = re.compile(r'(<string\s+name="([^"]+)"[^>]*>)(.*?)(</string>)', re.S)
for folder in Path("app/src/main/res").glob("values*"):
    for f in folder.glob("strings*.xml"):
        text = f.read_text()
        rel = f"{folder.name}/{f.name}"
        def repl(m, rel=rel):
            key = m.group(2)
            body = locked.get((rel, key), m.group(3).replace("Mika", "Windy").replace("mika", "Windy"))
            return m.group(1) + body + m.group(4)
        new = pat.sub(repl, text)
        item_pat = re.compile(r'(<item\b[^>]*>)(.*?)(</item>)', re.S)
        new = item_pat.sub(lambda m: m.group(1) + m.group(2).replace("Mika", "Windy").replace("mika", "Windy") + m.group(3), new)
        if new != text:
            f.write_text(new)
PY
```

Do not run that replace on Kotlin. These literals are user-visible and get the sentences below. Everything else that contains `mika` in `app/src/main/java` (log tags, `KeystoreKeyCipher` aliases, thread names, `mika@${Build.MODEL}`, asset path `sandbox/mika`, and the copied argv `mika connect`) stays, because renaming it changes keys, pairing, or the real client command. The purge test scans resource values only.

In `LicensesScreen.kt`, replace the three sentences:

- `文件名 mika-<版本>-gpl-sources.tar.gz` becomes `文件名以版本号和 gpl-sources.tar.gz 结尾`
- `其中的 mika 命令与技能脚本` becomes `其中的内置命令与技能脚本`
- `同样放在 mika-<版本>-gpl-sources.tar.gz 里` becomes `同样放在那个 gpl-sources 压缩包里`

Leave `about_tagline` and `about_data_note` as `AboutCopyTest` already locks them. Do not delete update or feedback string resources. `AppUpdatePrompt` still uses them. `AboutScreen` still does not open those sheets.

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.theme.PaperWindDialTest --tests com.windy.app.ui.AboutCopyTest`

Expected: PASS. `aboutTaglinesMatchTheLockedTable` still matches every locale.

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/windy/app/ui/AboutScreen.kt app/src/main/java/com/windy/app/ui/MainActivity.kt app/src/main/java/com/windy/app/ui/ChatDrawer.kt app/src/main/java/com/windy/app/ui/WelcomeScreen.kt app/src/main/java/com/windy/app/ui/LicensesScreen.kt app/src/main/java/com/windy/app/ui/theme/Tokens.kt app/src/main/res app/src/test/java/com/windy/app/ui/theme/PaperWindDialTest.kt
git commit -m "feat: paper splash and remove user-visible Mika"
```

---

### Task 8: Instrumented tests and the unit-test gate

**Files:**
- Modify: `app/src/androidTest/java/com/windy/app/ui/AboutScreenTest.kt`
- Test: `app/src/androidTest/java/com/windy/app/ui/AboutScreenTest.kt`
- Test: `app/src/androidTest/java/com/windy/app/ui/SettingsScreenTest.kt` (edited in Task 4; this task runs it and does not change it)

**Interfaces:**
- Consumes: `PaperTheme` from Task 1. About tag `about-mark` from Task 7. Settings labels from Task 4.
- Produces: `showsVersionAndPrivacyWithoutRows` no longer requires the text `WINDY`. It requires tag `about-mark`, the locked tagline, `版本 0.1.0`, and `AboutCopy.DATA_NOTE`.

- [ ] **Step 1: Write the failing test**

In `AboutScreenTest.about()` and every other `MikaTheme {` that the rename in Task 1 already turned into `PaperTheme`, leave `PaperTheme`. In `showsVersionAndPrivacyWithoutRows`, delete `compose.onNodeWithText("WINDY").assertIsDisplayed()` and add:

```kotlin
compose.onNodeWithTag("about-mark").assertIsDisplayed()
compose.onAllNodesWithText("WINDY").assertCountEquals(0)
```

Keep the assertions that `Beta`, `构建`, `替你把事办成`, `检查更新`, `更新记录`, `联系作者`, `反馈问题`, `开源仓库`, `使用说明与参与方式`, `AboutCopy.AUTHOR`, and tag `about-license` are absent.

`SettingsScreenTest` already uses the Task 4 labels. Do not put `基本`, `Token 用量`, `悬浮胶囊`, `恢复与修复`, `开发者选项`, or `关于 Windy` back.

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.theme.PaperWindDialTest`

Expected: PASS. This step does not expect an instrumented failure. The instrumented files are source updates checked by the next step.

- [ ] **Step 3: Write minimal implementation**

The Step 1 edits are the implementation. There is no extra production code.

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.theme.PaperWindDialTest --tests com.windy.app.ui.AboutCopyTest`

Expected: PASS.

Then run:

```bash
./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.windy.app.ui.AboutScreenTest,com.windy.app.ui.SettingsScreenTest
```

Expected: PASS when a device is connected. `showsVersionAndPrivacyWithoutRows` finds `about-mark`, `你手机上的私人助理`, `版本 0.1.0`, and the privacy paragraph, and finds no `WINDY`, Beta, 构建, or the forbidden rows. `homeRowsOpenTheirPages` records the callback list from Task 4. If no device is connected, the command fails with “No connected devices”. Say that in the commit message and do not skip the unit tests.

- [ ] **Step 5: Commit**

```bash
git add app/src/androidTest/java/com/windy/app/ui/AboutScreenTest.kt app/src/androidTest/java/com/windy/app/ui/SettingsScreenTest.kt
git commit -m "test: Paper Wind Dial about and settings labels"
```

---

### Task 9: Version 1.0.9 arm64 release APK

**Files:**
- Modify: `app/build.gradle.kts` (`versionCode` and `versionName` only)
- Modify: `app/src/test/java/com/windy/app/ui/theme/PaperWindDialTest.kt`
- Test: `app/src/test/java/com/windy/app/ui/theme/PaperWindDialTest.kt`

**Interfaces:**
- Consumes: the release signing config already on `release` (`keystore/windy-release.jks`, alias `windy`, store password `windy-local`). ABI split is already enabled when the task name contains `release`, and it writes `app-arm64-v8a-release.apk` plus `app-universal-release.apk`.
- Produces: `versionCode = 37`, `versionName = "1.0.9"`. `updates/latest.json` stays at 1.0.7 / 35. `BuildConfig.BETA` stays `true`. About still does not render it.

- [ ] **Step 1: Write the failing test**

Add:

```kotlin
@Test
fun appVersionIsOneZeroNine() {
    val gradle = File("build.gradle.kts").readText()
    assert(gradle.contains("versionCode = 37"))
    assert(gradle.contains("versionName = \"1.0.9\""))
    val feed = File("../updates/latest.json").readText()
    assert(feed.contains("\"version\": \"1.0.7\""))
    assert(feed.contains("\"versionCode\": 35"))
}
```

- [ ] **Step 2: Run test to verify it fails**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.theme.PaperWindDialTest.appVersionIsOneZeroNine`

Expected: FAIL because `versionCode` is 36 and `versionName` is `1.0.8`.

- [ ] **Step 3: Write minimal implementation**

In `app/build.gradle.kts` `defaultConfig`, set `versionCode = 37` and `versionName = "1.0.9"`. Do not edit `updates/latest.json`, `BuildConfig.BETA`, or the signing block.

- [ ] **Step 4: Run test to verify it passes**

Run: `./gradlew :app:testDebugUnitTest --tests com.windy.app.ui.theme.PaperWindDialTest`

Expected: PASS.

Then:

```bash
./gradlew :app:assembleRelease
```

Expected: `BUILD SUCCESSFUL`. The signed arm64 APK is `app/build/outputs/apk/release/app-arm64-v8a-release.apk`. Confirm the manifest version:

```bash
aapt dump badging app/build/outputs/apk/release/app-arm64-v8a-release.apk | head -n 1
```

Expected: the line contains `versionCode='37'` and `versionName='1.0.9'`. If `aapt` is absent, the Gradle version fields plus the unit test are the check. Do not invent a second version source. Do not upload the APK and do not edit `updates/latest.json`.

- [ ] **Step 5: Commit**

```bash
git add app/build.gradle.kts app/src/test/java/com/windy/app/ui/theme/PaperWindDialTest.kt
git commit -m "chore: ship Windy 1.0.9"
```
