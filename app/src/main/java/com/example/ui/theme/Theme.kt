package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.model.AppLanguage
import com.example.model.AppThemeId

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TestYourselfTheme(
    themeId: AppThemeId = AppThemeId.DARK_BABY_PINK,
    language: AppLanguage = AppLanguage.BN,
    content: @Composable () -> Unit
) {
    val palette = AppPalette.forId(themeId)
    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.primary,
            onPrimary = palette.onAccent,
            primaryContainer = palette.elevated,
            onPrimaryContainer = palette.light,
            secondary = palette.soft,
            onSecondary = palette.onAccent,
            secondaryContainer = palette.higher,
            onSecondaryContainer = palette.text,
            tertiary = palette.light,
            background = palette.canvas,
            onBackground = palette.text,
            surface = palette.surface,
            onSurface = palette.text,
            surfaceVariant = palette.elevated,
            onSurfaceVariant = palette.textMuted,
            outline = palette.border,
            error = palette.danger,
            onError = palette.onAccent
        )
    } else {
        lightColorScheme(
            primary = palette.primary,
            onPrimary = palette.onAccent,
            primaryContainer = palette.elevated,
            onPrimaryContainer = palette.text,
            secondary = palette.soft,
            onSecondary = palette.onAccent,
            secondaryContainer = palette.higher,
            onSecondaryContainer = palette.text,
            tertiary = palette.light,
            background = palette.canvas,
            onBackground = palette.text,
            surface = palette.surface,
            onSurface = palette.text,
            surfaceVariant = palette.elevated,
            onSurfaceVariant = palette.textMuted,
            outline = palette.border,
            error = palette.danger,
            onError = palette.onAccent
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !palette.isDark
            insetsController.isAppearanceLightNavigationBars = !palette.isDark
        }
    }

    CompositionLocalProvider(LocalAppPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildAppTypography(language),
            shapes = AppShapes,
            content = content
        )
    }
}
