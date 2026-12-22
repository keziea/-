package com.zhuri.daybyday.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 设计令牌。任何页面都不允许写死颜色 / 字号，只能从这里取。
 * 规格见 docs/03-视觉与交互规范.md
 */
@Immutable
data class ZhuriColors(
    val paper: Color,
    /** 页面底色渐变的上端 / 下端，给暖纸底一点纵深，避免整屏一块死色 */
    val paperTop: Color,
    val paperBottom: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val ink: Color,
    val ink2: Color,
    val ink3: Color,
    val line: Color,
    val accent: Color,
    val accentSoft: Color,
    val accentInk: Color,
    val onInk: Color,
    /** 笔记的专属色：冷灰绿，用来和暖赤陶色的日程在视觉上分开 */
    val note: Color,
    val noteSoft: Color,
    /** 深色主卡的渐变起止（总结页 hero） */
    val heroStart: Color,
    val heroEnd: Color,
    /** 悬浮层的柔和投影颜色 */
    val shadowAmbient: Color,
    val shadowSpot: Color,
    val isDark: Boolean
)

val LightColors = ZhuriColors(
    paper = Color(0xFFF6F2EB),
    paperTop = Color(0xFFFBF8F3),
    paperBottom = Color(0xFFF2EDE4),
    surface = Color(0xFFFFFFFF),
    surfaceAlt = Color(0xFFF0EBE1),
    ink = Color(0xFF1B1714),
    ink2 = Color(0xFF6C635A),
    ink3 = Color(0xFFA1988D),
    line = Color(0xFFE9E1D6),
    accent = Color(0xFFDC5537),
    accentSoft = Color(0xFFFBE8E0),
    accentInk = Color(0xFFAE3D25),
    onInk = Color(0xFFFCF8F2),
    note = Color(0xFF4B6A5E),
    noteSoft = Color(0xFFE7EFEA),
    heroStart = Color(0xFF2B241E),
    heroEnd = Color(0xFF14110E),
    shadowAmbient = Color(0x1F2A1F17),
    shadowSpot = Color(0x382A1F17),
    isDark = false
)

val DarkColors = ZhuriColors(
    paper = Color(0xFF110E0C),
    paperTop = Color(0xFF15120F),
    paperBottom = Color(0xFF0D0B09),
    surface = Color(0xFF1B1815),
    surfaceAlt = Color(0xFF26211D),
    ink = Color(0xFFF4EFE8),
    ink2 = Color(0xFFABA198),
    ink3 = Color(0xFF7A7066),
    line = Color(0xFF2E2823),
    accent = Color(0xFFF3704F),
    accentSoft = Color(0xFF35211A),
    accentInk = Color(0xFFF8A68F),
    onInk = Color(0xFF14110E),
    note = Color(0xFF8FB9AA),
    noteSoft = Color(0xFF1D2824),
    heroStart = Color(0xFF2B241E),
    heroEnd = Color(0xFF1A1613),
    shadowAmbient = Color(0x66000000),
    shadowSpot = Color(0x99000000),
    isDark = true
)

@Immutable
data class ZhuriType(
    val display: TextStyle,
    val displaySerif: TextStyle,
    val dateNum: TextStyle,
    val h1: TextStyle,
    val h2: TextStyle,
    val body: TextStyle,
    val bodySm: TextStyle,
    val reading: TextStyle,
    val label: TextStyle,
    val caption: TextStyle
)

private val Serif = FontFamily.Serif

private val ZhuriTypeDefault = ZhuriType(
    display = TextStyle(
        fontFamily = Serif,
        fontSize = 56.sp,
        lineHeight = 58.sp,
        letterSpacing = (-1).sp,
        fontWeight = FontWeight.Normal
    ),
    displaySerif = TextStyle(
        fontFamily = Serif,
        fontSize = 50.sp,
        lineHeight = 54.sp,
        letterSpacing = (-0.5).sp,
        fontWeight = FontWeight.Normal
    ),
    dateNum = TextStyle(
        fontFamily = Serif,
        fontSize = 25.sp,
        lineHeight = 29.sp,
        letterSpacing = (-0.3).sp,
        fontWeight = FontWeight.Normal
    ),
    // 页面主标题统一用衬线，像纸本刊物的栏目名，和日号 / 统计大数字同一套气质
    h1 = TextStyle(
        fontFamily = Serif,
        fontSize = 29.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = (-0.2).sp
    ),
    h2 = TextStyle(
        fontFamily = Serif,
        fontSize = 21.sp,
        lineHeight = 27.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.sp
    ),
    body = TextStyle(
        fontSize = 16.sp,
        lineHeight = 23.sp,
        fontWeight = FontWeight.Medium
    ),
    bodySm = TextStyle(
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),
    reading = TextStyle(
        fontSize = 15.sp,
        lineHeight = 25.sp
    ),
    label = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 1.6.sp
    ),
    caption = TextStyle(
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp
    )
)

private val LocalZhuriColors = staticCompositionLocalOf { LightColors }

object Zhuri {
    val colors: ZhuriColors
        @Composable
        @ReadOnlyComposable
        get() = LocalZhuriColors.current

    val type: ZhuriType
        get() = ZhuriTypeDefault
}

// 常用间距，统一出口，避免各处散落数字
object Space {
    val xxs = 2.dp
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 20.dp
    val page = 22.dp
    val xxl = 32.dp
}

/** 笔记分类的点色：内置色优先，自定义分类按名称稳定取色，保证同一分类永远同色 */
fun noteTint(category: String): Color {
    val fixed = when (category) {
        "想法" -> Color(0xFFA9764F)
        "生活" -> Color(0xFF6F8A4F)
        "工作" -> Color(0xFF4F6F8B)
        "学习" -> Color(0xFFA85E43)
        "其他" -> Color(0xFF8A7F72)
        else -> null
    }
    if (fixed != null) return fixed
    val palette = listOf(
        Color(0xFF7A6378),
        Color(0xFF4F7D74),
        Color(0xFF9A6B5C),
        Color(0xFF6B7F9A),
        Color(0xFF8C7A4F),
        Color(0xFF7D6A8A)
    )
    val index = ((category.hashCode() % palette.size) + palette.size) % palette.size
    return palette[index]
}

@Composable
fun ZhuriTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors

    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = colors.accent,
            onPrimary = colors.onInk,
            background = colors.paper,
            onBackground = colors.ink,
            surface = colors.surface,
            onSurface = colors.ink,
            surfaceVariant = colors.surfaceAlt,
            onSurfaceVariant = colors.ink2,
            outline = colors.line,
            outlineVariant = colors.line,
            error = colors.accent,
            onError = colors.onInk,
            scrim = Color(0xCC000000)
        )
    } else {
        lightColorScheme(
            primary = colors.accent,
            onPrimary = colors.onInk,
            background = colors.paper,
            onBackground = colors.ink,
            surface = colors.surface,
            onSurface = colors.ink,
            surfaceVariant = colors.surfaceAlt,
            onSurfaceVariant = colors.ink2,
            outline = colors.line,
            outlineVariant = colors.line,
            error = colors.accent,
            onError = colors.onInk,
            scrim = Color(0x66000000)
        )
    }

    CompositionLocalProvider(LocalZhuriColors provides colors) {
        MaterialTheme(
            colorScheme = scheme,
            typography = Typography(),
            content = content
        )
    }
}