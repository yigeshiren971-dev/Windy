# Windy visual redesign — Paper Wind Dial

Status: approved, not implemented. Target: 1.0.9 and later.

Name: **Paper Wind Dial** (纸面风向盘).

This document supersedes [Monochrome Signal](2026-11-02-windy-monochrome-signal-design.md) for the next redesign pass. 1.0.8 shipped that thin-line dark chrome. Do not implement Monochrome Signal again. Product behavior, features, navigation routes, settings callbacks, and store logic stay as they are. Chrome, layout shells, names and labels, icons, and the logo change.

Success, side by side with upstream Mika and with 1.0.8: a different logo (solid filled slices, not a stroke and not Mika art), a different settings home (status strip plus a labeled tile grid, not a list under 基本 / 隐私与数据 / 高级 / 关于), a different chat (left ink user blocks and right-aligned assistant cards, not outline bubbles and not a left `WINDY` title), and a light paper identity. No wordmark. No user-visible `Mika` or `mika`.

## Decisions locked with this spec

Canonical identity is light paper and ink. It is not dark. `ThemeMode` in `app/src/main/java/com/windy/app/ui/theme/Theme.kt` still offers System, Light, and Dark. Both appearances use Paper Wind Dial shapes. Choosing Dark does not bring back Mika’s blue accent, Mika’s illustration, or Monochrome Signal’s silver hairline chrome.

Dark inverts the same shapes onto an ink page with paper text. Component morphology does not change between themes: filled user blocks, bordered assistant cards, 16dp corners, solid mark, tile grid. The floating capsule is the exception locked below: it stays on the light paper identity in every `ThemeMode`.

Semantic status (success, needs attention, error) keeps a muted hue so those states stay distinguishable. Those hues never appear on the logo, bubbles, primary buttons, or the capsule’s resting chrome.

There is no wordmark. The Latin capitals `WINDY` are not drawn. The word `Windy` is not placed beside the mark in the chat bar, the drawer header, About, the splash, or the capsule. `Windy` remains the product name inside sentences, the launcher label (`app_name`), and talkback names that already say Windy.

About content stays compatible with the locked 1.0.7 screen: a short tagline, `versionName` only, and one privacy paragraph that ends on “does not collect your data.” Those About sentences are not rewritten in this pass. The 1.0.7 sentences in the About section are the approved text. The screen still has no update, changelog, contact, feedback, follow, repository, guide, license, or author row.

Package name stays `com.windy.app`. `applicationId` stays. Do not rename backend classes the user never sees (`MikaApp`, `MikaAccessibilityService`, and the rest), including when their file is edited only to purge a string. When a Compose UI file is edited for this pass, rename the Compose symbols declared in that file that contain `Mika` (`MikaTheme`, `MikaColors`, `MikaType`, `MikaIcons`, `MikaShapes`, `MikaButton`, `MikaSwitch`, `MikaCard`, `MikaSize`, `MikaSpace`, `MikaRadius`, `MikaMotion`, `MikaRoot`) to the `Paper` prefix (`PaperTheme`, and so on). Update call sites enough to compile. Delete `WINDY_WORDMARK` once nothing draws it.

## Brand and logo

The mark is a solid flat airflow symbol: two offset filled slices. The upper slice is shorter. The lower slice is longer and shifted down and to the left. No stroke, no gradient, no letter, no character.

Draw it once as a vector and reuse that geometry everywhere the mark is shown: `app/src/main/res/drawable/ic_airflow.xml`, the adaptive foreground, the notification icon, chat, the drawer, About, welcome, splash, and the capsule. Replace the current thin-stroke paths. If `windy_launcher_art` or any other Mika illustration drawable is still referenced, delete it and point those call sites at this mark.

ViewBox `0 0 24 24`. Two filled paths. `fillColor` carries the color; `strokeWidth` is absent. `fillType` is `nonZero`.

Upper, shorter slice:

```
M 7.6 10.4 C 10.4 7.0, 14.6 6.8, 18.2 9.2 L 16.9 11.3 C 14.2 9.4, 10.8 9.6, 8.7 12.2 Z
```

Lower, longer slice:

```
M 4.4 15.2 C 8.6 11.2, 15.0 11.4, 20.2 15.8 L 18.6 17.9 C 14.4 14.4, 9.0 14.2, 5.8 17.4 Z
```

| Use | Size | Color |
| --- | --- | --- |
| In-app mark on paper | 20dp in the chat bar and drawer; 48dp on welcome and splash; 72dp on About | `#1A1A1A` |
| In-app mark on the dark theme | same sizes | `#F7F6F2` |
| App icon | centered in the adaptive-icon safe zone | `#F7F6F2` on `#1A1A1A` |
| Status-bar notification | the same two filled slices, one silhouette | white; the system tints it |
| Capsule | the same slices, sized to the collapsed circle | `#1A1A1A` on paper |

The mark sits directly on the page. About, splash, and welcome do not put it on a rounded-square plate.

App icon: adaptive background is solid `#1A1A1A` (`launcher_background`). Foreground is `ic_launcher_foreground.xml` with the two filled paths in `#F7F6F2`. The monochrome layer points at `ic_airflow.xml`. Any pre-adaptive fallback (`ic_launcher_legacy.xml`) is the same square, corner radius 22% of the side, fill `#1A1A1A`, mark `#F7F6F2`. Notification icon `ic_notification.xml` uses the two filled paths and fill `#FFFFFFFF`.

## Color

Screens read these tokens from the theme. No brush is a gradient. No token keeps `#0A7CFF` or `#3D97FF`. Two surfaces stay on the light hexes even when `ThemeMode` is Dark or System night: the pre-Compose splash layer, and the floating capsule (including the message cards inside it). Everywhere else, Dark uses the inverse table.

### Light (canonical)

| Token | Hex | Use |
| --- | --- | --- |
| Background / paper | `#F7F6F2` | Pages, composer fill, splash, capsule fill |
| Surface | `#FFFFFF` | Cards, assistant panels, sheets, settings tiles, status strip |
| Ink | `#1A1A1A` | Primary text, filled user bubble, primary buttons, icons, mark, composer rule, capsule ring |
| Secondary | `#5C5A56` | Subtitles, hints, tile secondary lines |
| Tertiary | `#6F6C66` | Footnotes and the About version line. 12sp on `#F7F6F2` stays above 4.5:1 |
| Divider | `#E4E1DA` | Hairlines, card borders, unchecked switch track |
| User bubble text | `#FFFFFF` | Text on the ink user block |

Pressed and focused surfaces darken with black at 6% over the surface. They do not introduce a hue.

### Dark (inverse)

Same shapes. Page is ink. Text is paper.

| Token | Hex | Use |
| --- | --- | --- |
| Background | `#1A1A1A` | Pages, composer fill |
| Surface | `#2A2926` | Cards, assistant panels, sheets, tiles, status strip |
| Ink (text and icons) | `#F7F6F2` | Body, enabled icons, primary button fill, mark |
| Secondary | `#B7B4AC` | Subtitles |
| Tertiary | `#9C998F` | Footnotes. 12sp on `#1A1A1A` stays above 4.5:1 |
| Divider | `#3A3834` | Hairlines, card borders, unchecked switch track |
| User bubble fill | `#F7F6F2` | The inverted solid block |
| User bubble text | `#1A1A1A` | Text on that block |

Pressed surfaces lighten with white at 8% over the surface.

The capsule does not use this table. See Floating capsule.

### Status only

Use these for success, needs-attention, and error text, dots, and icon tints. Do not use them for buttons, bubbles, the logo, or the capsule’s idle ring.

| Role | Light text | Light soft ground | Dark text | Dark soft ground |
| --- | --- | --- | --- | --- |
| Success | `#2F6B45` | `#E5EFE8` | `#8FA892` | `#243028` |
| Needs attention | `#8A5A12` | `#F3EBD9` | `#C4A574` | `#3A3428` |
| Error | `#8E3A36` | `#F6E6E4` | `#C98A86` | `#3A2C2C` |

Charts (usage series) use an ink ramp instead of a blue / orange / green series. A series that encodes status uses the status text color.

- Light ramp: `#1A1A1A`, `#5C5A56`, `#8A877F`, `#C8C4BA`
- Dark ramp: `#F7F6F2`, `#B7B4AC`, `#8A877F`, `#5C5A56`

Material mapping: `primary` is the theme ink token. The old accent token is that same ink. The soft accent is the press wash (black at 6% on light, white at 8% on dark).

## Type and spacing

System sans. Chinese follows the OS. Do not bundle a font file. Weights are Regular (400) and Medium (500) only. There is no Light wordmark and no Bold or Black display style. Titles that are Bold today drop to Medium.

Spacing is an 8dp rhythm: 8, 16, 24. Page inset stays 16dp. 4dp is allowed only inside a control (icon optical alignment). 12dp is not a corner radius and not a spacing step.

Corner radius is **16dp** on bubbles, assistant cards, inputs that still have a radius, buttons, tiles, the status strip, and the top of sheets. Message bubbles use one radius on all four corners. No tail. Drawer panel corners are 16dp on the outer corners.

## Settings home

File: `app/src/main/java/com/windy/app/ui/SettingsScreen.kt` (`SettingsContent`).

The page title stays the existing settings title (设置 / Settings). Below it, a full-width status strip, then four labeled sections. The old groups 基本, 隐私与数据, 高级, and the lone 关于 card go away. Subpages are not grids. Only this home is.

### Status strip

Not `StateCard`. Not a circular icon well.

The strip is a surface panel, 16dp corners, 1dp divider border, inside the 16dp page inset. Minimum height 72dp. Padding 16dp. Test tag stays `settings-status`.

Left to right: an 8dp status dot, then a text column (title, then detail), then the fix control. The title is ink, Medium, 16sp. The detail is secondary, Regular, 13sp. The dot and the fix label use the status color. Every shown problem draws the fix control, labeled with `StatusCopy.banner(problem).link`, and the control still calls `onProblem`. The ready state has no fix control. `Problem.FocusMayLeak` stays off this strip and remains on the phone-ops system-version row.

- No problem (other than `FocusMayLeak`): dot is success. Title is `all_ready` (一切就绪). Detail is `settings_all_ready_detail` (模型已配置 · 手机操作可用). No fix control.
- A blocker: dot is error. Title and detail come from `StatusCopy.banner`.
- Any other shown problem: dot is needs-attention. Same banner copy.

`StateCard` itself, still used by `PlansScreen`, loses the filled circle behind its icon and becomes a 16dp surface panel with a solid 18dp icon, no shadow. Plans copy and callbacks stay.

### Tile grid

Each section is a label, then a 2-column grid. Labels are secondary, 13sp Medium, with 8dp between the label and the grid and 24dp between sections. Column gap and row gap are 8dp. A section with no visible tiles is omitted, including its label. A section with one tile, or with an odd last tile, makes that last tile span both columns.

A tile is a surface panel, 16dp corners, 1dp divider border, minimum height 88dp, padding 12dp, no shadow. Contents are start-aligned: a 22dp solid icon in ink, the title in ink Medium 15sp, then an optional secondary line in secondary Regular 13sp (maximum two lines, end ellipsis). The whole tile is the hit target. There is no chevron and no 30dp color block behind the icon. Pressed state is the 6% black wash on light, 8% white wash on dark.

Secondary line rules:

- If the old row had a trailing value, that value is the secondary line. Status tones keep the status text color (phone-ops 可用 / 需要处理 / 不支持, notification summary, sandbox 需要处理).
- If the old row had a subtitle and no trailing value, the subtitle is the secondary line.
- If it had both, the tile shows the trailing value only. The subtitle remains on the subpage.
- The 关于 tile shows `AboutCopy.settingsValue`: the version name, or the existing “available” string in error color when an update is known. No spinner on this tile.

Tapping a tile calls the same callback the old row called. Visibility predicates are unchanged.

### Sections, order, and label mapping

Section titles, simplified Chinese first. The locale table under each title is the string to ship. Existing strings that are not in this mapping keep their current translations.

**模型与连接** — Models & connection / 模型與連線 / Modelos y conexión / Modelos e conexão / Модели и подключение / 모델과 연결 / Model & koneksi / モデルと接続

| Old group | Old label (zh) | New tile (zh) | Other locales (en, zh-Hant, es, pt, ru, ko, in, ja) | Callback | Shown when |
| --- | --- | --- | --- | --- | --- |
| 基本 | 模型 | 模型服务 | Model service, 模型服務, Servicio de modelo, Serviço de modelo, Сервис модели, 모델 서비스, Layanan model, モデルサービス | `onOpenModels` | always |
| 基本 | 网络代理 | 网络代理 | keep current `net_proxy` translations | `onOpenProxy` | `proxy != null` |
| 基本 | Token 用量 | 用量 | Usage, 用量, Uso, Uso, Расход, 사용량, Penggunaan, 使用量 | `onOpenUsage` | `usageTokens != null` |

**本机能力** — On this phone / 本機能力 / En este teléfono / Neste celular / На этом телефоне / 이 휴대전화 / Di ponsel ini / この端末

| Old group | Old label (zh) | New tile (zh) | Other locales | Callback | Shown when |
| --- | --- | --- | --- | --- | --- |
| 基本 | 手机操作 | 手机操作 | keep current `settings_phone_ops` | `onOpenPhoneOps` | always |
| 基本 | 应用访问 | 应用权限 | App permissions, 應用權限, Permisos de apps, Permissões de apps, Разрешения приложений, 앱 권한, Izin aplikasi, アプリの権限 | `onOpenAppAccess` | always |
| 基本 | 干活时 | 工作时 | While working, 工作時, Mientras trabaja, Enquanto trabalha, Во время работы, 작업 중, Saat bekerja, 作業中 | `onOpenDuringWork` | always |
| 基本 | 悬浮胶囊 | 悬浮球 | Floating ball, 懸浮球, Bola flotante, Bola flutuante, Плавающий шар, 플로팅 볼, Bola mengambang, フローティングボール | `onOpenCapsule` | always |
| 基本 | 通知 | 通知 | keep current `notifications_title` | `onOpenNotifications` | always |

**隐私与数据** — keep the current `settings_privacy` translations. Omit the section when both rows are hidden.

| Old label (zh) | New tile (zh) | Callback | Shown when |
| --- | --- | --- | --- |
| 记忆与技能 | 记忆与技能 (keep) | `onOpenMemory` | `onOpenMemory != null` |
| 网站登录 | 网站登录 (keep) | `onOpenWebSites` | `webSitesCount != null` |

**系统** — System / 系統 / Sistema / Sistema / Система / 시스템 / Sistem / システム

| Old group | Old label (zh) | New tile (zh) | Other locales | Callback | Shown when |
| --- | --- | --- | --- | --- | --- |
| 基本 | 语言 | 语言 | keep current `language_title` | `onOpenLanguage` | always |
| 高级 | 文件与计算环境 | 沙箱 | Sandbox, 沙箱, Entorno, Ambiente, Песочница, 샌드박스, Sandbox, サンドボックス | `onOpenSandbox` | `sandbox` is non-null and not `Unsupported` |
| 高级 | 记住的操作路线 | 路线 | Routes, 路線, Rutas, Rotas, Маршруты, 경로, Rute, ルート | `onOpenRoutes` | `routes != null` |
| 高级 | 恢复与修复 | 修复 | Repair, 修復, Reparar, Reparar, Починка, 복구, Perbaikan, 修復 | `onOpenRecovery` | `sdkInt >= Prerequisites.MIN_SDK` |
| 高级 | 连接电脑 | 电脑连接 | Computer link, 電腦連線, Conexión al ordenador, Conexão com o computador, Подключение компьютера, 컴퓨터 연결, Koneksi komputer, パソコン接続 | `onOpenComputerAccess` | `computerAccess != null` |
| 高级 | 开发者选项 | 开发者 | Developer, 開發者, Desarrollador, Desenvolvedor, Разработчик, 개발자, Pengembang, 開発者 | `onOpenDeveloper` | `showDeveloper` |
| own card | 关于 Windy | 关于 | About, 關於, Acerca de, Sobre, О приложении, 정보, Tentang, 情報 | `onOpenAbout` | always |

The language subpage title stays 语言与外观 (`appearance_title`). That page still contains language and `ThemeMode`. The home tile is only 语言.

Subpage titles for the renamed tiles use the new tile string, in every locale. Body copy on 沙箱, 路线, and 修复 keeps the current explanation of files and the compute environment, saved routes, and recovery actions. Only the title shortens. User-visible occurrences of the product name 悬浮胶囊 / 胶囊 on that settings page become 悬浮球 (and the locale name in the table). Mode values stay 关闭 / 有任务时显示 / 一直显示, and `CapsuleMode` stays.

### Solid icons

Settings tiles, settings subpage rows, and drawer nav icons use one filled set. ViewBox `0 0 24 24`, fill only, tinted with ink (or a status color when the row is a status). No 1.7px stroke set on these surfaces. `fillType` is `evenOdd` only where a path below says so; otherwise `nonZero`.

| Glyph | Used for | Path data |
| --- | --- | --- |
| Spark | 模型服务 | `M12 2.5 L14.4 9.6 L21.5 12 L14.4 14.4 L12 21.5 L9.6 14.4 L2.5 12 L9.6 9.6 Z` |
| Link | 网络代理 | `M5.5 8.5 m-2.2 0 a2.2 2.2 0 1 0 4.4 0 a2.2 2.2 0 1 0 -4.4 0 M18.5 15.5 m-2.2 0 a2.2 2.2 0 1 0 4.4 0 a2.2 2.2 0 1 0 -4.4 0 M7.2 9.6 L16.6 14.4 L15.8 16 L6.4 11.2 Z` |
| Bars | 用量 | `M4 18 V11 H8.5 V18 Z M10 18 V6 H14.5 V18 Z M16 18 V9 H20.5 V18 Z` |
| Phone | 手机操作 | evenOdd `M8 2.5 H16 A2 2 0 0 1 18 4.5 V19.5 A2 2 0 0 1 16 21.5 H8 A2 2 0 0 1 6 19.5 V4.5 A2 2 0 0 1 8 2.5 Z M9 6 H15 V15.5 H9 Z` |
| Apps | 应用权限 | `M4 4 H10 V10 H4 Z M14 4 H20 V10 H14 Z M4 14 H10 V20 H4 Z M14 14 H20 V20 H14 Z` |
| Crescent | 工作时 | `M15.5 3.2 A8 8 0 1 0 20.2 14.2 A6 6 0 1 1 15.5 3.2 Z` |
| Disk | 悬浮球 | `M12 3.5 A8.5 8.5 0 1 0 12 20.5 A8.5 8.5 0 1 0 12 3.5 Z` |
| Bell | 通知 | `M12 3 A1.1 1.1 0 0 1 13.1 4.1 V5.1 A6 6 0 0 1 18.2 11 V15.2 L20.2 17.2 H3.8 L5.8 15.2 V11 A6 6 0 0 1 10.9 5.1 V4.1 A1.1 1.1 0 0 1 12 3 Z M10.2 18.2 a1.8 1.8 0 1 0 3.6 0 Z` |
| Heart | 记忆与技能 | `M12 20 C12 20 3.8 14.2 3.8 9.2 A4.2 4.2 0 0 1 12 7.6 A4.2 4.2 0 0 1 20.2 9.2 C20.2 14.2 12 20 12 20 Z` |
| Key | 网站登录 | `M8 5.2 a3.3 3.3 0 0 1 2.6 5.3 L10.2 12.2 H13.4 V14.4 H15.6 V12.2 H17 V10.2 H11.2 A3.3 3.3 0 1 1 8 5.2 Z` |
| Pages | 语言 | `M5.5 4.5 H15.5 A1 1 0 0 1 16.5 5.5 V16.5 H6.5 A1 1 0 0 1 5.5 15.5 Z M8 7 H18 A1 1 0 0 1 19 8 V19 H9 A1 1 0 0 1 8 18 Z` |
| Frame | 沙箱 | evenOdd `M5 4 H19 A1 1 0 0 1 20 5 V19 A1 1 0 0 1 19 20 H5 A1 1 0 0 1 4 19 V5 A1 1 0 0 1 5 4 Z M8 8 H16 V16 H8 Z` |
| Pin | 路线 | evenOdd `M12 2.2 A6.2 6.2 0 0 1 18.2 8.4 C18.2 13.2 12 21.5 12 21.5 S5.8 13.2 5.8 8.4 A6.2 6.2 0 0 1 12 2.2 Z M12 6 A2.3 2.3 0 1 0 12 10.6 A2.3 2.3 0 1 0 12 6 Z` |
| Wrench | 修复 | `M14.8 3.4 a2.6 2.6 0 0 1 3.4 3.6 L16.6 8.6 L19.4 11.4 L17.2 13.6 L14.4 10.8 L11.2 14 L8.2 17.2 A2.4 2.4 0 0 1 4.8 17.2 L4.2 16.6 A2.4 2.4 0 0 1 4.2 13.2 L10.6 6.8 L13.2 4.6 A2.6 2.6 0 0 1 14.8 3.4 Z` |
| Monitor | 电脑连接 | evenOdd `M3.5 5 H20.5 A1 1 0 0 1 21.5 6 V15 A1 1 0 0 1 20.5 16 H3.5 A1 1 0 0 1 2.5 15 V6 A1 1 0 0 1 3.5 5 Z M6 7.2 H18 V13.2 H6 Z M9 17.2 H15 V19.2 H9 Z M11 16 H13 V17.2 H11 Z` |
| Nut | 开发者 | evenOdd `M12 2.8 L20 7.2 V16.8 L12 21.2 L4 16.8 V7.2 Z M12 8 L16.2 10.4 V13.6 L12 16 L7.8 13.6 V10.4 Z` |
| Info | 关于 | evenOdd `M12 2.5 A9.5 9.5 0 1 0 12 21.5 A9.5 9.5 0 1 0 12 2.5 Z M11 10.2 H13 V16.2 H11 Z M11 7 H13 V9 H11 Z` |
| Menu | chat menu, drawer | `M4 6 H20 V8.2 H4 Z M4 11 H20 V13.2 H4 Z M4 16 H20 V18.2 H4 Z` |
| Compose | new chat | evenOdd `M5 3.5 H19 A1.5 1.5 0 0 1 20.5 5 V19 A1.5 1.5 0 0 1 19 20.5 H5 A1.5 1.5 0 0 1 3.5 19 V5 A1.5 1.5 0 0 1 5 3.5 Z M11 7 H13 V11 H17 V13 H13 V17 H11 V13 H7 V11 H11 Z` |
| Check | ready states inside subpages | `M4.5 12.2 L9.2 17 L19.5 6.2 L17.8 4.6 L9.2 13.6 L6.2 10.6 Z` |

Subpage rows keep their order, switches, and navigation. The row is flat on the page background, separated by a 1dp hairline in the divider color, inset to the label. The solid icon sits in the row at 18dp with no tile behind it. Group containers that must read as a panel use surface fill, 16dp corners, and a 1dp divider, with no shadow.

Switches stay 44×26. Light: checked track `#1A1A1A`, thumb `#F7F6F2`; unchecked track `#E4E1DA`, thumb `#5C5A56`. Dark: checked track `#F7F6F2`, thumb `#1A1A1A`; unchecked track `#3A3834`, thumb `#B7B4AC`.

Buttons: 16dp corners, no shadow, no gradient. Heights stay. Primary is a solid fill of the theme ink token with the page color as the label (on light: ink fill, paper label; on dark: paper fill, ink label). Secondary and tonal actions are a 1dp divider border and an ink label. Text actions are an ink label with no fill.

## Main chat

Files: `ChatScreen.kt`, `components/Controls.kt` (`TopBar`), `components/Logo.kt`, `ChatDrawer.kt`.

The page background is paper (ink in the dark theme), edge to edge.

Top bar, left to right: the solid menu glyph (drawer), the airflow mark at 20dp centered, the solid compose glyph (new chat) on the right. Nothing reads `WINDY` or `Windy` in this bar. The existing status subtitle sits centered under the mark, one line, end ellipsis, 12sp. Default color is secondary. Success and needs-attention use the status text color. The old accent tone uses ink. The other-conversations badge stays an 8dp disk in ink. Bar height stays 56dp and grows by the subtitle line when that line is present.

User messages: left-aligned (`Alignment.CenterStart`), max width 80%. Fill is ink on light and paper on dark. Text is `#FFFFFF` on the light ink block and `#1A1A1A` on the dark paper block. 16dp corners, no tail, no stroke. Text padding stays 14dp horizontal and 10dp vertical. Quotes, attachments, page chips, and the steer note stay in the same order and do the same things, and that column is start-aligned. The long-press lift uses the same fill and shape. Shadow is none. Selection on the ink block is white at 35% with white handles.

Assistant replies (draft, finished-before-steer, interrupted, and the final answer): right-aligned (`Alignment.CenterEnd`), max width 80%. Fill is surface. Border is 1dp divider. Text is ink. Interrupted text is secondary, on that same card, with the existing interruption note. 16dp corners, no tail. Text padding stays 14dp horizontal and 12dp vertical. The long-press lift uses the same surface fill and shape. Shadow is none.

The work timeline (spinner, step dots, elapsed time, background note) stays full width on the page, in the same vertical slot. It is not placed inside the 80% card. The spinner track is the divider color and the head is ink. A paused step uses needs-attention. Done dots are secondary. The current dot is ink. There is no blue dot.

Input: the composer is full width, page color, from the left screen edge to the right screen edge. A 2dp ink rule runs along its top edge, also edge to edge. Controls inside keep 16dp horizontal padding. No rounded outline, no glass blur, no floating shadow, and no vertical fade. Attach, stop, and voice-hold stay line icons: 1.5dp stroke, round caps, ink when enabled, secondary when disabled. The quote chip and the attachment tray stay. Send, when it can send, is a 36dp circle filled with ink and a white up-arrow (`M12 6 L18 16 H13.2 V19 H10.8 V16 H6 Z`) on light; on dark the circle is paper and the arrow is ink. When it cannot send, the circle is the divider color and the arrow is secondary.

## Floating capsule

Files: `app/src/main/java/com/windy/app/capsule/CapsuleContent.kt` and the card content beside it.

The overlay still docks, morphs from a circle to a wide pill, and exposes the same actions. In every app theme the capsule uses the light identity: opaque fill `#F7F6F2`, 1dp ring `#1A1A1A`, mark `#1A1A1A`, label `#1A1A1A`, secondary label `#5C5A56`. The collapsed circle shows the airflow mark and no word. Hold-to-talk thickens the ring to 2dp and does not add a hue. Needs-attention tints the ring with `#8A5A12` and keeps the existing badge dot in that same color; the body stays `#F7F6F2`. No blur, no colored glass, no drop shadow.

Message cards inside the expanded capsule follow the chat alignment at capsule scale and use the light tokens, including when the app theme is dark: user text is a left `#1A1A1A` block with `#FFFFFF` text; assistant text is a right `#FFFFFF` card with a 1dp `#E4E1DA` border and `#1A1A1A` text. Both use 16dp corners.

## About, splash, welcome, drawer, other screens

About (`AboutScreen.kt`) is one centered column on the page background: the mark at 72dp in the theme’s mark color, the tagline, the version line, the privacy paragraph. No plate behind the mark. No wordmark. The tagline is secondary, centered, Regular. The version line is tertiary, centered, the existing `about_version` pattern with `versionName` only. There is no Beta chip and no build-hash line. The privacy paragraph is secondary, 16dp inset, no shield icon and no colored ground.

The screen’s content is this, in every locale:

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

The About screen has no list rows and no footer links. These stay absent: 检查更新, 更新记录, 联系作者, 反馈问题, 关注作者, 开源仓库, 使用说明, the license link, and the author line. Their sheets are not opened from this screen. No privacy string contains a Mika update disclaimer. The settings tile and the drawer still open this screen. The startup update prompt (`AppUpdatePrompt`) stays a separate feature; it is not an About row. Its strings must still satisfy the Mika purge.

The page title and the drawer entry use 关于 (the new tile string), not 关于 Windy.

Splash: the window background in both `themes.xml` files is `#F7F6F2` before the first Compose frame. Rename the color resource if the file is edited (`mika_bg` becomes `paper_bg`). `MainActivity` then paints a full-screen paper layer with the ink mark centered at 48dp. The mark fades from 0 to 1 opacity in 400ms, holds 200ms, and the paper layer fades out in 240ms onto whatever the root already shows (welcome on first run, chat otherwise). No new activity, no new route, and the launch intent is unchanged. When animator duration scale is 0, skip the overlay and show the destination immediately.

Welcome uses the mark at 48dp on paper, Medium for the title, no wordmark, the flat list for the feature group, and the ink primary button for the start action. Onboarding steps are unchanged.

Drawer header: the 20dp mark and the existing readiness dot plus status text. Remove the `Windy` title that sits beside the mark today. Nav glyphs are the solid set. Footer still opens settings and About. The update dot on About stays an 8dp error disk. Drawer surface is the page color. Outer corners are 16dp.

Usage, self-check, sheets, dialogs, and the file viewer use the tokens, the 16dp panels, the solid 18dp icons, and the button rules above. Sheets use surface fill and 16dp top corners. They do not keep a private blue accent.

## User-visible Mika purge

A string is user-visible when it can appear in UI copy, a `strings.xml` value in any locale, a `contentDescription`, a notification, a toast, a channel name, About, or the splash. Resource ids, Kotlin comments, log tags, the package name, and unedited backend class names are not user-visible.

No user-visible string contains `mika` in any letter case.

Where the product was called Mika, the visible name is Windy. Three cases are not a blind replace:

| Key | Locale | Locked visible text |
| --- | --- | --- |
| `chat_example_group_summary` | zh | 帮我总结微信群聊，产品体验群今天都聊了些啥 |
| `chat_example_group_summary` | zh-Hant | 幫我總結微信群聊，產品體驗群今天都聊了些啥 |
| `install_no_client` | zh | 缺少内置命令（安装包不完整） |
| `install_no_client` | zh-Hant | 缺少內建指令（安裝包不完整） |
| `install_no_client` | en | The built-in command is missing (incomplete package) |
| `install_no_client` | es | Falta el comando integrado (paquete incompleto) |
| `install_no_client` | pt | O comando integrado não foi encontrado (pacote incompleto) |
| `install_no_client` | ru | Отсутствует встроенная команда (пакет неполный) |
| `install_no_client` | ko | 내장 명령이 없어요 (패키지가 불완전해요) |
| `install_no_client` | ja | 組み込みコマンドがありません（パッケージが不完全です） |
| `install_no_client` | in | Perintah bawaan tidak ada (paket tidak lengkap) |
| `fail_key_unreadable_body` | zh | Windy 读不出配对时用的那把密钥了，需要重新配对一次。重新配对会换一把新的，系统「已配对的设备」里旧的那条可以删掉。 |
| `fail_key_unreadable_body` | zh-Hant | Windy 讀不出配對時用的那把金鑰了，需要重新配對一次。重新配對會換一把新的，系統「已配對的裝置」裡舊的那條可以刪掉。 |
| `fail_key_unreadable_body` | en | Windy can no longer read the key it used for pairing. Pair again once; Windy will make a new key, and the old entry in Paired devices can be removed. |
| `fail_key_unreadable_body` | es | Windy ya no puede leer la clave que usó para vincular. Vincula de nuevo una vez; Windy creará una clave nueva y podrás quitar la entrada antigua de Dispositivos vinculados. |
| `fail_key_unreadable_body` | pt | O Windy não consegue mais ler a chave usada no pareamento. Pareie de novo uma vez; o Windy criará uma chave nova e a entrada antiga em Dispositivos pareados poderá ser removida. |
| `fail_key_unreadable_body` | ru | Windy больше не может прочитать ключ, использованный при сопряжении. Выполните сопряжение ещё раз: Windy создаст новый ключ, а старую запись в списке сопряжённых устройств можно удалить. |
| `fail_key_unreadable_body` | ko | Windy가 페어링에 쓴 키를 더 이상 읽을 수 없어요. 한 번 다시 페어링하면 Windy가 새 키를 만들고, 페어링된 기기 목록의 이전 항목은 삭제해도 돼요. |
| `fail_key_unreadable_body` | ja | Windy がペア設定に使ったキーを読み取れなくなりました。もう一度ペア設定してください。Windy が新しいキーを作ります。「ペア設定したデバイス」にある古い項目は削除してかまいません。 |
| `fail_key_unreadable_body` | in | Windy tidak bisa lagi membaca kunci yang dipakai untuk memasangkan. Pasangkan sekali lagi; Windy akan membuat kunci baru dan entri lama di Perangkat terpasang bisa dihapus. |

`chat_example_group_summary` in en, es, pt, ru, ko, ja, and in already says Windy and stays as it is. The binary name and the pairing record stored by the system are out of scope. Only the displayed sentence changes. Do not write a sentence that says the command or the paired-device entry was renamed.

Every other locale value that still contains `mika` is rewritten so the product name is Windy and the sentence stays grammatical. Korean and any other locale that still calls the product Mika are included. `contentDescription` values follow the same rule. A null description stays null.

## Forbidden

- The Mika launcher illustration, and any use of `windy_launcher_art`.
- A letter, including W, or a cartoon character, as the mark.
- The wordmark `WINDY`, and the word `Windy` placed beside the mark in the chat bar, drawer header, About, splash, or capsule.
- Color gradients, including the composer’s fade, and glass blur.
- Blue accent chrome (`#0A7CFF`, `#3D97FF`) on buttons, bubbles, switches, links, charts, or the capsule.
- Monochrome Signal’s 12dp outline user bubble, left-aligned `WINDY` title, and silver-on-black canonical chrome.
- Mika’s 20dp bubble with a tail, and a circular icon well on the settings status strip.
- Stroke-only `ic_airflow` paths.
- The user-visible substring `mika` in any case.
- About rows for updates, changelog, contact, feedback, follow, repository, guide, license, or author.

## Scope

In scope: color, type, shape, the filled logo, the solid settings icon set, the settings home (names, groups, and layout), chat chrome, capsule chrome, About / splash / welcome / drawer chrome, and the user-visible purge of Mika. Subpage rows and titles restyle as specified. Compose symbols that contain `Mika` are renamed in files this pass edits.

Out of scope:

- Feature changes, navigation-graph destinations, provider and store behavior, and `applicationId`.
- Renaming every backend `Mika*` class that the user does not see.
- Changing which settings rows exist, which callback each one fires, or the visibility predicates listed above.
- Adding About rows, or deleting the startup update prompt.
- Repo marketing images under `docs/media/`.
- An APK or a build in order to accept this document.

## Acceptance

- Light screens use paper `#F7F6F2`, surface `#FFFFFF`, ink `#1A1A1A`, secondary `#5C5A56`, and divider `#E4E1DA`. Dark screens use the inverse table. Neither uses `#0A7CFF` or `#3D97FF`.
- The airflow mark is the only logo in the launcher, the notification icon, the chat bar, the drawer header, the capsule, About, welcome, and splash. The two path strings above match the vector. No wordmark is drawn.
- Settings home is a status strip plus a 2-column tile grid under 模型与连接, 本机能力, 隐私与数据, and 系统, with the labels and visibility in the mapping tables. Every previous entry still opens the same subpage or callback.
- User messages are left-aligned 16dp ink blocks with white text on light. Assistant replies are right-aligned 16dp surface cards with a 1dp divider. The composer is full width with a 2dp ink top rule and a filled-circle send.
- The capsule is paper with an ink ring and the solid mark in both themes. Hold-to-talk is a 2dp ring. Needs-attention tints only the ring and the badge.
- About shows the centered mark, the locked tagline, the version name only, and the locked privacy paragraph. It shows no wordmark, Beta chip, build hash, update row, changelog row, contact row, feedback row, follow row, repository row, guide row, license link, or author line.
- Cold start is paper, the mark fades in, then the existing destination appears. Reduced motion skips the fade.
- A case-insensitive search of user-visible strings finds no `mika`.
- Side by side with Mika and with 1.0.8 Monochrome Signal: the logo, the settings home, the chat bubble alignment and fill, and the light paper field do not match either of those two.
- Sending a message, opening each settings entry, switching theme, and using the capsule do what they do today.
