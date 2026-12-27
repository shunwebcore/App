package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.example.data.AppFontId
import com.example.data.DarkModePref
import com.example.data.PastelColorId
import com.example.data.PastelThemeId

data class ResolvedChipColors(
    val container: Color,
    val content: Color,
    val dot: Color
)

data class NubeExtraColors(
    val themeId: PastelThemeId,
    val isDark: Boolean,
    val cardBorder: Color,
    val subtleSurface: Color,
    val windowBorder: Color,
    val windowTitleBg: Color,
    val fieldTint: Color,
    // Theme-adaptive primary accent tones
    val accentFill: Color,
    val accentStrong: Color,
    val accentContainer: Color,
    val accentInk: Color,
    // Lighter pastel backing behind Materias / Completas / Pendientes
    val statsBacking: Color,
    val statsBackingBorder: Color,
    // 3 secondary-palette summary boxes (Secondary, White, Tertiary) reused on Hoy, Perfil, Stats & Archives
    val secondaryBoxBg: Color,
    val secondaryBoxBorder: Color,
    val secondaryBoxInk: Color,
    val whiteBoxBg: Color,
    val whiteBoxBorder: Color,
    val whiteBoxInk: Color,
    val tertiaryBoxBg: Color,
    val tertiaryBoxBorder: Color,
    val tertiaryBoxInk: Color,
    // Structural panel neutrals
    val panelSurface: Color,
    val panelTrack: Color,
    val gridLine: Color,
    val bannerGlass: Color,
    val binderLabelBg: Color,
    val binderStitch: Color,
    val binderTitleInk: Color,
    val binderSubtitleInk: Color,
    val binderClaspBg: Color,
    val binderSnap: Color,
    // Palette secondary & tertiary accents for icons, window dots, filters, and charts
    val secondaryAccent: Color,
    val tertiaryAccent: Color
) {
    fun chip(colorId: PastelColorId): ResolvedChipColors {
        val palette = when (colorId) {
            PastelColorId.BLUE -> PastelChipColors.Blue
            PastelColorId.PINK -> PastelChipColors.Pink
            PastelColorId.LAVENDER -> PastelChipColors.Lavender
            PastelColorId.MINT -> PastelChipColors.Mint
            PastelColorId.PEACH -> PastelChipColors.Peach
            PastelColorId.LEMON -> PastelChipColors.Lemon
        }
        return if (isDark) {
            ResolvedChipColors(palette.containerDark, palette.contentDark, palette.dotDark)
        } else {
            ResolvedChipColors(palette.containerLight, palette.contentLight, palette.dotLight)
        }
    }
}

val LocalNubeColors = staticCompositionLocalOf {
    NubeExtraColors(
        themeId = PastelThemeId.MINT,
        isDark = false,
        cardBorder = Color(0xFF9FB0A9),
        subtleSurface = MintSurfaceVariantLight,
        windowBorder = Color(0xFF6B9E90),
        windowTitleBg = Color(0xFFE7F5ED),
        fieldTint = MintPrimaryContainerLight.copy(alpha = 0.42f),
        accentFill = MintPrimaryContainerLight,
        accentStrong = MintPrimaryLight,
        accentContainer = MintPrimaryContainerLight,
        accentInk = MintOnPrimaryContainerLight,
        statsBacking = Color(0xFFE3F3EA),
        statsBackingBorder = Color(0xFF83BBA9),
        secondaryBoxBg = MintSecondaryContainerLight,
        secondaryBoxBorder = MintSecondaryLight,
        secondaryBoxInk = MintOnSecondaryContainerLight,
        whiteBoxBg = Color.White,
        whiteBoxBorder = Color(0xFF8DB5A8),
        whiteBoxInk = MintOnPrimaryContainerLight,
        tertiaryBoxBg = MintTertiaryContainerLight,
        tertiaryBoxBorder = MintTertiaryLight,
        tertiaryBoxInk = MintOnTertiaryContainerLight,
        panelSurface = CardLight,
        panelTrack = Color.White.copy(alpha = 0.94f),
        gridLine = Color(0xFFE6EFEA),
        bannerGlass = Color(0xF7FFFFFF),
        binderLabelBg = Color(0xFCFFFFFF),
        binderStitch = Color(0xFFB5ABA6),
        binderTitleInk = Color(0xFF3E3633),
        binderSubtitleInk = Color(0xFF8C827D),
        binderClaspBg = Color(0xFFFCFBFB),
        binderSnap = Color(0xFFF0ECEA),
        secondaryAccent = MintSecondaryLight,
        tertiaryAccent = MintTertiaryLight
    )
}

val NubeShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

private fun buildColorScheme(themeId: PastelThemeId, darkTheme: Boolean): ColorScheme {
    return when (themeId) {
        PastelThemeId.BLUE -> if (darkTheme) {
            darkColorScheme(
                primary = SkyPrimaryDark,
                onPrimary = SkyOnPrimaryDark,
                primaryContainer = SkyPrimaryContainerDark,
                onPrimaryContainer = SkyOnPrimaryContainerDark,
                secondary = SkySecondaryDark,
                onSecondary = SkyOnPrimaryDark,
                secondaryContainer = SkySecondaryContainerDark,
                onSecondaryContainer = SkyOnSecondaryContainerDark,
                tertiary = SkyTertiaryDark,
                tertiaryContainer = SkyTertiaryContainerDark,
                onTertiaryContainer = SkyOnTertiaryContainerDark,
                background = SkyBgDark,
                onBackground = InkDark,
                surface = SkySurfaceDark,
                onSurface = InkDark,
                surfaceVariant = SkySurfaceVariantDark,
                onSurfaceVariant = InkMutedDark,
                surfaceContainerLowest = SkyBgDark,
                surfaceContainerLow = Color(0xFF151E29),
                surfaceContainer = SkySurfaceDark,
                surfaceContainerHigh = Color(0xFF1D2938),
                surfaceContainerHighest = SkySurfaceVariantDark,
                outline = SkyOutlineDark,
                outlineVariant = Color(0xFF253242),
                error = DangerDark,
                errorContainer = DangerContainerDark
            )
        } else {
            lightColorScheme(
                primary = SkyPrimaryLight,
                onPrimary = SkyOnPrimaryLight,
                primaryContainer = SkyPrimaryContainerLight,
                onPrimaryContainer = SkyOnPrimaryContainerLight,
                secondary = SkySecondaryLight,
                onSecondary = Color.White,
                secondaryContainer = SkySecondaryContainerLight,
                onSecondaryContainer = SkyOnSecondaryContainerLight,
                tertiary = SkyTertiaryLight,
                tertiaryContainer = SkyTertiaryContainerLight,
                onTertiaryContainer = SkyOnTertiaryContainerLight,
                background = SkyBgLight,
                onBackground = InkLight,
                surface = CardLight,
                onSurface = InkLight,
                surfaceVariant = SkySurfaceVariantLight,
                onSurfaceVariant = InkMutedLight,
                surfaceContainerLowest = CardLight,
                surfaceContainerLow = Color(0xFFFBFCFE),
                surfaceContainer = SkySurfaceVariantLight,
                surfaceContainerHigh = Color(0xFFE7F1FA),
                surfaceContainerHighest = Color(0xFFDCEDF9),
                outline = OutlineLight,
                outlineVariant = Color(0xFFE2ECF6),
                error = DangerLight,
                errorContainer = DangerContainerLight
            )
        }

        PastelThemeId.PINK -> if (darkTheme) {
            darkColorScheme(
                primary = RosePrimaryDark,
                onPrimary = RoseOnPrimaryDark,
                primaryContainer = RosePrimaryContainerDark,
                onPrimaryContainer = RoseOnPrimaryContainerDark,
                secondary = RoseSecondaryDark,
                onSecondary = RoseOnPrimaryDark,
                secondaryContainer = RoseSecondaryContainerDark,
                onSecondaryContainer = RoseOnSecondaryContainerDark,
                tertiary = RoseTertiaryDark,
                tertiaryContainer = RoseTertiaryContainerDark,
                onTertiaryContainer = RoseOnTertiaryContainerDark,
                background = RoseBgDark,
                onBackground = InkDark,
                surface = RoseSurfaceDark,
                onSurface = InkDark,
                surfaceVariant = RoseSurfaceVariantDark,
                onSurfaceVariant = InkMutedDark,
                surfaceContainerLowest = RoseBgDark,
                surfaceContainerLow = Color(0xFF1D161A),
                surfaceContainer = RoseSurfaceDark,
                surfaceContainerHigh = Color(0xFF291F25),
                surfaceContainerHighest = RoseSurfaceVariantDark,
                outline = RoseOutlineDark,
                outlineVariant = Color(0xFF34272F),
                error = DangerDark,
                errorContainer = DangerContainerDark
            )
        } else {
            lightColorScheme(
                primary = RosePrimaryLight,
                onPrimary = RoseOnPrimaryLight,
                primaryContainer = RosePrimaryContainerLight,
                onPrimaryContainer = RoseOnPrimaryContainerLight,
                secondary = RoseSecondaryLight,
                onSecondary = Color.White,
                secondaryContainer = RoseSecondaryContainerLight,
                onSecondaryContainer = RoseOnSecondaryContainerLight,
                tertiary = RoseTertiaryLight,
                tertiaryContainer = RoseTertiaryContainerLight,
                onTertiaryContainer = RoseOnTertiaryContainerLight,
                background = RoseBgLight,
                onBackground = InkLight,
                surface = CardLight,
                onSurface = InkLight,
                surfaceVariant = RoseSurfaceVariantLight,
                onSurfaceVariant = InkMutedLight,
                surfaceContainerLowest = CardLight,
                surfaceContainerLow = Color(0xFFFFFBFC),
                surfaceContainer = RoseSurfaceVariantLight,
                surfaceContainerHigh = Color(0xFFF6E7EE),
                surfaceContainerHighest = Color(0xFFF1DDE6),
                outline = OutlineLight,
                outlineVariant = Color(0xFFF3E6EC),
                error = DangerLight,
                errorContainer = DangerContainerLight
            )
        }

        PastelThemeId.LAVENDER -> if (darkTheme) {
            darkColorScheme(
                primary = LavPrimaryDark,
                onPrimary = LavOnPrimaryDark,
                primaryContainer = LavPrimaryContainerDark,
                onPrimaryContainer = LavOnPrimaryContainerDark,
                secondary = LavSecondaryDark,
                onSecondary = LavOnPrimaryDark,
                secondaryContainer = LavSecondaryContainerDark,
                onSecondaryContainer = LavOnSecondaryContainerDark,
                tertiary = LavTertiaryDark,
                tertiaryContainer = LavTertiaryContainerDark,
                onTertiaryContainer = LavOnTertiaryContainerDark,
                background = LavBgDark,
                onBackground = InkDark,
                surface = LavSurfaceDark,
                onSurface = InkDark,
                surfaceVariant = LavSurfaceVariantDark,
                onSurfaceVariant = InkMutedDark,
                surfaceContainerLowest = LavBgDark,
                surfaceContainerLow = Color(0xFF191622),
                surfaceContainer = LavSurfaceDark,
                surfaceContainerHigh = Color(0xFF231F2F),
                surfaceContainerHighest = LavSurfaceVariantDark,
                outline = LavOutlineDark,
                outlineVariant = Color(0xFF2F2A3F),
                error = DangerDark,
                errorContainer = DangerContainerDark
            )
        } else {
            lightColorScheme(
                primary = LavPrimaryLight,
                onPrimary = LavOnPrimaryLight,
                primaryContainer = LavPrimaryContainerLight,
                onPrimaryContainer = LavOnPrimaryContainerLight,
                secondary = LavSecondaryLight,
                onSecondary = Color.White,
                secondaryContainer = LavSecondaryContainerLight,
                onSecondaryContainer = LavOnSecondaryContainerLight,
                tertiary = LavTertiaryLight,
                tertiaryContainer = LavTertiaryContainerLight,
                onTertiaryContainer = LavOnTertiaryContainerLight,
                background = LavBgLight,
                onBackground = InkLight,
                surface = CardLight,
                onSurface = InkLight,
                surfaceVariant = LavSurfaceVariantLight,
                onSurfaceVariant = InkMutedLight,
                surfaceContainerLowest = CardLight,
                surfaceContainerLow = Color(0xFFFCFBFE),
                surfaceContainer = LavSurfaceVariantLight,
                surfaceContainerHigh = Color(0xFFEFE7F2),
                surfaceContainerHighest = Color(0xFFE9DEEE),
                outline = OutlineLight,
                outlineVariant = Color(0xFFEDE6F1),
                error = DangerLight,
                errorContainer = DangerContainerLight
            )
        }

        PastelThemeId.MINT -> if (darkTheme) {
            darkColorScheme(
                primary = MintPrimaryDark,
                onPrimary = MintOnPrimaryDark,
                primaryContainer = MintPrimaryContainerDark,
                onPrimaryContainer = MintOnPrimaryContainerDark,
                secondary = MintSecondaryDark,
                onSecondary = MintOnPrimaryDark,
                secondaryContainer = MintSecondaryContainerDark,
                onSecondaryContainer = MintOnSecondaryContainerDark,
                tertiary = MintTertiaryDark,
                tertiaryContainer = MintTertiaryContainerDark,
                onTertiaryContainer = MintOnTertiaryContainerDark,
                background = MintBgDark,
                onBackground = InkDark,
                surface = MintSurfaceDark,
                onSurface = InkDark,
                surfaceVariant = MintSurfaceVariantDark,
                onSurfaceVariant = InkMutedDark,
                surfaceContainerLowest = MintBgDark,
                surfaceContainerLow = Color(0xFF141D1A),
                surfaceContainer = MintSurfaceDark,
                surfaceContainerHigh = Color(0xFF1C2925),
                surfaceContainerHighest = MintSurfaceVariantDark,
                outline = MintOutlineDark,
                outlineVariant = Color(0xFF263833),
                error = DangerDark,
                errorContainer = DangerContainerDark
            )
        } else {
            lightColorScheme(
                primary = MintPrimaryLight,
                onPrimary = MintOnPrimaryLight,
                primaryContainer = MintPrimaryContainerLight,
                onPrimaryContainer = MintOnPrimaryContainerLight,
                secondary = MintSecondaryLight,
                onSecondary = Color.White,
                secondaryContainer = MintSecondaryContainerLight,
                onSecondaryContainer = MintOnSecondaryContainerLight,
                tertiary = MintTertiaryLight,
                tertiaryContainer = MintTertiaryContainerLight,
                onTertiaryContainer = MintOnTertiaryContainerLight,
                background = MintBgLight,
                onBackground = InkLight,
                surface = CardLight,
                onSurface = InkLight,
                surfaceVariant = MintSurfaceVariantLight,
                onSurfaceVariant = InkMutedLight,
                surfaceContainerLowest = CardLight,
                surfaceContainerLow = Color(0xFFFAFDFA),
                surfaceContainer = MintSurfaceVariantLight,
                surfaceContainerHigh = Color(0xFFE4F1EA),
                surfaceContainerHighest = Color(0xFFDAECE2),
                outline = OutlineLight,
                outlineVariant = Color(0xFFE4EFE9),
                error = DangerLight,
                errorContainer = DangerContainerLight
            )
        }

        PastelThemeId.YELLOW -> if (darkTheme) {
            darkColorScheme(
                primary = SunPrimaryDark,
                onPrimary = SunOnPrimaryDark,
                primaryContainer = SunPrimaryContainerDark,
                onPrimaryContainer = SunOnPrimaryContainerDark,
                secondary = SunSecondaryDark,
                onSecondary = SunOnPrimaryDark,
                secondaryContainer = SunSecondaryContainerDark,
                onSecondaryContainer = SunOnSecondaryContainerDark,
                tertiary = SunTertiaryDark,
                tertiaryContainer = SunTertiaryContainerDark,
                onTertiaryContainer = SunOnTertiaryContainerDark,
                background = SunBgDark,
                onBackground = InkDark,
                surface = SunSurfaceDark,
                onSurface = InkDark,
                surfaceVariant = SunSurfaceVariantDark,
                onSurfaceVariant = InkMutedDark,
                surfaceContainerLowest = SunBgDark,
                surfaceContainerLow = Color(0xFF1D1A12),
                surfaceContainer = SunSurfaceDark,
                surfaceContainerHigh = Color(0xFF2A261B),
                surfaceContainerHighest = SunSurfaceVariantDark,
                outline = SunOutlineDark,
                outlineVariant = Color(0xFF383223),
                error = DangerDark,
                errorContainer = DangerContainerDark
            )
        } else {
            lightColorScheme(
                primary = SunPrimaryLight,
                onPrimary = SunOnPrimaryLight,
                primaryContainer = SunPrimaryContainerLight,
                onPrimaryContainer = SunOnPrimaryContainerLight,
                secondary = SunSecondaryLight,
                onSecondary = Color.White,
                secondaryContainer = SunSecondaryContainerLight,
                onSecondaryContainer = SunOnSecondaryContainerLight,
                tertiary = SunTertiaryLight,
                tertiaryContainer = SunTertiaryContainerLight,
                onTertiaryContainer = SunOnTertiaryContainerLight,
                background = SunBgLight,
                onBackground = InkLight,
                surface = CardLight,
                onSurface = InkLight,
                surfaceVariant = SunSurfaceVariantLight,
                onSurfaceVariant = InkMutedLight,
                surfaceContainerLowest = CardLight,
                surfaceContainerLow = Color(0xFFFFFDF7),
                surfaceContainer = SunSurfaceVariantLight,
                surfaceContainerHigh = Color(0xFFF6ECC8),
                surfaceContainerHighest = Color(0xFFF1E4B9),
                outline = OutlineLight,
                outlineVariant = Color(0xFFF1EAD3),
                error = DangerLight,
                errorContainer = DangerContainerLight
            )
        }

        PastelThemeId.RED -> if (darkTheme) {
            darkColorScheme(
                primary = CoralPrimaryDark,
                onPrimary = CoralOnPrimaryDark,
                primaryContainer = CoralPrimaryContainerDark,
                onPrimaryContainer = CoralOnPrimaryContainerDark,
                secondary = CoralSecondaryDark,
                onSecondary = CoralOnPrimaryDark,
                secondaryContainer = CoralSecondaryContainerDark,
                onSecondaryContainer = CoralOnSecondaryContainerDark,
                tertiary = CoralTertiaryDark,
                tertiaryContainer = CoralTertiaryContainerDark,
                onTertiaryContainer = CoralOnTertiaryContainerDark,
                background = CoralBgDark,
                onBackground = InkDark,
                surface = CoralSurfaceDark,
                onSurface = InkDark,
                surfaceVariant = CoralSurfaceVariantDark,
                onSurfaceVariant = InkMutedDark,
                surfaceContainerLowest = CoralBgDark,
                surfaceContainerLow = Color(0xFF1E1617),
                surfaceContainer = CoralSurfaceDark,
                surfaceContainerHigh = Color(0xFF2B2022),
                surfaceContainerHighest = CoralSurfaceVariantDark,
                outline = CoralOutlineDark,
                outlineVariant = Color(0xFF39282B),
                error = DangerDark,
                errorContainer = DangerContainerDark
            )
        } else {
            lightColorScheme(
                primary = CoralPrimaryLight,
                onPrimary = CoralOnPrimaryLight,
                primaryContainer = CoralPrimaryContainerLight,
                onPrimaryContainer = CoralOnPrimaryContainerLight,
                secondary = CoralSecondaryLight,
                onSecondary = Color.White,
                secondaryContainer = CoralSecondaryContainerLight,
                onSecondaryContainer = CoralOnSecondaryContainerLight,
                tertiary = CoralTertiaryLight,
                tertiaryContainer = CoralTertiaryContainerLight,
                onTertiaryContainer = CoralOnTertiaryContainerLight,
                background = CoralBgLight,
                onBackground = InkLight,
                surface = CardLight,
                onSurface = InkLight,
                surfaceVariant = CoralSurfaceVariantLight,
                onSurfaceVariant = InkMutedLight,
                surfaceContainerLowest = CardLight,
                surfaceContainerLow = Color(0xFFFFFBFB),
                surfaceContainer = CoralSurfaceVariantLight,
                surfaceContainerHigh = Color(0xFFF6E3E2),
                surfaceContainerHighest = Color(0xFFF2D9D8),
                outline = OutlineLight,
                outlineVariant = Color(0xFFF1E3E3),
                error = DangerLight,
                errorContainer = DangerContainerLight
            )
        }

        PastelThemeId.ORANGE -> if (darkTheme) {
            darkColorScheme(
                primary = PeachPrimaryDark,
                onPrimary = PeachOnPrimaryDark,
                primaryContainer = PeachPrimaryContainerDark,
                onPrimaryContainer = PeachOnPrimaryContainerDark,
                secondary = PeachSecondaryDark,
                onSecondary = PeachOnPrimaryDark,
                secondaryContainer = PeachSecondaryContainerDark,
                onSecondaryContainer = PeachOnSecondaryContainerDark,
                tertiary = PeachTertiaryDark,
                tertiaryContainer = PeachTertiaryContainerDark,
                onTertiaryContainer = PeachOnTertiaryContainerDark,
                background = PeachBgDark,
                onBackground = InkDark,
                surface = PeachSurfaceDark,
                onSurface = InkDark,
                surfaceVariant = PeachSurfaceVariantDark,
                onSurfaceVariant = InkMutedDark,
                surfaceContainerLowest = PeachBgDark,
                surfaceContainerLow = Color(0xFF1F1813),
                surfaceContainer = PeachSurfaceDark,
                surfaceContainerHigh = Color(0xFF2B221B),
                surfaceContainerHighest = PeachSurfaceVariantDark,
                outline = PeachOutlineDark,
                outlineVariant = Color(0xFF392C23),
                error = DangerDark,
                errorContainer = DangerContainerDark
            )
        } else {
            lightColorScheme(
                primary = PeachPrimaryLight,
                onPrimary = PeachOnPrimaryLight,
                primaryContainer = PeachPrimaryContainerLight,
                onPrimaryContainer = PeachOnPrimaryContainerLight,
                secondary = PeachSecondaryLight,
                onSecondary = Color.White,
                secondaryContainer = PeachSecondaryContainerLight,
                onSecondaryContainer = PeachOnSecondaryContainerLight,
                tertiary = PeachTertiaryLight,
                tertiaryContainer = PeachTertiaryContainerLight,
                onTertiaryContainer = PeachOnTertiaryContainerLight,
                background = PeachBgLight,
                onBackground = InkLight,
                surface = CardLight,
                onSurface = InkLight,
                surfaceVariant = PeachSurfaceVariantLight,
                onSurfaceVariant = InkMutedLight,
                surfaceContainerLowest = CardLight,
                surfaceContainerLow = Color(0xFFFFFCF8),
                surfaceContainer = PeachSurfaceVariantLight,
                surfaceContainerHigh = Color(0xFFF8EAD6),
                surfaceContainerHighest = Color(0xFFF4E2C8),
                outline = OutlineLight,
                outlineVariant = Color(0xFFF2E6D7),
                error = DangerLight,
                errorContainer = DangerContainerLight
            )
        }

        PastelThemeId.MONO -> if (darkTheme) {
            darkColorScheme(
                primary = MonoPrimaryDark,
                onPrimary = MonoOnPrimaryDark,
                primaryContainer = MonoPrimaryContainerDark,
                onPrimaryContainer = MonoOnPrimaryContainerDark,
                secondary = MonoSecondaryDark,
                onSecondary = MonoOnPrimaryDark,
                secondaryContainer = MonoSecondaryContainerDark,
                onSecondaryContainer = MonoOnSecondaryContainerDark,
                tertiary = MonoTertiaryDark,
                tertiaryContainer = MonoTertiaryContainerDark,
                onTertiaryContainer = MonoOnTertiaryContainerDark,
                background = MonoBgDark,
                onBackground = InkDark,
                surface = MonoSurfaceDark,
                onSurface = InkDark,
                surfaceVariant = MonoSurfaceVariantDark,
                onSurfaceVariant = Color(0xFFB5B5B5),
                surfaceContainerLowest = MonoBgDark,
                surfaceContainerLow = Color(0xFF171717),
                surfaceContainer = MonoSurfaceDark,
                surfaceContainerHigh = Color(0xFF232323),
                surfaceContainerHighest = MonoSurfaceVariantDark,
                outline = MonoOutlineDark,
                outlineVariant = Color(0xFF2E2E2E),
                error = DangerDark,
                errorContainer = DangerContainerDark
            )
        } else {
            lightColorScheme(
                primary = MonoPrimaryLight,
                onPrimary = MonoOnPrimaryLight,
                primaryContainer = MonoPrimaryContainerLight,
                onPrimaryContainer = MonoOnPrimaryContainerLight,
                secondary = MonoSecondaryLight,
                onSecondary = Color.White,
                secondaryContainer = MonoSecondaryContainerLight,
                onSecondaryContainer = MonoOnSecondaryContainerLight,
                tertiary = MonoTertiaryLight,
                tertiaryContainer = MonoTertiaryContainerLight,
                onTertiaryContainer = MonoOnTertiaryContainerLight,
                background = MonoBgLight,
                onBackground = Color(0xFF1A1A1A),
                surface = CardLight,
                onSurface = Color(0xFF1A1A1A),
                surfaceVariant = MonoSurfaceVariantLight,
                onSurfaceVariant = Color(0xFF666666),
                surfaceContainerLowest = CardLight,
                surfaceContainerLow = Color(0xFFFFFFFF),
                surfaceContainer = MonoSurfaceVariantLight,
                surfaceContainerHigh = Color(0xFFECECEC),
                surfaceContainerHighest = Color(0xFFE3E3E3),
                outline = Color(0xFFD9D9D9),
                outlineVariant = Color(0xFFE6E6E6),
                error = DangerLight,
                errorContainer = DangerContainerLight
            )
        }
    }
}

@Composable
fun NubeTheme(
    themeId: PastelThemeId = PastelThemeId.MINT,
    darkModePref: DarkModePref = DarkModePref.LIGHT,
    fontId: AppFontId = AppFontId.QUICKSAND,
    customFontFamily: FontFamily? = null,
    content: @Composable () -> Unit
) {
    val isDark = when (darkModePref) {
        DarkModePref.LIGHT -> false
        DarkModePref.DARK -> true
        DarkModePref.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = buildColorScheme(themeId, isDark)
    val isMono = themeId == PastelThemeId.MONO

    val windowBorder = if (isDark) {
        lerp(colorScheme.outline, colorScheme.primary, 0.36f)
    } else if (isMono) {
        Color(0xFF333333)
    } else {
        lerp(colorScheme.primary, colorScheme.onPrimaryContainer, 0.22f).copy(alpha = 0.72f)
    }
    val cardBorder = if (isDark) {
        lerp(colorScheme.outline, colorScheme.primary, 0.22f)
    } else if (isMono) {
        Color(0xFF707070).copy(alpha = 0.72f)
    } else {
        lerp(colorScheme.primary, Color(0xFF9E9895), 0.48f).copy(alpha = 0.62f)
    }
    // White-blended title bars so every theme feels airy & pastel with white as its 2nd main color
    val windowTitleBg = if (isDark) {
        lerp(colorScheme.surfaceVariant, colorScheme.primaryContainer, 0.55f)
    } else if (isMono) {
        Color(0xFFFFFFFF)
    } else {
        lerp(colorScheme.primaryContainer, Color.White, 0.46f)
    }
    val fieldTint = if (isDark) {
        colorScheme.primaryContainer.copy(alpha = 0.48f)
    } else if (isMono) {
        Color(0xFFF6F6F6)
    } else {
        lerp(Color.White, colorScheme.primaryContainer, 0.42f)
    }

    val accentFill = if (isDark) {
        lerp(colorScheme.primaryContainer, colorScheme.primary, 0.26f)
    } else if (isMono) {
        Color(0xFFEDEDED)
    } else {
        lerp(Color.White, colorScheme.primaryContainer, 0.85f)
    }
    val accentStrong = colorScheme.primary
    val accentContainer = colorScheme.primaryContainer
    val accentInk = colorScheme.onPrimaryContainer

    // Lighter pastel backing behind Materias, Completas & Pendientes (never overly dark!)
    val statsBacking = if (isDark) {
        lerp(colorScheme.background, colorScheme.primaryContainer, 0.46f)
    } else if (isMono) {
        Color(0xFFEFEFEF)
    } else {
        lerp(Color.White, colorScheme.primaryContainer, 0.72f)
    }
    val statsBackingBorder = if (isDark) {
        colorScheme.primary.copy(alpha = 0.52f)
    } else if (isMono) {
        Color(0xFF8C8C8C)
    } else {
        lerp(colorScheme.primary, colorScheme.primaryContainer, 0.35f)
    }

    // 3 Secondary-Palette Summary Boxes (Box 1 = Secondary, Box 2 = White, Box 3 = Tertiary)
    val secondaryBoxBg = if (isDark) {
        colorScheme.secondaryContainer
    } else {
        lerp(Color.White, colorScheme.secondaryContainer, 0.88f)
    }
    val secondaryBoxBorder = if (isDark) {
        colorScheme.secondary.copy(alpha = 0.75f)
    } else {
        colorScheme.secondary.copy(alpha = 0.88f)
    }
    val secondaryBoxInk = colorScheme.onSecondaryContainer

    val whiteBoxBg = if (isDark) {
        lerp(colorScheme.surface, Color.White, 0.08f)
    } else {
        Color.White
    }
    val whiteBoxBorder = if (isDark) {
        lerp(colorScheme.outline, Color.White, 0.35f)
    } else if (isMono) {
        Color(0xFF4F4F4F)
    } else {
        lerp(colorScheme.primary, Color(0xFFB5B0AC), 0.45f)
    }
    val whiteBoxInk = if (isDark) colorScheme.onSurface else colorScheme.onPrimaryContainer

    val tertiaryBoxBg = if (isDark) {
        colorScheme.tertiaryContainer
    } else {
        lerp(Color.White, colorScheme.tertiaryContainer, 0.90f)
    }
    val tertiaryBoxBorder = if (isDark) {
        colorScheme.tertiary.copy(alpha = 0.72f)
    } else {
        colorScheme.tertiary.copy(alpha = 0.92f)
    }
    val tertiaryBoxInk = colorScheme.onTertiaryContainer

    val panelSurface = if (isDark) {
        lerp(colorScheme.background, colorScheme.surface, 0.55f)
    } else {
        colorScheme.surface
    }
    val panelTrack = if (isDark) {
        colorScheme.surfaceContainerHigh
    } else {
        Color.White.copy(alpha = 0.94f)
    }
    val gridLine = if (isDark) {
        lerp(colorScheme.surfaceVariant, colorScheme.primary, 0.16f)
    } else if (isMono) {
        Color(0xFFE4E4E4)
    } else {
        lerp(colorScheme.surfaceVariant, colorScheme.primary, 0.14f)
    }
    val bannerGlass = if (isDark) {
        colorScheme.surfaceContainerHigh.copy(alpha = 0.94f)
    } else {
        Color(0xF7FFFFFF)
    }
    val binderLabelBg = if (isDark) colorScheme.surface.copy(alpha = 0.94f) else Color(0xFCFFFFFF)
    val binderStitch = if (isDark) lerp(colorScheme.onSurfaceVariant, colorScheme.primary, 0.25f) else if (isMono) Color(0xFF8C8C8C) else Color(0xFFB5ABA6)
    val binderTitleInk = if (isDark) colorScheme.onSurface else if (isMono) Color(0xFF1F1F1F) else Color(0xFF3E3633)
    val binderSubtitleInk = if (isDark) colorScheme.onSurfaceVariant else if (isMono) Color(0xFF666666) else Color(0xFF8C827D)
    val binderClaspBg = if (isDark) colorScheme.surfaceContainerHigh else Color(0xFFFCFBFB)
    val binderSnap = if (isDark) lerp(colorScheme.surfaceVariant, colorScheme.primary, 0.20f) else Color(0xFFF0ECEA)

    val secondaryAccent = colorScheme.secondary
    val tertiaryAccent = colorScheme.tertiary

    val extraColors = NubeExtraColors(
        themeId = themeId,
        isDark = isDark,
        cardBorder = cardBorder,
        subtleSurface = colorScheme.surfaceVariant,
        windowBorder = windowBorder,
        windowTitleBg = windowTitleBg,
        fieldTint = fieldTint,
        accentFill = accentFill,
        accentStrong = accentStrong,
        accentContainer = accentContainer,
        accentInk = accentInk,
        statsBacking = statsBacking,
        statsBackingBorder = statsBackingBorder,
        secondaryBoxBg = secondaryBoxBg,
        secondaryBoxBorder = secondaryBoxBorder,
        secondaryBoxInk = secondaryBoxInk,
        whiteBoxBg = whiteBoxBg,
        whiteBoxBorder = whiteBoxBorder,
        whiteBoxInk = whiteBoxInk,
        tertiaryBoxBg = tertiaryBoxBg,
        tertiaryBoxBorder = tertiaryBoxBorder,
        tertiaryBoxInk = tertiaryBoxInk,
        panelSurface = panelSurface,
        panelTrack = panelTrack,
        gridLine = gridLine,
        bannerGlass = bannerGlass,
        binderLabelBg = binderLabelBg,
        binderStitch = binderStitch,
        binderTitleInk = binderTitleInk,
        binderSubtitleInk = binderSubtitleInk,
        binderClaspBg = binderClaspBg,
        binderSnap = binderSnap,
        secondaryAccent = secondaryAccent,
        tertiaryAccent = tertiaryAccent
    )
    CompositionLocalProvider(LocalNubeColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildNubeTypography(fontId, customFontFamily),
            shapes = NubeShapes,
            content = content
        )
    }
}
