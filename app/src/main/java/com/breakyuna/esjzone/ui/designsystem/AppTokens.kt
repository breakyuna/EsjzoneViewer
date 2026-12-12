package com.breakyuna.esjzone.ui.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.breakyuna.esjzone.AppPalette

/** Product geometry. Feature code must use these tokens instead of inventing local constants. */
object AppSpacing {
    val zero = 0.dp
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
    val xxxl = 48.dp
}

/** Layout dimensions shared by feature shells and reusable components. */
object AppLayout {
    val pageHorizontal = AppSpacing.lg
    val pageVertical = AppSpacing.lg
    val section = AppSpacing.xxl
    val item = AppSpacing.md
    val hairline = 0.5.dp
    val divider = 1.dp
    val contentMaxWidth = 960.dp
    val wideContentMaxWidth = 1280.dp
    val wideReaderMaxWidth = 840.dp
    val settingsNavigationWidth = 240.dp
    val compactCardWidth = 148.dp
    val compactCardHeight = 196.dp
    /** Fixed home-rail tile geometry: the cover itself is a strict 2:3 portrait. */
    val homeTileWidth = 108.dp
    val homeTileCoverHeight = 162.dp
    val listCoverWidth = 88.dp
    val listCoverHeight = 120.dp
    val featureCoverWidth = 104.dp
    val featureCoverHeight = 140.dp
}

object AppShapes {
    val none = RoundedCornerShape(0.dp)
    val compact = RoundedCornerShape(12.dp)
    /** Novel covers in grids, rails and list rows. */
    val cover = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 10.dp, bottomEnd = 10.dp)
    val standard = RoundedCornerShape(20.dp)
    val prominent = RoundedCornerShape(28.dp)
    val pill = RoundedCornerShape(50)
}

object AppTypography {
    private val display = FontFamily.Serif
    private val body = FontFamily.SansSerif

    val displayLarge = TextStyle(
        fontFamily = display,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        fontWeight = FontWeight.Bold
    )
    val displayMedium = TextStyle(
        fontFamily = display,
        fontSize = 30.sp,
        lineHeight = 38.sp,
        fontWeight = FontWeight.Bold
    )
    val headlineSmall = TextStyle(
        fontFamily = display,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.Bold
    )
    val titleLarge = TextStyle(
        fontFamily = display,
        fontSize = 22.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.Bold
    )
    val titleMedium = TextStyle(
        fontFamily = body,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Bold
    )
    val titleSmall = TextStyle(
        fontFamily = body,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold
    )
    val bodyLarge = TextStyle(fontFamily = body, fontSize = 16.sp, lineHeight = 24.sp)
    val bodyMedium = TextStyle(fontFamily = body, fontSize = 14.sp, lineHeight = 20.sp)
    val bodySmall = TextStyle(fontFamily = body, fontSize = 12.sp, lineHeight = 16.sp)
    val labelLarge = TextStyle(
        fontFamily = body,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Medium
    )
    val labelMedium = TextStyle(
        fontFamily = body,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium
    )
    val labelSmall = TextStyle(
        fontFamily = body,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium
    )
}

object AppElevation {
    val flat = 0.dp
    val raised = 1.dp
    val floating = 4.dp
    /** Soft cover shadow; nearly invisible on dark surfaces by design. */
    val cover = 3.dp
}

object AppTouchTarget {
    val minimum = 48.dp
}

/**
 * Semantic colors for states that are not represented by a single Material role.
 * They intentionally derive from the active Material color scheme so
 * light and dark mode remain coherent.
 */

@Immutable
data class AppStateColors(
    val content: Color,
    val contentMuted: Color,
    val contentDisabled: Color,
    val container: Color,
    val containerRaised: Color,
    val containerAccent: Color,
    val danger: Color
)

@Composable
fun appStateColors(): AppStateColors {
    val colorScheme = MaterialTheme.colorScheme
    return remember(colorScheme) {
        AppStateColors(
            content = colorScheme.onBackground,
            contentMuted = colorScheme.onSurfaceVariant,
            contentDisabled = colorScheme.onSurface.copy(alpha = 0.38f),
            container = colorScheme.surfaceContainerLow,
            containerRaised = colorScheme.surface,
            containerAccent = colorScheme.primaryContainer,
            danger = colorScheme.error
        )
    }
}

/** Stable colors for content cards, tags, and separators. */
@Immutable
data class AppSurfaceColors(
    val card: Color,
    val cardRaised: Color,
    val subtle: Color,
    val divider: Color,
    val scrim: Color
)

@Composable
fun appSurfaceColors(): AppSurfaceColors {
    val colorScheme = MaterialTheme.colorScheme
    return remember(colorScheme) {
        AppSurfaceColors(
            card = colorScheme.surface,
            cardRaised = colorScheme.surfaceContainerLow,
            subtle = colorScheme.surfaceContainerLow,
            divider = colorScheme.outlineVariant,
            scrim = colorScheme.scrim
        )
    }
}

/** Theme-derived accents for states that Material roles do not name directly. */
@Immutable
data class AppSemanticColors(
    val heat: Color,
    val onHeat: Color,
    val success: Color,
    val favorite: Color,
    val onFavorite: Color,
    val chart: Color,
    val chartMuted: Color,
    /** Dark scrim drawn over cover backdrops so white text stays legible. */
    val heroScrim: Color
)

internal fun buildSemanticColors(
    scheme: ColorScheme,
    palette: AppPalette,
    darkTheme: Boolean
): AppSemanticColors = if (palette == AppPalette.MONOCHROME) {
    AppSemanticColors(
        heat = Color(0xFFA21917),
        onHeat = Color.White,
        success = if (darkTheme) Color(0xFF4ADE80) else Color(0xFF22C55E),
        favorite = scheme.primary,
        onFavorite = scheme.onPrimary,
        chart = if (darkTheme) Color(0xFF82B1FF) else Color(0xFF2563EB),
        chartMuted = if (darkTheme) Color(0xFF38BDF8) else Color(0xFF7DD3FC),
        heroScrim = Color.Black
    )
} else {
    AppSemanticColors(
        heat = scheme.tertiary,
        onHeat = scheme.onTertiary,
        success = if (darkTheme) Color(0xFF6DD58C) else Color(0xFF1E8E4F),
        favorite = scheme.tertiaryContainer,
        onFavorite = scheme.onTertiaryContainer,
        chart = scheme.primary,
        chartMuted = scheme.primary.copy(alpha = 0.45f),
        heroScrim = Color.Black
    )
}

internal val LocalAppSemanticColors = staticCompositionLocalOf {
    buildSemanticColors(lightColorScheme(), AppPalette.default, darkTheme = false)
}

@Composable
@ReadOnlyComposable
fun appSemanticColors(): AppSemanticColors = LocalAppSemanticColors.current

/** R18 is the only content marker which intentionally keeps a red semantic accent. */
@Immutable
data class AppAdultColors(
    val content: Color,
    val container: Color,
    val outline: Color
)

private val DefaultAdultColors = AppAdultColors(
    content = Color.White,
    container = Color(0xFFBC302B),
    outline = Color(0xFFBC302B)
)

@Composable
fun appAdultColors(): AppAdultColors = DefaultAdultColors

/** Stable identifiers for lazy content. Use with `key` and `contentType`. */
object AppContentType {
    const val novel = "novel"
    const val novelCompact = "novel_compact"
    const val chapter = "chapter"
    const val chapterGroup = "chapter_group"
    const val comment = "comment"
    const val download = "download"
    const val history = "history"
    const val bookshelf = "bookshelf"
    const val loading = "loading"
    const val empty = "empty"
    const val error = "error"
    const val offline = "offline"
}
