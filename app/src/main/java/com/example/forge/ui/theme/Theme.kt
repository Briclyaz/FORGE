package com.example.forge.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.forge.domain.i18n.AppLanguage
import com.example.forge.domain.i18n.AppStrings
import com.example.forge.domain.i18n.StringsRegistry
import com.example.forge.domain.i18n.StringsRu
import com.example.forge.domain.model.AccentOption
import com.example.forge.domain.model.ThemeMode

@Immutable
data class ForgePalette(
    val isDark: Boolean = true,
    val bg: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceHighlight: Color,
    val line: Color,
    val lineStrong: Color,
    val specularTop: Color,
    val ink: Color,
    val ink2: Color,
    val ink3: Color,
    val accent: Color,
    val accentSoft: Color,
    val onAccent: Color,
    val danger: Color,
    val warning: Color,
    val success: Color
)

val LocalForgePalette = staticCompositionLocalOf {
    ForgePalette(
        bg = Color(0xFF090A0D),
        surface = Color(0xFF13151B),
        surfaceElevated = Color(0xFF1B1E26),
        surfaceHighlight = Color(0xFF242833),
        line = Color(0xFF222632),
        lineStrong = Color(0xFF2F3444),
        specularTop = Color(0x18FFFFFF),
        ink = Color(0xFFF5F6FA),
        ink2 = Color(0xFF9CA3B5),
        ink3 = Color(0xFF63697B),
        accent = Color(0xFFFF5A1F),
        accentSoft = Color(0x24FF5A1F),
        onAccent = Color(0xFF090A0D),
        danger = Color(0xFFFF4D6D),
        warning = Color(0xFFFFB020),
        success = Color(0xFF38BDF8)
    )
}

val LocalForgeStrings = staticCompositionLocalOf<AppStrings> { StringsRu }

object ForgeTheme {
    val palette: ForgePalette
        @Composable
        get() = LocalForgePalette.current

    val strings: AppStrings
        @Composable
        get() = LocalForgeStrings.current

    val tabular: TextStyle = TextStyle(fontFeatureSettings = "tnum")
}

@Composable
fun ForgeTheme(
    themeMode: ThemeMode = ThemeMode.CARBON,
    accentOption: AccentOption = AccentOption.NEON_ORANGE,
    language: AppLanguage = AppLanguage.systemDefault(),
    content: @Composable () -> Unit
) {
    val accent = Color(accentOption.hex)
    val palette = when (themeMode) {
        ThemeMode.CARBON -> ForgePalette(
            bg = Color(0xFF090A0D),
            surface = Color(0xFF13151B),
            surfaceElevated = Color(0xFF1B1E26),
            surfaceHighlight = Color(0xFF242833),
            line = Color(0xFF222632),
            lineStrong = Color(0xFF2F3444),
            specularTop = Color(0x1AFFFFFF),
            ink = Color(0xFFF5F6FA),
            ink2 = Color(0xFF9CA3B5),
            ink3 = Color(0xFF63697B),
            accent = accent,
            accentSoft = accent.copy(alpha = 0.14f),
            onAccent = Color(0xFF090A0D),
            danger = Color(0xFFFF4D6D),
            warning = Color(0xFFFFB020),
            success = Color(0xFF38BDF8)
        )
        ThemeMode.AMOLED -> ForgePalette(
            bg = Color(0xFF000000),
            surface = Color(0xFF0C0D11),
            surfaceElevated = Color(0xFF15171E),
            surfaceHighlight = Color(0xFF1F222C),
            line = Color(0xFF1C1F28),
            lineStrong = Color(0xFF2A2E3B),
            specularTop = Color(0x16FFFFFF),
            ink = Color(0xFFF5F6FA),
            ink2 = Color(0xFF9CA3B5),
            ink3 = Color(0xFF63697B),
            accent = accent,
            accentSoft = accent.copy(alpha = 0.14f),
            onAccent = Color(0xFF000000),
            danger = Color(0xFFFF4D6D),
            warning = Color(0xFFFFB020),
            success = Color(0xFF38BDF8)
        )
    }

    val m3Scheme = darkColorScheme(
        primary = palette.accent,
        onPrimary = palette.onAccent,
        background = palette.bg,
        onBackground = palette.ink,
        surface = palette.surface,
        onSurface = palette.ink,
        surfaceVariant = palette.surfaceElevated,
        onSurfaceVariant = palette.ink2,
        outline = palette.lineStrong,
        error = palette.danger
    )

    val typography = Typography(
        titleLarge = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp),
        titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
        titleSmall = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
        bodyMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal),
        bodySmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal),
        labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium)
    )

    val strings = StringsRegistry.get(language)

    CompositionLocalProvider(
        LocalForgePalette provides palette,
        LocalForgeStrings provides strings
    ) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = typography,
            content = content
        )
    }
}
