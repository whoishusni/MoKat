package id.husni.mokat.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val ObsidianBg = Color(0xFF0D0F14)
val ObsidianSurface = Color(0xFF171A21)
val ObsidianSurfaceVariant = Color(0xFF1E222B)
val ObsidianBorder = Color(0xFF262B36)
val CinemaAmber = Color(0xFFF5A623)
val TextPrimary = Color(0xFFF4F5F7)
val TextSecondary = Color(0xFF9BA3B4)
val TextBody = Color(0xFFD1D5DB)
val FavoriteCrimson = Color(0xFFE53935)

private val MoKatColorScheme = darkColorScheme(
    primary = CinemaAmber,
    onPrimary = ObsidianBg,
    primaryContainer = ObsidianSurfaceVariant,
    onPrimaryContainer = TextPrimary,
    secondary = CinemaAmber,
    onSecondary = ObsidianBg,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = ObsidianBorder
)

private val MoKatTypography = Typography(
    titleLarge = TextStyle(
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp,
        color = TextPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 22.sp,
        color = TextBody
    ),
    labelMedium = TextStyle(
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextPrimary
    )
)

/**
 * Cinematic Obsidian Material 3 theme for MoKat.
 */
@Composable
fun MoKatTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MoKatColorScheme,
        typography = MoKatTypography,
        content = content
    )
}
