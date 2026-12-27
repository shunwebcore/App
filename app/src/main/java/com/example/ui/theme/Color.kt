package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// --- Pastel Accents for Course & Task Chips (harmonious Mello-inspired palette) ---
data class PastelChipPalette(
    val containerLight: Color,
    val contentLight: Color,
    val dotLight: Color,
    val containerDark: Color,
    val contentDark: Color,
    val dotDark: Color
)

object PastelChipColors {
    val Blue = PastelChipPalette(
        containerLight = Color(0xFFE3F0FB),
        contentLight = Color(0xFF28557A),
        dotLight = Color(0xFF72A9D8),
        containerDark = Color(0xFF1D3245),
        contentDark = Color(0xFFBEE0FC),
        dotDark = Color(0xFF83B9E8)
    )
    val Pink = PastelChipPalette(
        containerLight = Color(0xFFFCE6EE),
        contentLight = Color(0xFF7D3450),
        dotLight = Color(0xFFE38CAA),
        containerDark = Color(0xFF3E222E),
        contentDark = Color(0xFFFFD1E1),
        dotDark = Color(0xFFEEA1BC)
    )
    val Lavender = PastelChipPalette(
        containerLight = Color(0xFFEEE9FA),
        contentLight = Color(0xFF493A78),
        dotLight = Color(0xFFA28FD9),
        containerDark = Color(0xFF2B2440),
        contentDark = Color(0xFFDCD3FA),
        dotDark = Color(0xFFB5A4E8)
    )
    val Mint = PastelChipPalette(
        containerLight = Color(0xFFE0F4EE),
        contentLight = Color(0xFF236353),
        dotLight = Color(0xFF6ABFA9),
        containerDark = Color(0xFF1C352F),
        contentDark = Color(0xFFBBEAD9),
        dotDark = Color(0xFF7ECFBA)
    )
    val Peach = PastelChipPalette(
        containerLight = Color(0xFFFEECE2),
        contentLight = Color(0xFF804628),
        dotLight = Color(0xFFEC9E75),
        containerDark = Color(0xFF3F281E),
        contentDark = Color(0xFFFFD7C2),
        dotDark = Color(0xFFF2AE8B)
    )
    val Lemon = PastelChipPalette(
        containerLight = Color(0xFFFBF3D9),
        contentLight = Color(0xFF6D581B),
        dotLight = Color(0xFFDFBE5C),
        containerDark = Color(0xFF3A3219),
        contentDark = Color(0xFFF7E7B0),
        dotDark = Color(0xFFE9CB72)
    )
}

// --- Shared Neutrals (Crisp White-Heavy Cloud Light & Velvet Charcoal Dark) ---
val InkLight = Color(0xFF222836)
val InkMutedLight = Color(0xFF6A7385)
val CardLight = Color(0xFFFFFFFF)
val OutlineLight = Color(0xFFE8E4E2)
val DangerLight = Color(0xFFD66A7C)
val DangerContainerLight = Color(0xFFFCE9EC)

val InkDark = Color(0xFFF3F4F8)
val InkMutedDark = Color(0xFF9EA6B8)
val DangerDark = Color(0xFFF296A5)
val DangerContainerDark = Color(0xFF422127)

// --- Theme 1: Verde (Pastel #C4E5CA, #92CFBF + Blanco | Secundarios: #FCBBCC, #FBEED0) ---
val MintPrimaryLight = Color(0xFF6BB5A3)          // softer pastel sage-mint
val MintOnPrimaryLight = Color(0xFFFFFFFF)
val MintPrimaryContainerLight = Color(0xFFD7F0E2) // airier white-blended mint
val MintOnPrimaryContainerLight = Color(0xFF1F5447)
val MintSecondaryLight = Color(0xFFE68CA8)        // clearly visible blush pink (#FCBBCC)
val MintSecondaryContainerLight = Color(0xFFFDE4EC)
val MintOnSecondaryContainerLight = Color(0xFF6D2A40)
val MintTertiaryLight = Color(0xFFE2C980)         // warm butter-cream (#FBEED0)
val MintTertiaryContainerLight = Color(0xFFFDF3D9)
val MintOnTertiaryContainerLight = Color(0xFF64501C)
val MintBgLight = Color(0xFFF8FCFA)               // light & white-heavy
val MintSurfaceVariantLight = Color(0xFFECF5F0)

val MintPrimaryDark = Color(0xFF92CFBF)
val MintOnPrimaryDark = Color(0xFF0E382F)
val MintPrimaryContainerDark = Color(0xFF1F493F)
val MintOnPrimaryContainerDark = Color(0xFFC4E5CA)
val MintSecondaryDark = Color(0xFFFCBBCC)
val MintSecondaryContainerDark = Color(0xFF4A2532)
val MintOnSecondaryContainerDark = Color(0xFFFFDCE5)
val MintTertiaryDark = Color(0xFFFBEED0)
val MintTertiaryContainerDark = Color(0xFF3E3520)
val MintOnTertiaryContainerDark = Color(0xFFFBEED0)
val MintBgDark = Color(0xFF0F1916)
val MintSurfaceDark = Color(0xFF162420)
val MintSurfaceVariantDark = Color(0xFF20332D)
val MintOutlineDark = Color(0xFF2F4A41)

// --- Theme 2: Morado (Pastel #BE97C3, #E2CBE2 + Blanco | Secundarios: #FBCCEC, #FDFAD8) ---
val LavPrimaryLight = Color(0xFFA680B2)           // softer pastel lavender
val LavOnPrimaryLight = Color(0xFFFFFFFF)
val LavPrimaryContainerLight = Color(0xFFECE0EE)  // airy white-blended lilac
val LavOnPrimaryContainerLight = Color(0xFF4A2B52)
val LavSecondaryLight = Color(0xFFDC8CC4)         // clearly visible orchid pink (#FBCCEC)
val LavSecondaryContainerLight = Color(0xFFFCE0F3)
val LavOnSecondaryContainerLight = Color(0xFF61244E)
val LavTertiaryLight = Color(0xFFD8CA70)          // soft buttercream (#FDFAD8)
val LavTertiaryContainerLight = Color(0xFFFCFAD9)
val LavOnTertiaryContainerLight = Color(0xFF5D531A)
val LavBgLight = Color(0xFFFBF9FC)                // light & white-heavy
val LavSurfaceVariantLight = Color(0xFFF3ECF4)

val LavPrimaryDark = Color(0xFFBE97C3)
val LavOnPrimaryDark = Color(0xFF2E1734)
val LavPrimaryContainerDark = Color(0xFF3E2844)
val LavOnPrimaryContainerDark = Color(0xFFE2CBE2)
val LavSecondaryDark = Color(0xFFFBCCEC)
val LavSecondaryContainerDark = Color(0xFF4A263F)
val LavOnSecondaryContainerDark = Color(0xFFFCE3F5)
val LavTertiaryDark = Color(0xFFFDFAD8)
val LavTertiaryContainerDark = Color(0xFF3D391D)
val LavOnTertiaryContainerDark = Color(0xFFFDFAD8)
val LavBgDark = Color(0xFF161118)
val LavSurfaceDark = Color(0xFF211A24)
val LavSurfaceVariantDark = Color(0xFF2E2432)
val LavOutlineDark = Color(0xFF44354A)

// --- Theme 3: Amarillo (Pastel #FFCB65, #FFE783 + Blanco | Secundarios: #D6EBE9, #FFE2D2) ---
val SunPrimaryLight = Color(0xFFE0B24C)           // soft honey-butter pastel
val SunOnPrimaryLight = Color(0xFFFFFFFF)
val SunPrimaryContainerLight = Color(0xFFFFF2BC)  // airy white-blended cream yellow
val SunOnPrimaryContainerLight = Color(0xFF5E4306)
val SunSecondaryLight = Color(0xFF72B1AD)         // clearly visible ice aqua (#D6EBE9)
val SunSecondaryContainerLight = Color(0xFFD9EEEC)
val SunOnSecondaryContainerLight = Color(0xFF1D4F4C)
val SunTertiaryLight = Color(0xFFE7A688)          // blush peach (#FFE2D2)
val SunTertiaryContainerLight = Color(0xFFFFE6DA)
val SunOnTertiaryContainerLight = Color(0xFF6B3520)
val SunBgLight = Color(0xFFFFFCF3)                // light & white-heavy
val SunSurfaceVariantLight = Color(0xFFFBF3D9)

val SunPrimaryDark = Color(0xFFFFCB65)
val SunOnPrimaryDark = Color(0xFF3D2800)
val SunPrimaryContainerDark = Color(0xFF4B3A11)
val SunOnPrimaryContainerDark = Color(0xFFFFE783)
val SunSecondaryDark = Color(0xFFD6EBE9)
val SunSecondaryContainerDark = Color(0xFF1D3E3B)
val SunOnSecondaryContainerDark = Color(0xFFD6EBE9)
val SunTertiaryDark = Color(0xFFFFE2D2)
val SunTertiaryContainerDark = Color(0xFF462C22)
val SunOnTertiaryContainerDark = Color(0xFFFFE2D2)
val SunBgDark = Color(0xFF19160E)
val SunSurfaceDark = Color(0xFF242014)
val SunSurfaceVariantDark = Color(0xFF332C1C)
val SunOutlineDark = Color(0xFF4A3F28)

// --- Theme 4: Azul Cielo Pastel (TRUE sky blue, zero aqua! + Blanco | Secundarios: #684F48, #F9E7C7) ---
val SkyPrimaryLight = Color(0xFF74B0E3)           // unmistakable pastel sky blue
val SkyOnPrimaryLight = Color(0xFFFFFFFF)
val SkyPrimaryContainerLight = Color(0xFFD9ECFC)  // airy cloud sky blue
val SkyOnPrimaryContainerLight = Color(0xFF1C4366)
val SkySecondaryLight = Color(0xFF7B5E55)         // warm cocoa secondary (#684F48)
val SkySecondaryContainerLight = Color(0xFFEDE2DC)
val SkyOnSecondaryContainerLight = Color(0xFF412D26)
val SkyTertiaryLight = Color(0xFFD9BE8F)          // warm vanilla cream (#F9E7C7)
val SkyTertiaryContainerLight = Color(0xFFFBF0DA)
val SkyOnTertiaryContainerLight = Color(0xFF5D4620)
val SkyBgLight = Color(0xFFF6FAFE)                // crisp white-heavy sky background
val SkySurfaceVariantLight = Color(0xFFEAF3FB)

val SkyPrimaryDark = Color(0xFF9ACAF5)
val SkyOnPrimaryDark = Color(0xFF102B45)
val SkyPrimaryContainerDark = Color(0xFF1E3A57)
val SkyOnPrimaryContainerDark = Color(0xFFD9ECFC)
val SkySecondaryDark = Color(0xFFD5B8AF)          // lightened cocoa for dark mode
val SkySecondaryContainerDark = Color(0xFF3D2E2A)
val SkyOnSecondaryContainerDark = Color(0xFFF9E7C7)
val SkyTertiaryDark = Color(0xFFF9E7C7)
val SkyTertiaryContainerDark = Color(0xFF3D3322)
val SkyOnTertiaryContainerDark = Color(0xFFF9E7C7)
val SkyBgDark = Color(0xFF111821)
val SkySurfaceDark = Color(0xFF18222E)
val SkySurfaceVariantDark = Color(0xFF223040)
val SkyOutlineDark = Color(0xFF324459)

// --- Theme 5: Rojo (Keep vibrant cherry #E04A4E! + Blanco | Secundarios: #F4777F, #FEEDB7) ---
val CoralPrimaryLight = Color(0xFFC93F44)         // kept vibrant red per user request
val CoralOnPrimaryLight = Color(0xFFFFFFFF)
val CoralPrimaryContainerLight = Color(0xFFFCDCD8) // softened with white
val CoralOnPrimaryContainerLight = Color(0xFF69181C)
val CoralSecondaryLight = Color(0xFFF4777F)       // coral-red secondary
val CoralSecondaryContainerLight = Color(0xFFFEE5E6)
val CoralOnSecondaryContainerLight = Color(0xFF6E1E24)
val CoralTertiaryLight = Color(0xFFE3C25B)        // custard yellow (#FEEDB7)
val CoralTertiaryContainerLight = Color(0xFFFEF0C4)
val CoralOnTertiaryContainerLight = Color(0xFF5E4A10)
val CoralBgLight = Color(0xFFFEF7F6)              // light & white-heavy
val CoralSurfaceVariantLight = Color(0xFFFAEAE8)

val CoralPrimaryDark = Color(0xFFF4777F)
val CoralOnPrimaryDark = Color(0xFF441013)
val CoralPrimaryContainerDark = Color(0xFF522024)
val CoralOnPrimaryContainerDark = Color(0xFFFBD2CC)
val CoralSecondaryDark = Color(0xFFE04A4E)
val CoralSecondaryContainerDark = Color(0xFF4A1B1E)
val CoralOnSecondaryContainerDark = Color(0xFFFCE0E2)
val CoralTertiaryDark = Color(0xFFFEEDB7)
val CoralTertiaryContainerDark = Color(0xFF433818)
val CoralOnTertiaryContainerDark = Color(0xFFFEEDB7)
val CoralBgDark = Color(0xFF1A1112)
val CoralSurfaceDark = Color(0xFF26191A)
val CoralSurfaceVariantDark = Color(0xFF362224)
val CoralOutlineDark = Color(0xFF4E3033)

// --- Theme 6: Rosa (Pastel #F0C5D4, #F6D8D6 + Blanco | Secundarios: #604734, #FCF7D9) ---
val RosePrimaryLight = Color(0xFFDB88A7)          // softer pastel rose
val RoseOnPrimaryLight = Color(0xFFFFFFFF)
val RosePrimaryContainerLight = Color(0xFFF8DCE6) // airy white-blended pink
val RoseOnPrimaryContainerLight = Color(0xFF61233A)
val RoseSecondaryLight = Color(0xFF74563F)        // neapolitan cocoa (#604734)
val RoseSecondaryContainerLight = Color(0xFFEFE4DA)
val RoseOnSecondaryContainerLight = Color(0xFF3F2D1E)
val RoseTertiaryLight = Color(0xFFDDD086)         // vanilla cream (#FCF7D9)
val RoseTertiaryContainerLight = Color(0xFFFCF8DE)
val RoseOnTertiaryContainerLight = Color(0xFF574D1A)
val RoseBgLight = Color(0xFFFEF8FA)               // light & white-heavy
val RoseSurfaceVariantLight = Color(0xFFF7EAF0)

val RosePrimaryDark = Color(0xFFF0C5D4)
val RoseOnPrimaryDark = Color(0xFF421728)
val RosePrimaryContainerDark = Color(0xFF4B2635)
val RoseOnPrimaryContainerDark = Color(0xFFF6D8D6)
val RoseSecondaryDark = Color(0xFFD3B49C)         // lightened cocoa for dark mode
val RoseSecondaryContainerDark = Color(0xFF3D2D21)
val RoseOnSecondaryContainerDark = Color(0xFFFCF7D9)
val RoseTertiaryDark = Color(0xFFFCF7D9)
val RoseTertiaryContainerDark = Color(0xFF3D391F)
val RoseOnTertiaryContainerDark = Color(0xFFFCF7D9)
val RoseBgDark = Color(0xFF181214)
val RoseSurfaceDark = Color(0xFF241B1E)
val RoseSurfaceVariantDark = Color(0xFF33252A)
val RoseOutlineDark = Color(0xFF4A353C)

// --- Theme 7: Naranja (Pastel #FFD87B + Blanco | Secundarios: #BFDFE2, #FEFAC2) ---
val PeachPrimaryLight = Color(0xFFE69857)         // softer pastel apricot orange
val PeachOnPrimaryLight = Color(0xFFFFFFFF)
val PeachPrimaryContainerLight = Color(0xFFFFE9C6)// airy white-blended pastel peach-orange
val PeachOnPrimaryContainerLight = Color(0xFF63340C)
val PeachSecondaryLight = Color(0xFF70ACB2)       // clearly visible misty blue (#BFDFE2)
val PeachSecondaryContainerLight = Color(0xFFDCF0F1)
val PeachOnSecondaryContainerLight = Color(0xFF1D484C)
val PeachTertiaryLight = Color(0xFFD8CE78)        // lemon cream (#FEFAC2)
val PeachTertiaryContainerLight = Color(0xFFFEFBCA)
val PeachOnTertiaryContainerLight = Color(0xFF565018)
val PeachBgLight = Color(0xFFFEF9F3)              // light & white-heavy
val PeachSurfaceVariantLight = Color(0xFFFBF0E1)

val PeachPrimaryDark = Color(0xFFFFB270)
val PeachOnPrimaryDark = Color(0xFF442004)
val PeachPrimaryContainerDark = Color(0xFF4E3115)
val PeachOnPrimaryContainerDark = Color(0xFFFFD87B)
val PeachSecondaryDark = Color(0xFFBFDFE2)
val PeachSecondaryContainerDark = Color(0xFF1D383B)
val PeachOnSecondaryContainerDark = Color(0xFFD7EDEF)
val PeachTertiaryDark = Color(0xFFFEFAC2)
val PeachTertiaryContainerDark = Color(0xFF3D391D)
val PeachOnTertiaryContainerDark = Color(0xFFFEFAC2)
val PeachBgDark = Color(0xFF19140E)
val PeachSurfaceDark = Color(0xFF251E15)
val PeachSurfaceVariantDark = Color(0xFF34291D)
val PeachOutlineDark = Color(0xFF4B3C29)

// --- Theme 8: Blanco y Negro (White primary + neutral gray secondaries + crisp black ink) ---
val MonoPrimaryLight = Color(0xFF2B2B2B)          // crisp ink-black interactive accents on white surfaces
val MonoOnPrimaryLight = Color(0xFFFFFFFF)
val MonoPrimaryContainerLight = Color(0xFFFFFFFF) // pure WHITE main surface!
val MonoOnPrimaryContainerLight = Color(0xFF1A1A1A)
val MonoSecondaryLight = Color(0xFF6B6B6B)        // medium neutral gray secondary
val MonoSecondaryContainerLight = Color(0xFFEBEBEB)
val MonoOnSecondaryContainerLight = Color(0xFF2C2C2C)
val MonoTertiaryLight = Color(0xFF9E9E9E)         // light neutral gray tertiary
val MonoTertiaryContainerLight = Color(0xFFF2F2F2)
val MonoOnTertiaryContainerLight = Color(0xFF3A3A3A)
val MonoBgLight = Color(0xFFFAFAFA)
val MonoSurfaceVariantLight = Color(0xFFF0F0F0)

val MonoPrimaryDark = Color(0xFFEBEBEB)
val MonoOnPrimaryDark = Color(0xFF141414)
val MonoPrimaryContainerDark = Color(0xFF2B2B2B)
val MonoOnPrimaryContainerDark = Color(0xFFF5F5F5)
val MonoSecondaryDark = Color(0xFFA8A8A8)
val MonoSecondaryContainerDark = Color(0xFF363636)
val MonoOnSecondaryContainerDark = Color(0xFFEBEBEB)
val MonoTertiaryDark = Color(0xFF7D7D7D)
val MonoTertiaryContainerDark = Color(0xFF262626)
val MonoOnTertiaryContainerDark = Color(0xFFDCDCDC)
val MonoBgDark = Color(0xFF121212)
val MonoSurfaceDark = Color(0xFF1B1B1B)
val MonoSurfaceVariantDark = Color(0xFF262626)
val MonoOutlineDark = Color(0xFF3D3D3D)

// --- Legacy Fallback Constants (kept for subtask star compatibility) ---
object StatsPastelColors {
    val YellowFillLight = Color(0xFFFBE79F)
    val YellowStrongLight = Color(0xFFE3BE52)
    val YellowContainerLight = Color(0xFFFDF6DA)
    val YellowInkLight = Color(0xFF6B5318)

    val BlueFillLight = Color(0xFFBDDDF6)
    val BlueStrongLight = Color(0xFF6CA8D6)
    val BlueContainerLight = Color(0xFFE7F2FB)
    val BlueInkLight = Color(0xFF234D6E)

    val BrownFillLight = Color(0xFFDDC5B1)
    val BrownStrongLight = Color(0xFFA98365)
    val BrownContainerLight = Color(0xFFF4EAE1)
    val BrownInkLight = Color(0xFF5A402D)

    val YellowFillDark = Color(0xFF6F5D27)
    val YellowStrongDark = Color(0xFFEACA6B)
    val YellowContainerDark = Color(0xFF332B16)
    val YellowInkDark = Color(0xFFF8E7B2)

    val BlueFillDark = Color(0xFF2A4A66)
    val BlueStrongDark = Color(0xFF88BFE8)
    val BlueContainerDark = Color(0xFF1B2B3A)
    val BlueInkDark = Color(0xFFC5E3FB)

    val BrownFillDark = Color(0xFF5C4636)
    val BrownStrongDark = Color(0xFFC8A488)
    val BrownContainerDark = Color(0xFF2C221A)
    val BrownInkDark = Color(0xFFEAD7C7)
}
