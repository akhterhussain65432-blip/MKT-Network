package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val MktDarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = OnGold,
    primaryContainer = GoldMuted,
    onPrimaryContainer = GoldBright,
    secondary = AmethystAccent,
    onSecondary = ObsidianVoid,
    secondaryContainer = AmethystContainer,
    onSecondaryContainer = AmethystSoft,
    tertiary = EmeraldActive,
    onTertiary = ObsidianVoid,
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = PlumSurface,
    onSurface = TextPrimary,
    surfaceVariant = PlumElevated,
    onSurfaceVariant = TextSecondary,
    outline = PlumBorder,
    outlineVariant = PlumBorder.copy(alpha = 0.55f),
    error = CoralError,
    onError = ObsidianVoid,
    errorContainer = CoralContainer,
    onErrorContainer = CoralError
)

private val MktShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MktNetworkTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = MktDarkColorScheme,
        typography = AppTypography,
        shapes = MktShapes,
        content = content
    )
}
