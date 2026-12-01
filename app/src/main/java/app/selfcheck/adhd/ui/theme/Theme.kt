package app.selfcheck.adhd.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Tokens from design-system.md (Hallmark "Refract", adapted for Android). */
@Immutable
data class AppColors(
    val paper: Color,
    val paper2: Color,
    val surface: Color,
    val ink: Color,
    val ink2: Color,
    val muted: Color,
    val rule: Color,
    val accent: Color,
    val accentHi: Color,
    val onAccent: Color,
    val accentSoft: Color,
    val shade: Color,
    val support: Color,
    val supportSoft: Color,
    /** Low, Borderline, Mild, Moderate, Marked: one hue, light to deep. */
    val levels: List<Color>,
)

val LightColors = AppColors(
    paper = Color(0xFFFAF9F5), paper2 = Color(0xFFF3F1EC), surface = Color(0xFFFFFFFF),
    ink = Color(0xFF16283A), ink2 = Color(0xFF2F4255), muted = Color(0xFF566878),
    rule = Color(0xFFDADFE3), accent = Color(0xFF16699A), accentHi = Color(0xFF0E5A87),
    onAccent = Color(0xFFFFFFFF), accentSoft = Color(0xFFE0EEF3), shade = Color(0xFFB4DCE4),
    support = Color(0xFF2E5D4F), supportSoft = Color(0xFFE3F0EA),
    levels = listOf(Color(0xFFD5ECF1), Color(0xFFB4DCE4), Color(0xFF5E9FC2), Color(0xFF16699A), Color(0xFF0E5A87)),
)

val DarkColors = AppColors(
    paper = Color(0xFF0F1A24), paper2 = Color(0xFF152230), surface = Color(0xFF1A2938),
    ink = Color(0xFFE8EEF2), ink2 = Color(0xFFC6D2DB), muted = Color(0xFF93A4B3),
    rule = Color(0xFF2A3B4B), accent = Color(0xFF7DBBE3), accentHi = Color(0xFFA3D0EE),
    onAccent = Color(0xFF0B1620), accentSoft = Color(0xFF1D3A4E), shade = Color(0xFF2C5A70),
    support = Color(0xFF9FD3C1), supportSoft = Color(0xFF16342C),
    levels = listOf(Color(0xFF24485C), Color(0xFF2C5A70), Color(0xFF5E9FC2), Color(0xFF7DBBE3), Color(0xFFCFE6F5)),
)

val LocalAppColors = staticCompositionLocalOf { LightColors }

object Space {
    val xs = 4.dp; val sm = 8.dp; val md = 12.dp; val lg = 16.dp; val xl = 24.dp; val xxl = 32.dp; val xxxl = 48.dp
    val gutter = 20.dp
    val maxWidth = 560.dp
    val target = 56.dp
}

object Radius {
    val card = 22.dp
    val inner = 14.dp
}

private val Sans = FontFamily.SansSerif

val AppTypography = Typography(
    displaySmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Light, fontSize = 34.sp, lineHeight = 40.sp, letterSpacing = (-0.5).sp),
    headlineSmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 26.sp, lineHeight = 32.sp, letterSpacing = (-0.3).sp),
    titleMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 20.sp, lineHeight = 26.sp),
    bodyLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 17.sp, lineHeight = 26.sp),
    labelLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
)

@Composable
fun SelfCheckTheme(dark: Boolean, content: @Composable () -> Unit) {
    val c = if (dark) DarkColors else LightColors
    val scheme = if (dark) {
        darkColorScheme(
            primary = c.accent, onPrimary = c.onAccent, primaryContainer = c.accentSoft, onPrimaryContainer = c.ink,
            background = c.paper, onBackground = c.ink, surface = c.surface, onSurface = c.ink,
            surfaceVariant = c.paper2, onSurfaceVariant = c.ink2, outline = c.rule, outlineVariant = c.rule,
        )
    } else {
        lightColorScheme(
            primary = c.accent, onPrimary = c.onAccent, primaryContainer = c.accentSoft, onPrimaryContainer = c.ink,
            background = c.paper, onBackground = c.ink, surface = c.surface, onSurface = c.ink,
            surfaceVariant = c.paper2, onSurfaceVariant = c.ink2, outline = c.rule, outlineVariant = c.rule,
        )
    }
    androidx.compose.runtime.CompositionLocalProvider(LocalAppColors provides c) {
        MaterialTheme(colorScheme = scheme, typography = AppTypography, content = content)
    }
}

val appColors: AppColors
    @Composable get() = LocalAppColors.current
