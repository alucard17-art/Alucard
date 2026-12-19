package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = ClinicalTeal,
    onPrimary = Color.White,
    primaryContainer = ClinicalMintContainer,
    onPrimaryContainer = OnClinicalMintContainer,
    secondary = ClinicalCyan,
    onSecondary = Color.White,
    secondaryContainer = ClinicalCyanContainer,
    onSecondaryContainer = Color(0xFF082F49),
    tertiary = GingivaCoral,
    onTertiary = Color.White,
    tertiaryContainer = GingivaCoralContainer,
    onTertiaryContainer = Color(0xFF5D1321),
    background = AlabasterBg,
    onBackground = InkPrimary,
    surface = PureCardSurface,
    onSurface = InkPrimary,
    surfaceVariant = SoftSurfaceVariant,
    onSurfaceVariant = InkSecondary,
    outline = ClinicalOutline
)

private val DarkColorScheme = darkColorScheme(
    primary = OrMintGlow,
    onPrimary = Color(0xFF002925),
    primaryContainer = Color(0xFF0A3D3A),
    onPrimaryContainer = Color(0xFFA7F3EC),
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF082F49),
    secondaryContainer = Color(0xFF0C3A57),
    onSecondaryContainer = Color(0xFFE0F2FE),
    tertiary = Color(0xFFFB7185),
    onTertiary = Color(0xFF4C0519),
    background = OrDeepBg,
    onBackground = Color(0xFFEAF4F8),
    surface = OrSurface,
    onSurface = Color(0xFFEAF4F8),
    surfaceVariant = OrSurfaceElevated,
    onSurfaceVariant = Color(0xFF9EB6C2),
    outline = OrBorder
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun OdontoSimTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
