package com.windy.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * 界面用到的全部颜色。页面一律从 [MikaTheme.colors] 取,不写死色值。
 * 实色只用在强调(主按钮、选中、开关、用户消息描边)和状态(成功、需要你、出错);图标块一律中性。
 */
@Immutable
class MikaColors(
    /** 页面背景。 */
    val bg: Color,
    /** 卡片、分组。 */
    val surface: Color,
    /** 浅填充:次按钮、分段控件底、代码块底。 */
    val fill: Color,
    /** 文字三级:正文、次要、辅助。 */
    val ink: Color,
    val ink2: Color,
    val ink3: Color,
    /** 分隔线。 */
    val hair: Color,
    /** 卡片描边。 */
    val edge: Color,
    val accent: Color,
    val accentSoft: Color,
    /** 强调色上的文字和图标。 */
    val onAccent: Color,
    val ok: Color,
    val okSoft: Color,
    /** 「需要你」:[warn] 用于文字,[warnSolid] 用于圆点、描边。 */
    val warn: Color,
    val warnSolid: Color,
    val warnSoft: Color,
    val bad: Color,
    val badSoft: Color,
    /** 图标块的底。 */
    val neutralSoft: Color,
    /** 助手回答的面板。 */
    val answer: Color,
    /** 灰色胶囊、关着的开关。 */
    val greySoft: Color,
    /** 悬浮条的底和描边。 */
    val glass: Color,
    val glassEdge: Color,
    /** 卡片阴影;单色界面里为透明。 */
    val cardShadow: Color,
    /** 悬浮元素的阴影。 */
    val floatShadow: Color,
    /** 开关打开时的圆钮。 */
    val thumb: Color,
    /** 气流标志。 */
    val mark: Color,
    /** 用户消息描边。 */
    val bubbleStroke: Color,
    /** 开关关闭时的圆钮。 */
    val thumbOff: Color,
    /**
     * 图表里分类的颜色(例如每家服务商一种),按固定的先后取;超出的归到 [seriesOther]。
     * 只给图形上色,文字一律用 ink 三级。
     */
    val series: List<Color>,
    val seriesOther: Color,
    /** 图表的网格线。 */
    val grid: Color,
    val isDark: Boolean,
)

private val PressWashLight = Color.Black.copy(alpha = 0.06f)
private val PressWashDark = Color.White.copy(alpha = 0.08f)

val LightColors = MikaColors(
    bg = Color(0xFFF4F5F7),
    surface = Color(0xFFFFFFFF),
    fill = PressWashLight,
    ink = Color(0xFF0A0B0D),
    ink2 = Color(0xFF5C616A),
    ink3 = Color(0xFF6E747C),
    hair = Color(0xFFD5D8DE),
    edge = Color(0xFFD5D8DE),
    accent = Color(0xFF0A0B0D),
    accentSoft = PressWashLight,
    onAccent = Color(0xFFF4F5F7),
    ok = Color(0xFF2F6B45),
    okSoft = Color(0xFFE5EFE8),
    warn = Color(0xFF8A5A12),
    warnSolid = Color(0xFF8A5A12),
    warnSoft = Color(0xFFF3EBD9),
    bad = Color(0xFF8E3A36),
    badSoft = Color(0xFFF6E6E4),
    neutralSoft = Color.Transparent,
    answer = Color(0xFFE6E8EC),
    greySoft = Color(0xFFD5D8DE),
    glass = Color(0xFFF4F5F7),
    glassEdge = Color(0xFFD5D8DE),
    cardShadow = Color.Transparent,
    floatShadow = Color.Transparent,
    thumb = Color(0xFFF4F5F7),
    mark = Color(0xFF3A3F48),
    bubbleStroke = Color(0xFF0A0B0D),
    thumbOff = Color(0xFF5C616A),
    series = listOf(Color(0xFF0A0B0D), Color(0xFF5C616A), Color(0xFF6E747C), Color(0xFFD5D8DE)),
    seriesOther = Color(0xFFD5D8DE),
    grid = Color(0xFFD5D8DE),
    isDark = false,
)

val DarkColors = MikaColors(
    bg = Color(0xFF0A0B0D),
    surface = Color(0xFF12141A),
    fill = PressWashDark,
    ink = Color(0xFFF4F5F7),
    ink2 = Color(0xFF9AA0A8),
    ink3 = Color(0xFF7D838C),
    hair = Color(0xFF2A2E36),
    edge = Color(0xFF2A2E36),
    accent = Color(0xFFF4F5F7),
    accentSoft = PressWashDark,
    onAccent = Color(0xFF0A0B0D),
    ok = Color(0xFF8FA892),
    okSoft = Color(0xFF2F3A32),
    warn = Color(0xFFC4A574),
    warnSolid = Color(0xFFC4A574),
    warnSoft = Color(0xFF3A3428),
    bad = Color(0xFFC98A86),
    badSoft = Color(0xFF3A2C2C),
    neutralSoft = Color.Transparent,
    answer = Color(0xFF12141A),
    greySoft = Color(0xFF2A2E36),
    glass = Color(0xFF0A0B0D),
    glassEdge = Color(0xFF2A2E36),
    cardShadow = Color.Transparent,
    floatShadow = Color.Transparent,
    thumb = Color(0xFF0A0B0D),
    mark = Color(0xFFC5CAD1),
    bubbleStroke = Color(0xFFE8EAED),
    thumbOff = Color(0xFF9AA0A8),
    series = listOf(Color(0xFFF4F5F7), Color(0xFF9AA0A8), Color(0xFF7D838C), Color(0xFF5C6168)),
    seriesOther = Color(0xFF5C6168),
    grid = Color(0xFF2A2E36),
    isDark = true,
)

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

/** 没有包在 [MikaTheme] 里时(比如界面测试)按浅色。 */
val LocalMikaColors = staticCompositionLocalOf { LightColors }
