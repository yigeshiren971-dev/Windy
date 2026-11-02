# Windy visual redesign — Monochrome Signal

Status: shipped in 1.0.8. Superseded for 1.0.9 and later by [Paper Wind Dial](2026-11-02-windy-paper-wind-dial-design.md). Do not implement this document again.

Goal: a full visual overhaul so Windy looks unrelated to upstream Mika. Product behavior stays as it is.

Success: placed next to Mika, the two apps share no logo, illustration, or chrome identity. Color, type, components, and layout chrome all change. Features, navigation, copy, and logic stay as they are, except the About screen content locked below. That content is the shipped Windy 1.0.7 About screen. The strings still in this tree (`about_tagline`, `about_data_note`, and the update / feedback / license rows) are the pre-1.0.7 text and are not what the screen shows.

## Decisions locked with this spec

The approved brief names one dark palette. The app already has a System / Light / Dark setting (`ThemeMode` in `app/src/main/java/com/windy/app/ui/theme/Theme.kt`). That setting stays. Both appearances are Monochrome Signal, so choosing Light does not bring back Mika’s blue accent or illustration.

Dark is the canonical identity and uses the approved hex values. Light is the same system inverted onto paper: black ink, white surfaces, hairline rules, no second accent hue.

Semantic status (success, needs-you, error) keeps a muted hue so those states stay distinguishable. Those hues never appear on the logo, wordmark, bubbles, primary buttons, or the floating capsule’s resting chrome.

Kotlin names (`MikaTheme`, `MikaColors`, `MikaButton`, `MikaLogo`, resource ids) stay. This pass replaces pixels, not symbols.

## Brand and logo

Name: Windy.

The mark is an abstract airflow symbol: two offset fine arcs (a wind slice). It is a stroke drawing. It contains no letter, no character, and no illustration.

Draw it once as a vector and reuse it everywhere the launcher bitmap is used today (`R.drawable.windy_launcher_art` via `MikaLogo`, the About hero, the welcome screen, and the capsule).

| Use | Size | Color |
| --- | --- | --- |
| In-app mark on dark | 20dp in the chat bar; 48dp on the splash; 72dp in About | `#C5CAD1` |
| In-app mark on light | same sizes | `#3A3F48` |
| App icon | centered in the adaptive-icon safe zone | `#C5CAD1` on `#0A0B0D` |
| Status-bar notification | same two arcs, single-color silhouette | white; the system tints it |

Vector, viewBox `0 0 24 24`, fill none, stroke width `1.5`, round caps and joins:

- Upper, shorter arc: `M 6.5 9.2 C 9.2 6.6, 14.2 6.4, 17.8 8.6`
- Lower, longer arc, shifted down: `M 4.2 14.6 C 8.4 11.2, 14.6 11.6, 19.6 15.4`

App icon: a near-black rounded square. Adaptive icon background is solid `#0A0B0D`. Foreground is the silver mark. Any pre-adaptive fallback is the same square with a corner radius of 22% of the side. Notification icon `app/src/main/res/drawable/ic_notification.xml` becomes these two arcs. Delete the current two-block bridge glyph and stop referencing `windy_launcher_art` from `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`.

Wordmark: the Latin capitals `WINDY` in the platform sans, weight Light (300), letter-spacing `0.18em`. The mark may stand alone (splash, capsule, icon). Chinese UI text uses the OS CJK font; do not bundle a font file. Body and UI labels use Regular (400) and Medium (500) only. Display titles that are Bold or SemiBold today (`MikaType.LargeTitle`, `Title`, `BodyStrong`) drop to Medium. Light is reserved for the wordmark.

## Color

Every screen reads these tokens from the theme. No screen hard-codes a brand hex, and no brush is a gradient.

### Dark (approved)

| Token | Hex | Use |
| --- | --- | --- |
| Background | `#0A0B0D` | Pages, composer fill, capsule fill, icon field |
| Surface | `#12141A` | Sheets, assistant panel, status panels |
| Divider | `#2A2E36` | Hairlines, input border, unchecked switch track |
| Primary text | `#F4F5F7` | Body, enabled icons, primary button fill |
| Secondary text | `#9AA0A8` | Subtitles, hints that must stay quiet, disabled icons |
| Tertiary text | `#7D838C` | Footnotes. Chosen so 12sp type stays at least 4.5:1 on `#0A0B0D` |
| Mark / cold line | `#C5CAD1` | Airflow mark |
| User bubble stroke | `#E8EAED` | 1dp outline of the user message |

Pressed and focused surfaces lighten with white at 8% over the surface. They do not introduce a hue.

### Light (inverse)

| Token | Hex | Use |
| --- | --- | --- |
| Background | `#F4F5F7` | Pages |
| Surface | `#FFFFFF` | Sheets |
| Assistant panel | `#E6E8EC` | The gray panel on paper |
| Divider | `#D5D8DE` | Hairlines, input border |
| Primary text | `#0A0B0D` | Body, enabled icons, primary button fill |
| Secondary text | `#5C616A` | Subtitles |
| Tertiary text | `#6E747C` | Footnotes |
| Mark | `#3A3F48` | Airflow mark |
| User bubble stroke | `#0A0B0D` | 1dp outline |

Pressed surfaces darken with black at 6%.

### Status only

Use these for success, needs-you, and error text, dots, and icon tints. Do not use them for buttons, bubbles, the logo, or the capsule’s idle ring.

| Role | Dark text | Dark soft ground | Light text |
| --- | --- | --- | --- |
| Success | `#8FA892` | `#2F3A32` | `#2F6B45` |
| Needs you | `#C4A574` | `#3A3428` | `#8A5A12` |
| Error | `#C98A86` | `#3A2C2C` | `#8E3A36` |

Charts (usage series) use a silver ramp — `#F4F5F7`, `#9AA0A8`, `#7D838C`, `#5C6168` — instead of the current blue / orange / green series. A series that encodes status uses the status text color.

Material mapping follows the same tokens: `primary` is primary text. `MikaColors.accent` is primary text (`#F4F5F7` on dark, `#0A0B0D` on light). `accentSoft` is the press wash (white at 8% on dark, black at 6% on light). No token keeps `#0A7CFF` or `#3D97FF`.

Chart series on light are `#0A0B0D`, `#5C616A`, `#6E747C`, `#D5D8DE`. Light status grounds, used only behind a status icon or pill, are success `#E5EFE8`, needs-you `#F3EBD9`, error `#F6E6E4`.

## Type and spacing

System sans. Chinese follows the OS; English stays on the same family. Weights: Regular and Medium, plus Light for `WINDY` only.

Spacing is an 8dp rhythm: 8, 16, 24. Page inset stays 16dp. 4dp is allowed only inside a control (icon optical alignment). 12dp is the corner radius, not a spacing step.

Corners are 12dp on bubbles, assistant panels, inputs, buttons, and the top of sheets. Message bubbles are one radius on all four corners. The 20dp bubble with a 6dp tail (`MikaShapes.UserBubble`, `AnswerBubble`) goes away.

Iconography stays the existing 1.7px stroke set (`MikaIcons`). Do not replace line icons with filled shapes. Send remains the thin up-stroke, drawn as an icon with no disk behind it.

## Main chat

Files: `ChatScreen.kt`, `components/Controls.kt` (`TopBar`), `components/Logo.kt`.

Top bar, left to right: the existing menu line icon (drawer), then the airflow mark at 20dp, then `WINDY`. The title is no longer centered. The right side keeps the new-conversation line icon and the existing status subtitle, in secondary text. When that subtitle is success or needs-you, it uses the status text color. The old accent (blue) tone uses primary text.

User messages: a bubble with no fill, a 1dp cold stroke (`#E8EAED` on dark, `#0A0B0D` on light), 12dp corners, primary-color text. Max width stays 80%. Quotes, attachments, page chips, and the steer note stay in the same order and do the same things. The long-press lift uses the same outline, plus the existing shadow token flattened to none.

Assistant messages: a panel filled with surface on dark (`#12141A`) and `#E6E8EC` on light, 12dp corners, primary text. Interrupted text stays secondary color on that same panel. Draft, finished-before-steer, and the final answer share this panel.

Input: the composer spans the screen width inside the 16dp page inset. Fill is the page background. Border is 1dp divider color, 12dp corners. The glass blur, the floating shadow, and the vertical fade behind the bar (`Composer`’s gradient brush) go away. Attach, stop, voice-hold, quote chip, and the attachment tray stay in place, drawn as thin line icons. Send is the line icon, primary text when it can send, secondary text when it cannot. No filled circle behind it.

The chat top bar’s menu badge (other conversations running) stays an 8dp disk and uses primary text.

Input width: the border runs from the left 16dp page inset to the right 16dp inset. That is the full content width. It does not run under the display edge.

## Floating capsule

File: `app/src/main/java/com/windy/app/capsule/CapsuleContent.kt`.

The overlay still docks, morphs from a circle to a wide pill, and exposes the same actions. In both app themes the capsule uses the dark identity: opaque fill `#0A0B0D`, 1dp ring `#C5CAD1`, mark `#C5CAD1`, label `#F4F5F7`, secondary label `#9AA0A8`. The collapsed circle shows the airflow mark. Hold-to-talk brightens the ring to `#F4F5F7`. Needs-you tints the ring with dark needs-you `#C4A574` and keeps the existing badge dot; the body stays `#0A0B0D` with no wash. No blur, no colored glass, no drop shadow.

## Settings, About, splash

Settings (`SettingsScreen.kt` and the shared rows): groups are lists on the page background. Rows are separated by a 1dp hairline in the divider color, inset to the label, which is the pattern already drawn by the row. `GroupCard` / `MikaCard` themselves become this flat group — page background, hairline rows, no fill, no shadow, no 16dp radius — so every screen that uses them (settings, welcome, self-check, and the rest) updates together. A surface that must read as a panel (assistant message, sheet, status summary) uses surface fill, 12dp corners, and a 1dp divider, with no shadow. `StateCard` drops the filled circle behind its icon and follows that panel. `IconTile` stops drawing the 30dp rounded color block; the line icon sits in the row, tinted with primary text, or with a status color when the row is a status. Switches: on dark, the checked track is `#F4F5F7` with a `#0A0B0D` thumb; unchecked track is `#2A2E36` with a `#9AA0A8` thumb. Light inverts that. Hit size stays 44×26.

Buttons (`MikaButton`): 12dp corners, no shadow, no gradient. The primary action is a solid fill of primary text with the page color as the label. Secondary and tonal actions are a 1dp divider border and a primary-text label. Text actions are a primary-text label with no fill. Heights stay at the current tap sizes.

About (`AboutScreen.kt`) is one centered column: mark, wordmark, tagline, version, privacy. Chrome follows this spec: the mark sits in the same near-black rounded square as the app icon (72dp, 22% corner), then the `WINDY` wordmark. The tagline is secondary text, centered, Regular. The version line is tertiary text, centered. The privacy paragraph is secondary text with a 16dp inset, on the page background, with no shield icon and no colored ground.

The screen’s content is exactly this, in every locale:

1. Tagline, with the “get things done” clause removed. Simplified Chinese is `你手机上的私人助理`.
2. One version line, the existing `about_version` pattern with `versionName` only. Simplified Chinese reads `版本 1.0.7` when that is the version name. There is no Beta chip and no build-hash line.
3. The privacy paragraph, ending at the sentence that Windy does not collect the user’s data. Simplified Chinese is `你发给 Windy 的话、屏幕内容和截图，只发给你自己设置的模型服务商。Windy 没有自己的服务器，不收集你的数据。`

Locale text:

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

The About screen has no list rows and no footer links. These are absent: 检查更新, 更新记录, 联系作者, 反馈问题, 关注作者, 开源仓库, 使用说明, the license link, and the author line. Their sheets are not opened from this screen. The privacy paragraph has no Mika update-disclaimer sentence in any locale. The settings entry and the drawer still open this screen.

Splash: the window background in both `themes.xml` files is `#000000` before the first Compose frame. `MainActivity` then paints a full-screen black layer with the mark centered at 48dp. The mark fades from 0 to 1 opacity in 400ms, holds 200ms, and the black layer fades out in 240ms onto whatever `MikaRoot` already shows (welcome on first run, chat otherwise). No new activity, no new route, and the launch intent is unchanged. When animator duration scale is 0, skip the overlay and show the destination immediately, matching `MikaMotion`.

Welcome uses the mark in place of `windy_launcher_art`, Medium for the title, the hairline list for the feature group, and the primary button for the start action. Onboarding steps are unchanged.

Sheets, dialogs, the file viewer, and self-check pick up the tokens and the button, list, and corner rules above. They do not keep a private blue accent.

## Forbidden

- The original Mika launcher illustration, and any use of `windy_launcher_art`.
- A letter W, Mika letterforms, or a cartoon character as the mark.
- Color gradients, including the composer’s fade.
- Blue accent chrome (`#0A7CFF`, `#3D97FF`) on buttons, bubbles, switches, links, or the capsule.
- Accent-colored buttons, circular glass icon buttons, and chunky elevated card stacks. The solid primary button specified above is silver on dark and ink on light, at 12dp, with no shadow.
- Heavy black display titles (Bold / Black weights).

## Scope

In scope: color, type, shape, icon art, and layout chrome across chat, capsule, settings, About, splash, welcome, and the shared components those screens use.

Out of scope:

- Feature changes, navigation changes, and copy changes outside the About screen. About content is in scope and is the 1.0.7 text in the About section: shortened tagline, version name only, privacy paragraph through the “does not collect your data” sentence, and no update, feedback, repository, guide, license, or author rows.
- Renaming `Mika*` symbols, packages, or resource ids.
- Repo marketing images under `docs/media/`.
- An APK or a build in order to accept this document.

## Acceptance

- Dark screens use the approved background, surface, divider, and text colors. Light screens use the inverse table and none of Mika’s blue.
- The airflow mark is the only logo in the launcher, notification icon, chat bar, capsule, About, welcome, and splash. The two path strings above match the vector.
- User bubbles are 12dp outline bubbles. Assistant replies are 12dp gray panels. The composer is a full-width thin border with a line-icon send.
- The capsule is a silver ring on a flat field. Settings groups are hairline lists.
- About shows the centered mark, `WINDY`, the locked tagline, `版本` / version name only, and the locked privacy paragraph. It shows no Beta chip, build hash, update row, changelog row, contact row, feedback row, follow row, repository row, guide row, license link, or author line. No privacy string contains a Mika update disclaimer.
- Cold start is black, the mark fades in, then the existing destination appears. Reduced motion skips the fade.
- Side by side with Mika: no shared logo, illustration, blue chrome, tailed blue user bubble, glass capsule, or chunky card stack.
- Sending, settings, the theme switch, and capsule actions behave as they do today. Opening About still opens About, and that screen shows the locked 1.0.7 content.
