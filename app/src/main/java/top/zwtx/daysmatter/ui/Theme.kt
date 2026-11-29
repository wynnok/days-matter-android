package top.zwtx.daysmatter.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Design tokens for Days Matter.
 *
 * Every colour, type size, radius and motion curve in the app comes from this file.
 * Screens read [AppTheme.colors], [AppType] and [AppMetric] — never literal values.
 */

@Immutable
data class AppPalette(
  val isDark: Boolean,
  val canvas: Color,
  val surface: Color,
  val surfaceRaised: Color,
  val fill: Color,
  val fillStrong: Color,
  val overviewSurface: Color,
  val avatarBackgroundStart: Color,
  val avatarBackgroundEnd: Color,
  val avatarHead: Color,
  val avatarShoulders: Color,
  val label: Color,
  val labelSecondary: Color,
  val labelTertiary: Color,
  val separator: Color,
  val accent: Color,
  val onAccent: Color,
  val accentSoft: Color,
  val danger: Color,
  val onDanger: Color,
  val heroSurface: Color,
  val heroSurfaceTop: Color,
  val heroLabel: Color,
  val heroLabelSecondary: Color,
  val heroSeparator: Color,
  val glass: Color,
  val headerGlass: Color,
  val glassEdge: Color,
  val glassHighlight: Color,
  val glassShadow: Color,
  val glassSelection: Color,
  val glassSelectedLabel: Color,
  val scrim: Color,
  val tintOrange: Color,
  val tintGreen: Color,
  val tintBlue: Color,
  val tintIndigo: Color,
  val tintPurple: Color,
  val tintTeal: Color,
  val tintGray: Color,
  val categoryFallback: Color
)

val LightPalette = AppPalette(
  isDark = false,
  canvas = Color(0xFFF2F2F7),
  surface = Color(0xFFFFFFFF),
  surfaceRaised = Color(0xFFFFFFFF),
  fill = Color(0xFFEDEDF2),
  fillStrong = Color(0xFFE2E2E8),
  overviewSurface = Color(0xFFEDEDF2),
  avatarBackgroundStart = Color(0xFFE8EFF8),
  avatarBackgroundEnd = Color(0xFFDAE5F2),
  avatarHead = Color(0xFF7089A8),
  avatarShoulders = Color(0xFF89A0BB),
  label = Color(0xFF1D1D1F),
  labelSecondary = Color(0xFF6B6B70),
  labelTertiary = Color(0xFF6E6E73),
  separator = Color(0xFFE3E3E8),
  accent = Color(0xFF0066D6),
  onAccent = Color(0xFFFFFFFF),
  accentSoft = Color(0xFFE8F0FD),
  danger = Color(0xFFD70015),
  onDanger = Color(0xFFFFFFFF),
  heroSurface = Color(0xFF16161A),
  heroSurfaceTop = Color(0xFF24242B),
  heroLabel = Color(0xFFF7F7F9),
  heroLabelSecondary = Color(0xFFA8A8B0),
  heroSeparator = Color(0x1FFFFFFF),
  glass = Color(0x24F7F7FA),
  headerGlass = Color(0xFFF2F2F7),
  glassEdge = Color(0x26000000),
  glassHighlight = Color(0xFFFFFFFF),
  glassShadow = Color(0xFF000000),
  glassSelection = Color(0x52FFFFFF),
  glassSelectedLabel = Color(0xFF0066D6),
  scrim = Color(0xFF000000),
  tintOrange = Color(0xFFFF9500),
  tintGreen = Color(0xFF34C759),
  tintBlue = Color(0xFF007AFF),
  tintIndigo = Color(0xFF5856D6),
  tintPurple = Color(0xFFAF52DE),
  tintTeal = Color(0xFF00A3A3),
  tintGray = Color(0xFF8E8E93),
  categoryFallback = Color(0xFF6366F1)
)

val DarkPalette = AppPalette(
  isDark = true,
  canvas = Color(0xFF000000),
  surface = Color(0xFF1C1C1E),
  surfaceRaised = Color(0xFF242426),
  fill = Color(0xFF2C2C2E),
  fillStrong = Color(0xFF3A3A3C),
  overviewSurface = Color(0xFF151517),
  avatarBackgroundStart = Color(0xFF283950),
  avatarBackgroundEnd = Color(0xFF354C6A),
  avatarHead = Color(0xFFBDCFE4),
  avatarShoulders = Color(0xFF94ABC8),
  label = Color(0xFFF5F5F7),
  labelSecondary = Color(0xFFA1A1A6),
  labelTertiary = Color(0xFF8E8E93),
  separator = Color(0xFF2E2E31),
  accent = Color(0xFF0A84FF),
  onAccent = Color(0xFFFFFFFF),
  accentSoft = Color(0xFF13293F),
  danger = Color(0xFFFF453A),
  onDanger = Color(0xFF1A0000),
  heroSurface = Color(0xFF1A1A1C),
  heroSurfaceTop = Color(0xFF26262A),
  heroLabel = Color(0xFFF5F5F7),
  heroLabelSecondary = Color(0xFFA1A1A6),
  heroSeparator = Color(0x1FFFFFFF),
  glass = Color(0x30101012),
  headerGlass = Color(0xFF000000),
  glassEdge = Color(0x33FFFFFF),
  glassHighlight = Color(0xFFFFFFFF),
  glassShadow = Color(0xFF000000),
  glassSelection = Color(0x24FFFFFF),
  glassSelectedLabel = Color(0xFF8AC5FF),
  scrim = Color(0xFF000000),
  tintOrange = Color(0xFFFF9F0A),
  tintGreen = Color(0xFF30D158),
  tintBlue = Color(0xFF0A84FF),
  tintIndigo = Color(0xFF5E5CE6),
  tintPurple = Color(0xFFBF5AF2),
  tintTeal = Color(0xFF2AB7B7),
  tintGray = Color(0xFF8E8E93),
  categoryFallback = Color(0xFF6E6EF7)
)

val LocalPalette = staticCompositionLocalOf { LightPalette }

object AppTheme {
  val colors: AppPalette
    @Composable @ReadOnlyComposable get() = LocalPalette.current
}

/** System-face type scale, tuned to Apple's optical sizes and tracking. */
object AppType {
  val largeTitle = TextStyle(fontSize = 34.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.7).sp)
  val title1 = TextStyle(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp)
  val title2 = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.35).sp)
  val title3 = TextStyle(fontSize = 20.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.25).sp)
  val headline = TextStyle(fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp)
  val body = TextStyle(fontSize = 17.sp, lineHeight = 24.sp, fontWeight = FontWeight.Normal, letterSpacing = (-0.1).sp)
  val callout = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Normal, letterSpacing = (-0.05).sp)
  val subheadline = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal)
  val footnote = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal)
  val footnoteStrong = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold)
  val caption = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Normal)
  val captionStrong = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold)
  val numeral = TextStyle(
    fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold,
    fontFeatureSettings = "tnum", letterSpacing = (-0.2).sp
  )
  val numeralHero = TextStyle(
    fontSize = 72.sp, lineHeight = 74.sp, fontWeight = FontWeight.SemiBold,
    fontFeatureSettings = "tnum", letterSpacing = (-3.2).sp
  )
  val numeralSmall = TextStyle(
    fontSize = 20.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold,
    fontFeatureSettings = "tnum", letterSpacing = (-0.4).sp
  )
  val tabLabel = TextStyle(fontSize = 12.sp, lineHeight = 15.sp, fontWeight = FontWeight.Medium)
  val numeralDisplay = TextStyle(
    fontSize = 40.sp, lineHeight = 44.sp, fontWeight = FontWeight.SemiBold,
    fontFeatureSettings = "tnum", letterSpacing = (-1.4).sp
  )
}

/** Layout rhythm. One gutter, one radius per nesting level, one control height. */
object AppMetric {
  val gutter = 20.dp
  val tightGutter = 16.dp
  val rowHeight = 56.dp
  val rowVertical = 12.dp
  val controlHeight = 52.dp
  val fieldHeight = 56.dp
  val itemGap = 10.dp
  val sectionGap = 28.dp
  val groupGap = 22.dp
  val heroRadius = 28.dp
  val cardRadius = 20.dp
  val tileRadius = 12.dp
  val controlRadius = 14.dp
  val hairline = 0.6.dp
  val tabBarHeight = 66.dp
  val tabBarInset = 6.dp
  val tabIconSize = 24.dp
  val tabAddWidth = 60.dp
  val tabAddHeight = 44.dp
  val glassBlurRadius = 12.dp
  val tabBarGap = 12.dp
  val headerCollapsed = 52.dp
  val chipHeight = 34.dp
}

object Motion {
  /** Press feedback: fast in, softly settled. */
  val press = spring<Float>(dampingRatio = 0.62f, stiffness = 900f)
  /** Selection and layout changes. */
  val settle = spring<Float>(dampingRatio = 0.84f, stiffness = 340f)
  /** Larger surface movement. */
  val gentle = spring<Float>(dampingRatio = 0.9f, stiffness = 220f)
  const val quick = 140
  const val fade = 200
  const val page = 320
  const val stagger = 28
  val settleDp = spring<Dp>(dampingRatio = 0.84f, stiffness = 340f)
  val gentleDp = spring<Dp>(dampingRatio = 0.9f, stiffness = 220f)
}

private val appShapes = Shapes(
  extraSmall = RoundedCornerShape(8.dp),
  small = RoundedCornerShape(12.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(20.dp),
  extraLarge = RoundedCornerShape(28.dp)
)

private val appTypography = Typography(
  headlineLarge = AppType.title1,
  headlineMedium = AppType.title2,
  headlineSmall = AppType.title3,
  titleLarge = AppType.title2,
  titleMedium = AppType.headline,
  titleSmall = AppType.subheadline.copy(fontWeight = FontWeight.SemiBold),
  bodyLarge = AppType.body,
  bodyMedium = AppType.callout,
  bodySmall = AppType.footnote,
  labelLarge = AppType.subheadline.copy(fontWeight = FontWeight.Medium),
  labelMedium = AppType.footnote.copy(fontWeight = FontWeight.Medium),
  labelSmall = AppType.caption.copy(fontWeight = FontWeight.Medium)
)

@Composable
fun DaysMatterTheme(dark: Boolean, content: @Composable () -> Unit) {
  val palette = if (dark) DarkPalette else LightPalette
  val scheme = if (dark) {
    darkColorScheme(
      primary = palette.accent,
      onPrimary = palette.onAccent,
      primaryContainer = palette.accentSoft,
      onPrimaryContainer = palette.accent,
      secondary = palette.accent,
      onSecondary = palette.onAccent,
      background = palette.canvas,
      onBackground = palette.label,
      surface = palette.surface,
      onSurface = palette.label,
      surfaceVariant = palette.fill,
      onSurfaceVariant = palette.labelSecondary,
      outline = palette.labelTertiary,
      outlineVariant = palette.separator,
      error = palette.danger,
      onError = palette.onDanger,
      scrim = palette.scrim
    )
  } else {
    lightColorScheme(
      primary = palette.accent,
      onPrimary = palette.onAccent,
      primaryContainer = palette.accentSoft,
      onPrimaryContainer = palette.accent,
      secondary = palette.accent,
      onSecondary = palette.onAccent,
      background = palette.canvas,
      onBackground = palette.label,
      surface = palette.surface,
      onSurface = palette.label,
      surfaceVariant = palette.fill,
      onSurfaceVariant = palette.labelSecondary,
      outline = palette.labelTertiary,
      outlineVariant = palette.separator,
      error = palette.danger,
      onError = palette.onDanger,
      scrim = palette.scrim
    )
  }
  CompositionLocalProvider(LocalPalette provides palette) {
    MaterialTheme(
      colorScheme = scheme,
      shapes = appShapes,
      typography = appTypography
    ) {
      CompositionLocalProvider(LocalContentColor provides palette.label) { content() }
    }
  }
}

