package com.tamilbible.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

enum class AppThemeMode(val displayName: String) {
    LIGHT("Classic Light"),
    DARK("Night Dark"),
    SEPIA("Warm Sepia"),
    OCEAN_BLUE("Ocean Blue"),
    FOREST_GREEN("Forest Green"),
    ROYAL_PURPLE("Royal Purple"),
    WARM_ROSE("Warm Rose"),
}

private val LightColors = lightColorScheme(
    primary = Color(0xFF5D4037),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF8D6E63),
    background = Color(0xFFFAF9F6),
    surface = Color(0xFFFFFFFF),
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFD7CCC8),
    onPrimary = Color(0xFF2B1B17),
    secondary = Color(0xFFBCAAA4),
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    onBackground = Color(0xFFECECEC),
    onSurface = Color(0xFFECECEC),
)

private val SepiaColors = lightColorScheme(
    primary = Color(0xFF6D4C41),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF8D6E63),
    background = Color(0xFFF4ECD8),
    surface = Color(0xFFFBF5E6),
    onBackground = Color(0xFF3E2723),
    onSurface = Color(0xFF3E2723),
)

private val OceanBlueColors = lightColorScheme(
    primary = Color(0xFF1565C0),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF0288D1),
    primaryContainer = Color(0xFFD1E4FF),
    onPrimaryContainer = Color(0xFF001D36),
    background = Color(0xFFF3F8FF),
    surface = Color(0xFFFFFFFF),
    onBackground = Color(0xFF0D1B2A),
    onSurface = Color(0xFF0D1B2A),
)

private val ForestGreenColors = lightColorScheme(
    primary = Color(0xFF2E7D32),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF558B2F),
    primaryContainer = Color(0xFFC8E6C9),
    onPrimaryContainer = Color(0xFF0A2E0D),
    background = Color(0xFFF4F9F4),
    surface = Color(0xFFFFFFFF),
    onBackground = Color(0xFF142416),
    onSurface = Color(0xFF142416),
)

private val RoyalPurpleColors = lightColorScheme(
    primary = Color(0xFF6A1B9A),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF8E24AA),
    primaryContainer = Color(0xFFF3D6FF),
    onPrimaryContainer = Color(0xFF2B0047),
    background = Color(0xFFFAF5FF),
    surface = Color(0xFFFFFFFF),
    onBackground = Color(0xFF211329),
    onSurface = Color(0xFF211329),
)

private val WarmRoseColors = lightColorScheme(
    primary = Color(0xFFAD1457),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFFD81B60),
    primaryContainer = Color(0xFFFFD9E2),
    onPrimaryContainer = Color(0xFF3E001D),
    background = Color(0xFFFFF6F8),
    surface = Color(0xFFFFFFFF),
    onBackground = Color(0xFF2B121C),
    onSurface = Color(0xFF2B121C),
)

/**
 * Generous line heights prevent clipping of Tamil vowel signs and combining marks.
 */
val TamilBibleTypography = Typography(
    headlineSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 34.sp,
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 29.sp,
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 25.sp,
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 18.sp,
    ),
)

@Composable
fun TamilBibleTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    content: @Composable () -> Unit,
) {
    val colorScheme = when (themeMode) {
        AppThemeMode.LIGHT -> LightColors
        AppThemeMode.DARK -> DarkColors
        AppThemeMode.SEPIA -> SepiaColors
        AppThemeMode.OCEAN_BLUE -> OceanBlueColors
        AppThemeMode.FOREST_GREEN -> ForestGreenColors
        AppThemeMode.ROYAL_PURPLE -> RoyalPurpleColors
        AppThemeMode.WARM_ROSE -> WarmRoseColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = TamilBibleTypography,
        content = content,
    )
}
