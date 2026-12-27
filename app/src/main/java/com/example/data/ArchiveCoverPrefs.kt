package com.example.data

import android.content.Context
import androidx.compose.ui.graphics.Color

enum class ArchiveCoverColor(
    val label: String,
    val baseLight: Color,
    val patternLight: Color,
    val borderLight: Color,
    val baseDark: Color,
    val patternDark: Color,
    val borderDark: Color
) {
    SKY(
        label = "Cielo",
        baseLight = Color(0xFFEAF3FC),
        patternLight = Color(0xFFCDE2F6),
        borderLight = Color(0xFF9EBAD3),
        baseDark = Color(0xFF1F3142),
        patternDark = Color(0xFF2D4862),
        borderDark = Color(0xFF6B96BD)
    ),
    ROSE(
        label = "Rosa",
        baseLight = Color(0xFFFDF0F4),
        patternLight = Color(0xFFF6D4E0),
        borderLight = Color(0xFFC8A9B2),
        baseDark = Color(0xFF3A242D),
        patternDark = Color(0xFF523240),
        borderDark = Color(0xFFC28FA2)
    ),
    BUTTER(
        label = "Crema",
        baseLight = Color(0xFFFDF6E4),
        patternLight = Color(0xFFF5E3B4),
        borderLight = Color(0xFFC9B996),
        baseDark = Color(0xFF352F1E),
        patternDark = Color(0xFF4D442B),
        borderDark = Color(0xFFC4AE74)
    ),
    LAVENDER(
        label = "Lavanda",
        baseLight = Color(0xFFF4F0FC),
        patternLight = Color(0xFFDFD4F6),
        borderLight = Color(0xFFB5A9CE),
        baseDark = Color(0xFF2B243D),
        patternDark = Color(0xFF3F355A),
        borderDark = Color(0xFF9D8EC4)
    ),
    MINT(
        label = "Menta",
        baseLight = Color(0xFFEBF7F3),
        patternLight = Color(0xFFC7E8DC),
        borderLight = Color(0xFF9BBAB0),
        baseDark = Color(0xFF1E332D),
        patternDark = Color(0xFF2B4B42),
        borderDark = Color(0xFF72A899)
    ),
    PEACH(
        label = "Durazno",
        baseLight = Color(0xFFFEF3EC),
        patternLight = Color(0xFFF8D8C6),
        borderLight = Color(0xFFC9AEA0),
        baseDark = Color(0xFF3A2920),
        patternDark = Color(0xFF533B2E),
        borderDark = Color(0xFFC79B82)
    ),
    LATTE(
        label = "Café",
        baseLight = Color(0xFFF7F2EC),
        patternLight = Color(0xFFE3D2C3),
        borderLight = Color(0xFFBCAFA3),
        baseDark = Color(0xFF2E251F),
        patternDark = Color(0xFF47382F),
        borderDark = Color(0xFFA98F7D)
    ),
    FLORAL(
        label = "Algodón",
        baseLight = Color(0xFFF9F7F4),
        patternLight = Color(0xFFDCE7F2),
        borderLight = Color(0xFFB8B0AB),
        baseDark = Color(0xFF252A30),
        patternDark = Color(0xFF38424D),
        borderDark = Color(0xFF8C96A3)
    ),
    RED(
        label = "Rojo",
        baseLight = Color(0xFFFEF0EE),
        patternLight = Color(0xFFF9C8C3),
        borderLight = Color(0xFFC93F44),
        baseDark = Color(0xFF3E1C1F),
        patternDark = Color(0xFF5A252A),
        borderDark = Color(0xFFF4777F)
    ),
    MONO(
        label = "B & N",
        baseLight = Color(0xFFFFFFFF),
        patternLight = Color(0xFFE0E0E0),
        borderLight = Color(0xFF4F4F4F),
        baseDark = Color(0xFF1F1F1F),
        patternDark = Color(0xFF333333),
        borderDark = Color(0xFFBDBDBD)
    );

    companion object {
        fun fromRaw(raw: String?): ArchiveCoverColor =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: SKY

        fun defaultForTheme(themeId: PastelThemeId): ArchiveCoverColor = when (themeId) {
            PastelThemeId.MINT -> MINT
            PastelThemeId.LAVENDER -> LAVENDER
            PastelThemeId.YELLOW -> BUTTER
            PastelThemeId.BLUE -> SKY
            PastelThemeId.RED -> RED
            PastelThemeId.PINK -> ROSE
            PastelThemeId.ORANGE -> PEACH
            PastelThemeId.MONO -> MONO
        }

        fun defaultForYear(year: Int): ArchiveCoverColor {
            val palette = listOf(SKY, ROSE, LATTE, BUTTER, LAVENDER, MINT, PEACH, FLORAL)
            return palette[kotlin.math.abs(year) % palette.size]
        }
    }
}

enum class ArchiveCoverPattern(val label: String) {
    GINGHAM("Cuadros"),
    DOTS("Puntos"),
    HEARTS("Corazones"),
    SOLID("Liso");

    companion object {
        fun fromRaw(raw: String?): ArchiveCoverPattern =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: GINGHAM

        fun defaultForYear(year: Int): ArchiveCoverPattern {
            val patterns = listOf(GINGHAM, DOTS, HEARTS, GINGHAM)
            return patterns[kotlin.math.abs(year) % patterns.size]
        }
    }
}

data class ArchiveCoverStyle(
    val year: Int,
    val color: ArchiveCoverColor,
    val pattern: ArchiveCoverPattern,
    val customTitle: String = ""
) {
    fun displayTitle(): String = customTitle.trim().ifBlank { year.toString() }
}

object ArchiveCoverPrefs {
    private const val PREFS_NAME = "nube_archive_covers"

    private fun safeUser(userId: String): String =
        userId.replace(Regex("[^A-Za-z0-9_-]"), "").ifBlank { "local" }

    private fun key(userId: String, year: Int, field: String): String =
        "${safeUser(userId)}_${year}_$field"

    fun load(
        context: Context,
        userId: String,
        year: Int,
        themeId: PastelThemeId? = null
    ): ArchiveCoverStyle {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val colorRaw = prefs.getString(key(userId, year, "color"), null)
        val patternRaw = prefs.getString(key(userId, year, "pattern"), null)
        val title = prefs.getString(key(userId, year, "title"), "") ?: ""
        return ArchiveCoverStyle(
            year = year,
            color = if (colorRaw != null) ArchiveCoverColor.fromRaw(colorRaw)
            else if (themeId != null) ArchiveCoverColor.defaultForTheme(themeId)
            else ArchiveCoverColor.defaultForYear(year),
            pattern = if (patternRaw != null) ArchiveCoverPattern.fromRaw(patternRaw)
            else ArchiveCoverPattern.defaultForYear(year),
            customTitle = title
        )
    }

    fun save(context: Context, userId: String, style: ArchiveCoverStyle) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(key(userId, style.year, "color"), style.color.name)
            .putString(key(userId, style.year, "pattern"), style.pattern.name)
            .putString(key(userId, style.year, "title"), style.customTitle.trim().take(20))
            .apply()
    }

    fun clearPastYears(context: Context, userId: String, currentYear: Int) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val prefix = "${safeUser(userId)}_"
        val editor = prefs.edit()
        var changed = false
        prefs.all.keys.forEach { k ->
            if (k.startsWith(prefix)) {
                val remainder = k.removePrefix(prefix)
                val year = remainder.substringBefore("_").toIntOrNull()
                if (year != null && year < currentYear) {
                    editor.remove(k)
                    changed = true
                }
            }
        }
        if (changed) editor.apply()
    }
}
