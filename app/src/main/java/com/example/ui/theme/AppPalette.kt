package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.model.AppThemeId

@Immutable
data class AppPalette(
    val id: AppThemeId,
    val nameEn: String,
    val nameBn: String,
    val isDark: Boolean,
    val canvas: Color,
    val surface: Color,
    val elevated: Color,
    val higher: Color,
    val primary: Color,
    val soft: Color,
    val light: Color,
    val text: Color,
    val textMuted: Color,
    val onAccent: Color,
    val border: Color,
    val success: Color,
    val warning: Color,
    val danger: Color
) {
    companion object {
        val DarkBabyPink = AppPalette(
            id = AppThemeId.DARK_BABY_PINK,
            nameEn = "Dark Baby Pink",
            nameBn = "ডার্ক বেবি পিংক",
            isDark = true,
            canvas = Color(0xFF0A0709),
            surface = Color(0xFF130E12),
            elevated = Color(0xFF1D151B),
            higher = Color(0xFF281D25),
            primary = Color(0xFFEC6FA9),
            soft = Color(0xFFF9A8D4),
            light = Color(0xFFFBCFE8),
            text = Color(0xFFFDF2F7),
            textMuted = Color(0xFFCBB2BE),
            onAccent = Color(0xFF200814),
            border = Color(0xFF34242F),
            success = Color(0xFF34D399),
            warning = Color(0xFFFBBF24),
            danger = Color(0xFFFB7185)
        )

        val ObsidianLavender = AppPalette(
            id = AppThemeId.OBSIDIAN_LAVENDER,
            nameEn = "Obsidian Lavender",
            nameBn = "অবসিডিয়ান ল্যাভেন্ডার",
            isDark = true,
            canvas = Color(0xFF09090D),
            surface = Color(0xFF111118),
            elevated = Color(0xFF171722),
            higher = Color(0xFF212131),
            primary = Color(0xFF7C3AED),
            soft = Color(0xFFA78BFA),
            light = Color(0xFFC4B5FD),
            text = Color(0xFFF5F3FF),
            textMuted = Color(0xFFB4B1C9),
            onAccent = Color(0xFFFFFFFF),
            border = Color(0xFF2B2A40),
            success = Color(0xFF34D399),
            warning = Color(0xFFFBBF24),
            danger = Color(0xFFFB7185)
        )

        val BlackMaroon = AppPalette(
            id = AppThemeId.BLACK_MAROON,
            nameEn = "Black & Maroon",
            nameBn = "ব্ল্যাক ও মেরুন",
            isDark = true,
            canvas = Color(0xFF0A0507),
            surface = Color(0xFF140B0F),
            elevated = Color(0xFF201017),
            higher = Color(0xFF2D1721),
            primary = Color(0xFF9F1239),
            soft = Color(0xFFD96C84),
            light = Color(0xFFF5B7C5),
            text = Color(0xFFFDF2F4),
            textMuted = Color(0xFFC9AAB2),
            onAccent = Color(0xFFFFFFFF),
            border = Color(0xFF3A1E2A),
            success = Color(0xFF34D399),
            warning = Color(0xFFFBBF24),
            danger = Color(0xFFFF6B81)
        )

        val DarkSkyBlue = AppPalette(
            id = AppThemeId.DARK_SKY_BLUE,
            nameEn = "Dark Sky Blue",
            nameBn = "ডার্ক স্কাই ব্লু",
            isDark = true,
            canvas = Color(0xFF060D16),
            surface = Color(0xFF0D1724),
            elevated = Color(0xFF132235),
            higher = Color(0xFF1B3049),
            primary = Color(0xFF0284C7),
            soft = Color(0xFF38BDF8),
            light = Color(0xFF7DD3FC),
            text = Color(0xFFF0F9FF),
            textMuted = Color(0xFFA9C3D9),
            onAccent = Color(0xFFFFFFFF),
            border = Color(0xFF213853),
            success = Color(0xFF34D399),
            warning = Color(0xFFFBBF24),
            danger = Color(0xFFFB7185)
        )

        val LightLavender = AppPalette(
            id = AppThemeId.LIGHT_LAVENDER,
            nameEn = "Light Lavender",
            nameBn = "লাইট ল্যাভেন্ডার",
            isDark = false,
            canvas = Color(0xFFF5F3FF),
            surface = Color(0xFFFFFFFF),
            elevated = Color(0xFFEEE9FE),
            higher = Color(0xFFE3DCFC),
            primary = Color(0xFF7C3AED),
            soft = Color(0xFF8B5CF6),
            light = Color(0xFFDDD6FE),
            text = Color(0xFF1E1B3A),
            textMuted = Color(0xFF5D5782),
            onAccent = Color(0xFFFFFFFF),
            border = Color(0xFFD8D0F7),
            success = Color(0xFF059669),
            warning = Color(0xFFD97706),
            danger = Color(0xFFE11D48)
        )

        val LightSkyBlue = AppPalette(
            id = AppThemeId.LIGHT_SKY_BLUE,
            nameEn = "Light Sky Blue",
            nameBn = "লাইট স্কাই ব্লু",
            isDark = false,
            canvas = Color(0xFFF0F9FF),
            surface = Color(0xFFFFFFFF),
            elevated = Color(0xFFE0F2FE),
            higher = Color(0xFFCDE9FC),
            primary = Color(0xFF0284C7),
            soft = Color(0xFF0EA5E9),
            light = Color(0xFFBAE6FD),
            text = Color(0xFF0C2338),
            textMuted = Color(0xFF476985),
            onAccent = Color(0xFFFFFFFF),
            border = Color(0xFFCAE5F7),
            success = Color(0xFF059669),
            warning = Color(0xFFD97706),
            danger = Color(0xFFE11D48)
        )

        val LightBabyPink = AppPalette(
            id = AppThemeId.LIGHT_BABY_PINK,
            nameEn = "Light Baby Pink",
            nameBn = "লাইট বেবি পিংক",
            isDark = false,
            canvas = Color(0xFFFFF4F7),
            surface = Color(0xFFFFFFFF),
            elevated = Color(0xFFFCE6EE),
            higher = Color(0xFFF8D6E3),
            primary = Color(0xFFDB2777),
            soft = Color(0xFFEC4899),
            light = Color(0xFFFBCFE8),
            text = Color(0xFF3A1324),
            textMuted = Color(0xFF7D4B61),
            onAccent = Color(0xFFFFFFFF),
            border = Color(0xFFF4CFE0),
            success = Color(0xFF059669),
            warning = Color(0xFFD97706),
            danger = Color(0xFFE11D48)
        )

        val allThemes: List<AppPalette> = listOf(
            DarkBabyPink,
            ObsidianLavender,
            BlackMaroon,
            DarkSkyBlue,
            LightLavender,
            LightSkyBlue,
            LightBabyPink
        )

        fun forId(id: AppThemeId): AppPalette = allThemes.firstOrNull { it.id == id } ?: DarkBabyPink
    }
}

val LocalAppPalette = staticCompositionLocalOf { AppPalette.DarkBabyPink }
